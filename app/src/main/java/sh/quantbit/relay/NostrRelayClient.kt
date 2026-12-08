package sh.quantbit.relay

import com.google.gson.JsonArray
import com.google.gson.JsonParser
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import sh.quantbit.protocol.IdentityKeys
import sh.quantbit.protocol.NostrEvent
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class NostrRelayClient(
    private val endpoint: String,
    private val identity: IdentityKeys,
    private val onEvent: (NostrEvent) -> Unit,
    private val client: OkHttpClient = OkHttpClient(),
) : RelayTransport {
    private val socketState = MutableStateFlow(false)
    override val connected: StateFlow<Boolean> = socketState.asStateFlow()
    private val pending = ConcurrentHashMap<String, CompletableDeferred<Boolean>>()
    private val seen = LinkedHashSet<String>()
    private var socket: WebSocket? = null
    private var closed = false

    init {
        val uri = URI(endpoint)
        require(uri.scheme == "ws" && uri.host in setOf("127.0.0.1", "localhost", "::1") && uri.port > 0 && uri.userInfo == null && uri.query == null && uri.fragment == null) {
            "Only a loopback relay is supported"
        }
    }

    override suspend fun connect() = withContext(Dispatchers.IO) {
        if (closed) throw RelayException("closed")
        try {
            withTimeout(5_000) {
                suspendCancellableCoroutine<Unit> { continuation ->
                    lateinit var opening: WebSocket
                    val listener = object : WebSocketListener() {
                        override fun onOpen(webSocket: WebSocket, response: Response) {
                            if (closed) {
                                webSocket.cancel()
                                return
                            }
                            socket = webSocket
                            webSocket.send(JsonArray().apply {
                                add("REQ")
                                add("local")
                                add(JsonParser.parseString("""{"kinds":[1059],"#p":["${identity.publicKeyHex}"]}"""))
                            }.toString())
                            socketState.value = true
                            if (continuation.isActive) continuation.resume(Unit)
                        }

                        override fun onMessage(webSocket: WebSocket, text: String) = receive(text)

                        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                            socketState.value = false
                            webSocket.close(code, reason)
                        }

                        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                            socketState.value = false
                            pending.values.forEach { it.complete(false) }
                        }

                        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                            socketState.value = false
                            pending.values.forEach { it.complete(false) }
                            if (continuation.isActive) continuation.resumeWithException(RelayException("connection_failed"))
                        }
                    }
                    opening = client.newWebSocket(Request.Builder().url(endpoint).build(), listener)
                    continuation.invokeOnCancellation { opening.cancel() }
                }
            }
        } catch (_: TimeoutCancellationException) {
            socket?.cancel()
            throw RelayException("timeout")
        }
    }

    override suspend fun publish(event: NostrEvent): String = withContext(Dispatchers.IO) {
        require(event.isValid()) { "Cannot publish an invalid event" }
        val active = socket?.takeIf { socketState.value } ?: throw RelayException("not_connected")
        val acknowledgement = CompletableDeferred<Boolean>()
        pending[event.id] = acknowledgement
        try {
            val request = JsonArray().apply {
                add("EVENT")
                add(JsonParser.parseString(event.toJson()))
            }.toString()
            if (!active.send(request)) throw RelayException("not_connected")
            val accepted = try {
                withTimeout(5_000) { acknowledgement.await() }
            } catch (_: TimeoutCancellationException) {
                throw RelayException("timeout")
            }
            if (!accepted) throw RelayException("rejected")
            event.id
        } finally {
            pending.remove(event.id)
        }
    }

    private fun receive(text: String) {
        if (closed) return
        val message = runCatching { JsonParser.parseString(text).asJsonArray }.getOrNull() ?: return
        when (message.firstOrNull()?.asString) {
            "OK" -> pending[message.get(1).asString]?.complete(message.get(2).asBoolean)
            "EVENT" -> {
                val event = runCatching { NostrEvent.fromJson(message.get(2).toString()) }.getOrNull() ?: return
                if (!event.isValid() || event.tags.none { it.size >= 2 && it[0] == "p" && it[1] == identity.publicKeyHex }) return
                if (seen.add(event.id)) {
                    if (seen.size > 512) seen.remove(seen.first())
                    onEvent(event)
                }
            }
        }
    }

    override fun close() {
        if (closed) return
        closed = true
        socketState.value = false
        socket?.close(1000, null)
        pending.values.forEach { it.complete(false) }
        client.dispatcher.executorService.shutdown()
        client.connectionPool.evictAll()
    }
}

class RelayException(message: String) : Exception(message)
