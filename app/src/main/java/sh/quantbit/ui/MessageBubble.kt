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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.res.stringResource
import sh.quantbit.R

@Composable
fun MessageBubble(message: PreviewMessage, onOpen: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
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
                .clickable(onClick = onOpen)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!message.fromMe) {
                Text(
                    text = message.author,
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink50,
                )
            }
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = Ink100,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (message.status.isNotEmpty()) {
                    Text(
                        text = if (message.fromMe && message.status != stringResource(R.string.preview_only)) "✓✓" else "✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink62,
                    )
                    Text(
                        text = message.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink62,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Box(modifier = Modifier.weight(1f))
                }
                Text(
                    text = message.time,
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink50,
                )
            }
        }
    }
}
