package sh.quantbit.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import sh.quantbit.R
import sh.quantbit.conversation.ChatMessage
import sh.quantbit.conversation.DeliveryStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessageBubble(message: ChatMessage, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val time = remember(message.createdAt) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.createdAt * 1000L))
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromMe) Arrangement.End else Arrangement.Start,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .shadow(
                    elevation = if (message.fromMe) 8.dp else 0.dp,
                    shape = RectangleShape,
                    ambientColor = if (message.fromMe) Hop else Ink18,
                    spotColor = if (message.fromMe) Hop else Ink18,
                )
                .border(1.dp, if (message.fromMe) Hop.copy(alpha = 0.5f) else Ink18, RectangleShape)
                .clickable(onClickLabel = stringResource(R.string.anatomy_title), onClick = onOpen)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!message.fromMe) {
                Text(
                    text = stringResource(R.string.peer_short, message.authorPublicKey.take(8)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink50,
                )
            }
            Text(text = message.text, style = MaterialTheme.typography.bodyLarge, color = Ink100)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (message.fromMe) {
                    Text(
                        text = if (message.delivery in setOf(DeliveryStatus.DELIVERED, DeliveryStatus.READ)) "✓✓" else "✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink62,
                    )
                }
                Text(
                    text = message.delivery.text(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink62,
                    modifier = Modifier.weight(1f),
                )
                Text(text = time, style = MaterialTheme.typography.labelSmall, color = Ink50)
            }
        }
    }
}
