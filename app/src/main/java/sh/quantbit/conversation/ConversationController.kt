package sh.quantbit.conversation

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sh.quantbit.protocol.IdentityKeys
import sh.quantbit.protocol.Nip17
import sh.quantbit.protocol.NostrEvent
import sh.quantbit.relay.NostrRelayClient
import sh.quantbit.relay.RelayTransport

class ConversationController(
    private val identity: IdentityKeys,
    private val endpoint: String,
    private val scope: CoroutineScope,
    transportFactory: (IdentityKeys, String, (NostrEvent) -> Unit) -> RelayTransport = { keys, url, onEvent ->
        NostrRelayClient(url, keys, onEvent)
    },
    private val clock: () -> Long = System::currentTimeMillis,
    private val cryptoDispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val mutableState = MutableStateFlow(ConversationState(identity.publicKeyHex))
    val state: StateFlow<ConversationState> = mutableState.asStateFlow()
    private var transport: RelayTransport? = null
    private val seen = LinkedHashSet<String>()

    init {
        scope.launch {
            if (endpoint.isBlank()) {
                unavailable()
                return@launch
            }
            try {
                transport = transportFactory(identity, endpoint) { event ->
                    scope.launch { receive(event) }
                }.also { it.connect() }
                transport?.connected?.collect { connected ->
                    mutableState.update {
                        it.copy(connection = if (connected) ConnectionStatus.CONNECTED else ConnectionStatus.UNAVAILABLE)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                transport?.close()
                unavailable()
            }
        }
    }

    fun updatePeer(value: String) = mutableState.update { it.copy(peerDraft = value.trim(), error = null) }

    fun selectPeer() {
        val peer = state.value.peerDraft
        if (!PEER_PATTERN.matches(peer)) {
            mutableState.update { it.copy(error = ConversationError.INVALID_PEER) }
            return
        }
        mutableState.update { it.copy(peerPublicKey = peer, error = null) }
    }

    fun updateDraft(value: String) = mutableState.update { it.copy(draft = value, error = null) }

    fun send() {
        val current = state.value
        val content = current.draft.trim()
        val peer = current.peerPublicKey
        when {
            content.isEmpty() -> {
                mutableState.update { it.copy(error = ConversationError.EMPTY_MESSAGE) }
                return
            }
            peer == null || !PEER_PATTERN.matches(peer) -> {
                mutableState.update { it.copy(error = ConversationError.INVALID_PEER) }
                return
            }
            current.connection != ConnectionStatus.CONNECTED -> {
                mutableState.update { it.copy(error = ConversationError.RELAY_UNAVAILABLE) }
                return
            }
        }
        val createdAt = (clock() / 1000).toInt()
        val rumor = Nip17.rumor(identity, peer, content, createdAt)
        val outgoing = ChatMessage(rumor.id, content, true, identity.publicKeyHex, createdAt, DeliveryStatus.SENDING)
        mutableState.update {
            it.copy(messages = (it.messages + outgoing).takeLast(MAX_MESSAGES), draft = "", sending = true, error = null)
        }
        scope.launch {
            try {
                val event = withContext(cryptoDispatcher) { Nip17.wrap(identity, peer, content, createdAt) }
                transport?.publish(event) ?: error("Relay unavailable")
                updateDelivery(rumor.id, DeliveryStatus.RELAY_ACCEPTED)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                updateDelivery(rumor.id, DeliveryStatus.FAILED)
                mutableState.update { it.copy(error = ConversationError.SEND_FAILED) }
            } finally {
                mutableState.update { it.copy(sending = false) }
            }
        }
    }

    fun markRead(message: ChatMessage) {
        if (message.fromMe || message.readSent) return
        scope.launch { sendReceipt(message.authorPublicKey, message.id, "read") }
    }

    fun close() {
        transport?.close()
        scope.cancel()
    }

    private suspend fun receive(event: NostrEvent) {
        val rumor = try {
            withContext(cryptoDispatcher) { Nip17.unwrap(event, identity) }
        } catch (_: Exception) {
            return
        }
        if (rumor.pubkey != state.value.peerPublicKey || !seen.add(rumor.id)) return
        if (seen.size > MAX_MESSAGES) seen.remove(seen.first())
        val receipt = parseReceipt(rumor)
        if (receipt != null) {
            val (reference, type) = receipt
            if (state.value.messages.any { it.id == reference && it.fromMe }) {
                updateDelivery(reference, if (type == "read") DeliveryStatus.READ else DeliveryStatus.DELIVERED)
            }
            return
        }
        if (rumor.content.isBlank()) return
        val incoming = ChatMessage(rumor.id, rumor.content, false, rumor.pubkey, rumor.createdAt, DeliveryStatus.RECEIVED)
        mutableState.update { it.copy(messages = (it.messages + incoming).takeLast(MAX_MESSAGES), error = null) }
        sendReceipt(rumor.pubkey, rumor.id, "delivered")
    }

    private suspend fun sendReceipt(peer: String, messageId: String, type: String) {
        try {
            val receipt = withContext(cryptoDispatcher) { Nip17.receipt(identity, peer, messageId, type) }
            transport?.publish(receipt) ?: error("Relay unavailable")
            if (type == "read") {
                mutableState.update { current ->
                    current.copy(messages = current.messages.map { if (it.id == messageId) it.copy(readSent = true) else it })
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            mutableState.update { it.copy(error = ConversationError.RECEIPT_FAILED) }
        }
    }

    private fun updateDelivery(id: String, status: DeliveryStatus) = mutableState.update { current ->
        current.copy(messages = current.messages.map { message ->
            if (message.id == id && message.fromMe && message.delivery != DeliveryStatus.READ) message.copy(delivery = status) else message
        })
    }

    private fun unavailable() = mutableState.update {
        it.copy(connection = ConnectionStatus.UNAVAILABLE, error = ConversationError.RELAY_UNAVAILABLE)
    }

    private companion object {
        val PEER_PATTERN = Regex("[0-9a-f]{64}")
        const val MAX_MESSAGES = 512
    }
}

private fun parseReceipt(rumor: NostrEvent): Pair<String, String>? {
    if (!rumor.content.startsWith("quantbit.receipt.v1:")) return null
    val type = rumor.content.removePrefix("quantbit.receipt.v1:")
    if (type !in setOf("delivered", "read")) return null
    val references = rumor.tags.filter { it.firstOrNull() == "e" }
    val id = references.singleOrNull()?.getOrNull(1) ?: return null
    return if (Regex("[0-9a-f]{64}").matches(id)) id to type else null
}
