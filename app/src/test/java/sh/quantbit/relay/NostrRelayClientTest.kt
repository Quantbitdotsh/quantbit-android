package sh.quantbit.relay

import com.google.gson.JsonArray
import com.google.gson.JsonParser
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import sh.quantbit.protocol.IdentityKeys
import sh.quantbit.protocol.Nip17

class NostrRelayClientTest {
    @Test
    fun twoClientsExchangeEncryptedMessageAndRecipientReceipt() = runBlocking {
        val connections = mutableSetOf<WebSocket>()
        val server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = MockResponse.Builder()
                .webSocketUpgrade(object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
                        connections.add(webSocket)
                    }

                    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                        connections.remove(webSocket)
                        webSocket.close(code, reason)
                    }

                    override fun onMessage(webSocket: WebSocket, text: String) {
                        val message = JsonParser.parseString(text).asJsonArray
                        if (message.firstOrNull()?.asString == "EVENT") {
                            val event = message[1].asJsonObject
                            webSocket.send(JsonArray().apply {
                                add("OK")
                                add(event["id"].asString)
                                add(true)
                                add("")
                            }.toString())
                            connections.filter { it != webSocket }.forEach { peer ->
                                peer.send(JsonArray().apply {
                                    add("EVENT")
                                    add("local")
                                    add(event)
                                }.toString())
                            }
                        }
                    }
                }).build()
        }
        server.start(0)
        val alice = IdentityKeys.fromPrivateKey(ByteArray(32).also { it[31] = 11 })
        val bob = IdentityKeys.fromPrivateKey(ByteArray(32).also { it[31] = 12 })
        val receivedByBob = CompletableDeferred<sh.quantbit.protocol.NostrEvent>()
        val receivedByAlice = CompletableDeferred<sh.quantbit.protocol.NostrEvent>()
        val clientA = NostrRelayClient(server.url("/").toString().replaceFirst("http:", "ws:"), alice, { receivedByAlice.complete(it) })
        val clientB = NostrRelayClient(server.url("/").toString().replaceFirst("http:", "ws:"), bob, { receivedByBob.complete(it) })
        try {
            clientA.connect()
            clientB.connect()
            val wrapped = Nip17.wrap(alice, bob.publicKeyHex, "real relay hello")
            clientA.publish(wrapped)
            val received = withTimeout(5_000) { receivedByBob.await() }
            val rumor = Nip17.unwrap(received, bob)
            assertEquals("real relay hello", rumor.content)
            assertEquals(alice.publicKeyHex, rumor.pubkey)
            val receipt = Nip17.receipt(bob, alice.publicKeyHex, rumor.id, "delivered")
            clientB.publish(receipt)
            val confirmed = withTimeout(5_000) { receivedByAlice.await() }
            val receiptRumor = Nip17.unwrap(confirmed, alice)
            assertEquals("quantbit.receipt.v1:delivered", receiptRumor.content)
            assertTrue(receiptRumor.tags.any { it.size >= 2 && it[0] == "e" && it[1] == rumor.id })
        } finally {
            clientA.close()
            clientB.close()
            server.close()
        }
    }
}
