package sh.quantbit.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import sh.quantbit.conversation.ChatMessage
import sh.quantbit.conversation.ConnectionStatus
import sh.quantbit.conversation.ConversationState
import sh.quantbit.conversation.DeliveryStatus

@RunWith(AndroidJUnit4::class)
class ChatContentTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun normalWorkflowHasNoPreviewConversation() {
        compose.setContent {
            QuantbitTheme {
                ChatContent(ConversationState(identityPublicKey = "ab".repeat(32)))
            }
        }
        compose.onNodeWithText("Private conversation").assertIsDisplayed()
        compose.onNodeWithText("No messages yet.").assertIsDisplayed()
        compose.onNodeWithText("UI PREVIEW").assertDoesNotExist()
        compose.onNodeWithText("Offline preview").assertDoesNotExist()
        compose.onNodeWithText("@mika").assertDoesNotExist()
        compose.onNodeWithText("Power is out here. Are you safe?").assertDoesNotExist()
    }

    @Test
    fun relayAcceptanceIsNotRenderedAsDelivery() {
        val peer = "cd".repeat(32)
        val message = ChatMessage(
            id = "ef".repeat(32),
            text = "Synthetic private message",
            fromMe = true,
            authorPublicKey = "ab".repeat(32),
            createdAt = 1_700_000_000,
            delivery = DeliveryStatus.RELAY_ACCEPTED,
        )
        compose.setContent {
            QuantbitTheme {
                ChatContent(
                    ConversationState(
                        identityPublicKey = "ab".repeat(32),
                        peerDraft = peer,
                        peerPublicKey = peer,
                        messages = listOf(message),
                        connection = ConnectionStatus.CONNECTED,
                    ),
                )
            }
        }
        compose.onNodeWithText("Synthetic private message").assertIsDisplayed()
        compose.onNodeWithText("Relay accepted").assertIsDisplayed()
        compose.onNodeWithText("Delivered").assertDoesNotExist()
        compose.onNodeWithText("4 hops", substring = true).assertDoesNotExist()
    }
}
