package sh.quantbit.relay

import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import sh.quantbit.BuildConfig
import sh.quantbit.MainActivity
import sh.quantbit.identity.AndroidIdentityStore
import sh.quantbit.protocol.IdentityKeys
import sh.quantbit.protocol.Nip17
import sh.quantbit.protocol.NostrEvent
import java.io.File

@RunWith(AndroidJUnit4::class)
class LocalRelayMessengerTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
    @Test
    fun androidUiExchangesPrivateMessagesAndRecipientReceipts() = runBlocking {
        assumeTrue("A loopback QUANTBIT_RELAY_URL is required", BuildConfig.RELAY_ENDPOINT.isNotBlank())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val androidIdentity = AndroidIdentityStore(context).loadOrCreate()
        val peerIdentity = IdentityKeys.generate()
        val events = Channel<NostrEvent>(Channel.UNLIMITED)
        val peer = NostrRelayClient(BuildConfig.RELAY_ENDPOINT, peerIdentity, { events.trySend(it) })
        val outgoingText = "Synthetic Android private message"
        val replyText = "Synthetic second-client reply"
        try {
            peer.connect()
            compose.onNodeWithContentDescription("Recipient public key").performTextInput(peerIdentity.publicKeyHex)
            compose.onNodeWithText("Set peer").performClick()
            compose.onNodeWithContentDescription("Message").performTextInput(outgoingText)
            compose.onNodeWithContentDescription("Send private message").performClick()
            val sent = nextRumor(events, peerIdentity)
            assertEquals(outgoingText, sent.content)
            assertEquals(androidIdentity.publicKeyHex, sent.pubkey)
            peer.publish(Nip17.receipt(peerIdentity, androidIdentity.publicKeyHex, sent.id, "delivered", wrapperIdentity = peerIdentity))
            compose.waitUntilExactlyOneExists(hasText("Delivered"), timeoutMillis = 10_000)
            compose.onNodeWithText("Delivered").assertIsDisplayed()

            val reply = Nip17.wrap(peerIdentity, androidIdentity.publicKeyHex, replyText, wrapperIdentity = peerIdentity)
            val replyRumorId = Nip17.unwrap(reply, androidIdentity).id
            peer.publish(reply)
            compose.waitUntilExactlyOneExists(hasText(replyText), timeoutMillis = 10_000)
            val delivered = nextRumor(events, peerIdentity)
            assertEquals("quantbit.receipt.v1:delivered", delivered.content)
            assertEquals(replyRumorId, delivered.tags.single { it.firstOrNull() == "e" }[1])
            compose.onNodeWithText(replyText).performClick()
            val read = nextRumor(events, peerIdentity)
            assertEquals("quantbit.receipt.v1:read", read.content)
            assertEquals(replyRumorId, read.tags.single { it.firstOrNull() == "e" }[1])
            compose.onNodeWithText("Close").performClick()
            Espresso.closeSoftKeyboard()
            compose.waitForIdle()
            val screenshot = compose.onRoot().captureToImage().asAndroidBitmap()
            val directory = File(context.getExternalFilesDir(null), "validation").apply { mkdirs() }
            File(directory, "relay-integration.png").outputStream().use { output ->
                assertTrue(screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output))
            }
        } finally {
            peer.close()
            events.close()
        }
    }

    private suspend fun nextRumor(events: Channel<NostrEvent>, identity: IdentityKeys) = withTimeout(10_000) {
        Nip17.unwrap(events.receive(), identity)
    }
}
