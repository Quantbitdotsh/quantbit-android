package sh.quantbit.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import sh.quantbit.R

data class PreviewMessage(
    val id: Long,
    val fromMe: Boolean,
    val author: String,
    val text: String,
    val status: String,
    val time: String,
)

@Composable
fun previewMessages(): List<PreviewMessage> = listOf(
    PreviewMessage(
        id = 1,
        fromMe = true,
        author = stringResource(R.string.preview_incoming_sender),
        text = stringResource(R.string.preview_outgoing_text),
        status = stringResource(R.string.preview_outgoing_status),
        time = stringResource(R.string.preview_outgoing_time),
    ),
    PreviewMessage(
        id = 2,
        fromMe = false,
        author = stringResource(R.string.preview_incoming_sender),
        text = stringResource(R.string.preview_incoming_text),
        status = "",
        time = stringResource(R.string.preview_incoming_time),
    ),
)
