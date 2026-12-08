package sh.quantbit.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import sh.quantbit.R

@Composable
fun AnatomyDialog(onClose: () -> Unit) {
    val labels = stringArrayResource(R.array.anatomy_layer_labels)
    val descriptions = stringArrayResource(R.array.anatomy_layer_descriptions)
    val accents = listOf(Payload, Handshake, Cipher, Frame, Hop, Relay)
    AlertDialog(
        onDismissRequest = onClose,
        modifier = Modifier.border(1.dp, Ink18, RectangleShape),
        shape = RectangleShape,
        containerColor = Ground,
        tonalElevation = 0.dp,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = stringResource(R.string.anatomy_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = stringResource(R.string.anatomy_caption),
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink50,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                labels.forEachIndexed { index, label ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = label, style = MaterialTheme.typography.labelSmall, color = accents[index])
                        Text(
                            text = descriptions[index],
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ink62,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(text = stringResource(R.string.close), color = Handshake)
            }
        },
    )
}
