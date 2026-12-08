package sh.quantbit.conversation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sh.quantbit.protocol.IdentityKeys
import sh.quantbit.protocol.Nip17
import sh.quantbit.protocol.NostrEvent
import sh.quantbit.relay.RelayException
import sh.quantbit.relay.RelayTransport

@OptIn(ExperimentalCoroutinesApi::class)
class ConversationControllerTest {
    private val alice = IdentityKeys.fromPrivateKey(ByteArray(32).also { it[31] = 21 })
    private val bob = IdentityKeys.fromPrivateKey(ByteArray(32).also { it[31] = 22 })
    private val other = IdentityKeys.fromPrivateKey(ByteArray(32).also { it[31] = 23 })

    @Test
    fun normalStateStartsWithoutDemoMessages() = runTest {
        val transport = FakeTransport()
        val controller = controller(transportFactory = { _, _, onEvent -> transport.also { it.onEvent(onEvent) } })
        advanceUntilIdle()
        assertEquals(alice.publicKeyHex, controller.state.value.identityPublicKey)
        assertTrue(controller.state.value.messages.isEmpty())
        assertTrue(transport.connected.value)
        assertEquals(ConnectionStatus.CONNECTED, controller.state.value.connection)
        controller.close()
    }

    @Test
    fun relayAcceptanceIsNotRecipientDelivery() = runTest {
        val transport = FakeTransport()
        val controller = controller(transportFactory = { _, _, onEvent -> transport.also { it.onEvent(onEvent) } })
        advanceUntilIdle()
        controller.updatePeer(bob.publicKeyHex)
        controller.selectPeer()
        controller.updateDraft("synthetic private message")
        controller.send()
        advanceUntilIdle()
        val message = controller.state.value.messages.single()
        assertEquals("synthetic private message", message.text)
        assertEquals(DeliveryStatus.RELAY_ACCEPTED, message.delivery)
        val wrapped = transport.published.single()
        assertEquals(message.text, Nip17.unwrap(wrapped, bob).content)
        assertEquals(message.id, Nip17.unwrap(wrapped, bob).id)
        controller.close()
    }

    @Test
    fun onlyRecipientReceiptMarksOutgoingMessageDelivered() = runTest {
        val transport = FakeTransport()
        val controller = controller(transportFactory = { _, _, onEvent -> transport.also { it.onEvent(onEvent) } })
        advanceUntilIdle()
        controller.updatePeer(bob.publicKeyHex)
        controller.selectPeer()
        controller.updateDraft("receipt test")
        controller.send()
        advanceUntilIdle()
        val message = controller.state.value.messages.single()
        transport.emit(Nip17.receipt(other, alice.publicKeyHex, message.id, "delivered", 1_700_000_001, other))
        advanceUntilIdle()
        assertEquals(DeliveryStatus.RELAY_ACCEPTED, controller.state.value.messages.single().delivery)
        transport.emit(Nip17.receipt(bob, alice.publicKeyHex, message.id, "delivered", 1_700_000_002, bob))
        advanceUntilIdle()
        assertEquals(DeliveryStatus.DELIVERED, controller.state.value.messages.single().delivery)
        assertNull(controller.state.value.error)
        controller.close()
    }

    @Test
    fun incomingTextIsDecryptedAndAcknowledgedByRecipient() = runTest {
        val transport = FakeTransport()
        val controller = controller(transportFactory = { _, _, onEvent -> transport.also { it.onEvent(onEvent) } })
        advanceUntilIdle()
        controller.updatePeer(bob.publicKeyHex)
        controller.selectPeer()
        val wrapped = Nip17.wrap(bob, alice.publicKeyHex, "from second client", 1_700_000_000, bob)
        transport.emit(wrapped)
        transport.emit(wrapped)
        advanceUntilIdle()
        val message = controller.state.value.messages.single()
        assertEquals("from second client", message.text)
        assertEquals(bob.publicKeyHex, message.authorPublicKey)
        assertEquals(DeliveryStatus.RECEIVED, message.delivery)
        val receipt = Nip17.unwrap(transport.published.single(), bob)
        assertEquals("quantbit.receipt.v1:delivered", receipt.content)
        assertTrue(receipt.tags.any { it.size >= 2 && it[0] == "e" && it[1] == message.id })
        controller.close()
    }

    @Test
    fun missingEndpointAndRejectedPublishAreExplicit() = runTest {
        val disconnected = FakeTransport()
        val controller = controller(endpoint = "", transportFactory = { _, _, _ -> disconnected })
        advanceUntilIdle()
        assertEquals(ConnectionStatus.UNAVAILABLE, controller.state.value.connection)
        assertEquals(ConversationError.RELAY_UNAVAILABLE, controller.state.value.error)
        assertTrue(disconnected.published.isEmpty())
        controller.close()
        val rejected = FakeTransport(accept = false)
        val rejectedController = controller(transportFactory = { _, _, onEvent -> rejected.also { it.onEvent(onEvent) } })
        advanceUntilIdle()
        rejectedController.updatePeer(bob.publicKeyHex)
        rejectedController.selectPeer()
        rejectedController.updateDraft("not accepted")
        rejectedController.send()
        advanceUntilIdle()
        assertEquals(DeliveryStatus.FAILED, rejectedController.state.value.messages.single().delivery)
        assertEquals(ConversationError.SEND_FAILED, rejectedController.state.value.error)
        rejectedController.close()
    }

    private fun kotlinx.coroutines.test.TestScope.controller(
        endpoint: String = "ws://127.0.0.1:8080/",
        transportFactory: (IdentityKeys, String, (NostrEvent) -> Unit) -> RelayTransport,
    ) = ConversationController(
        alice,
        endpoint,
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.test.StandardTestDispatcher(testScheduler)),
        transportFactory,
        { 1_700_000_000_000 },
        kotlinx.coroutines.test.StandardTestDispatcher(testScheduler),
    )

    private class FakeTransport(private val accept: Boolean = true) : RelayTransport {
        override val connected = MutableStateFlow(false)
        private lateinit var receive: (NostrEvent) -> Unit
        val published = mutableListOf<NostrEvent>()
        fun onEvent(callback: (NostrEvent) -> Unit) {
            receive = callback
        }

        fun emit(event: NostrEvent) = receive(event)

        override suspend fun connect() {
            connected.value = true
        }

        override suspend fun publish(event: NostrEvent): String {
            if (!accept) throw RelayException("rejected")
            published.add(event)
            return event.id
        }

        override fun close() {
            connected.value = false
        }
    }
}
