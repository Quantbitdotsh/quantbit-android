package sh.quantbit.conversation

data class ConversationState(
    val identityPublicKey: String,
    val peerDraft: String = "",
    val peerPublicKey: String? = null,
    val draft: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val connection: ConnectionStatus = ConnectionStatus.CONNECTING,
    val sending: Boolean = false,
    val error: ConversationError? = null,
)

data class ChatMessage(
    val id: String,
    val text: String,
    val fromMe: Boolean,
    val authorPublicKey: String,
    val createdAt: Int,
    val delivery: DeliveryStatus,
    val readSent: Boolean = false,
)

enum class ConnectionStatus {
    CONNECTING,
    CONNECTED,
    UNAVAILABLE,
}

enum class DeliveryStatus {
    SENDING,
    RELAY_ACCEPTED,
    RECEIVED,
    DELIVERED,
    READ,
    FAILED,
}

enum class ConversationError {
    IDENTITY_UNAVAILABLE,
    RELAY_UNAVAILABLE,
    INVALID_PEER,
    EMPTY_MESSAGE,
    SEND_FAILED,
    RECEIPT_FAILED,
}
