package sh.quantbit.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import sh.quantbit.R
import sh.quantbit.conversation.ConnectionStatus
import sh.quantbit.conversation.ConversationError
import sh.quantbit.conversation.DeliveryStatus

@Composable
fun ConnectionStatus.text(): String = stringResource(
    when (this) {
        ConnectionStatus.CONNECTING -> R.string.relay_connecting
        ConnectionStatus.CONNECTED -> R.string.relay_local
        ConnectionStatus.UNAVAILABLE -> R.string.relay_unavailable
    },
)

@Composable
fun DeliveryStatus.text(): String = stringResource(
    when (this) {
        DeliveryStatus.SENDING -> R.string.status_sending
        DeliveryStatus.RELAY_ACCEPTED -> R.string.relay_accepted
        DeliveryStatus.RECEIVED -> R.string.status_received
        DeliveryStatus.DELIVERED -> R.string.status_delivered
        DeliveryStatus.READ -> R.string.status_read
        DeliveryStatus.FAILED -> R.string.status_failed
    },
)

@Composable
fun ConversationError.text(): String = stringResource(
    when (this) {
        ConversationError.IDENTITY_UNAVAILABLE -> R.string.identity_unavailable
        ConversationError.RELAY_UNAVAILABLE -> R.string.relay_unavailable
        ConversationError.INVALID_PEER -> R.string.invalid_peer
        ConversationError.EMPTY_MESSAGE -> R.string.empty_message
        ConversationError.SEND_FAILED -> R.string.send_failed
        ConversationError.RECEIPT_FAILED -> R.string.receipt_failed
    },
)
