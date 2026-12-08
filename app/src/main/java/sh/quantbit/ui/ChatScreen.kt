package sh.quantbit.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sh.quantbit.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen() {
    val initialMessages = previewMessages()
    val messages = remember { mutableStateListOf<PreviewMessage>().apply { addAll(initialMessages) } }
    val listState = rememberLazyListState()
    var selected by remember { mutableStateOf<PreviewMessage?>(null) }
    var draft by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val clock = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val nextId = remember { mutableStateOf(3L) }
    val previewOnly = stringResource(R.string.preview_only)
    val now = stringResource(R.string.now)
    val localAuthor = stringResource(R.string.local_author)
    val emptyMessage = stringResource(R.string.empty_message)
    val sendLabel = stringResource(R.string.send_message)

    fun send() {
        if (draft.isBlank()) {
            error = emptyMessage
            return
        }
        messages.add(
            PreviewMessage(
                id = nextId.value++,
                fromMe = true,
                author = localAuthor,
                text = draft.trim(),
                status = previewOnly,
                time = now,
            ),
        )
        draft = ""
        error = null
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PrismLattice()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = clock, style = MaterialTheme.typography.bodyMedium, color = Ink100)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OfflineGlyph()
                    Text(
                        text = stringResource(R.string.preview_network),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink50,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.dp, Ink18, RectangleShape)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.quantbit_mark),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp, 20.dp),
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink100,
                    )
                    Text(
                        text = stringResource(R.string.preview_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink50,
                        modifier = Modifier.border(1.dp, Ink18, RectangleShape).padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(text = stringResource(R.string.preview_peer), style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = stringResource(R.string.preview_peer_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink50,
                    )
                }
            }
            Box(modifier = Modifier.height(1.dp).fillMaxWidth().border(1.dp, Ink18, RectangleShape))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.preview_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink50,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp),
                )
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 64.dp,
                        bottom = 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
                ) {
                    items(messages, key = { it.id }) { message ->
                        MessageBubble(message = message, onOpen = { selected = message })
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.dp, Ink18, RectangleShape)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                error?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyMedium, color = Ink100)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    BasicTextField(
                        value = draft,
                        onValueChange = {
                            draft = it
                            error = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .border(1.dp, Ink18, RectangleShape)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink100, fontSize = 16.sp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { send() }),
                        maxLines = 4,
                        decorationBox = { innerTextField ->
                            if (draft.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.message_hint),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                    color = Ink50,
                                )
                            }
                            innerTextField()
                        },
                    )
                    IconButton(
                        onClick = { send() },
                        modifier = Modifier
                            .size(40.dp)
                            .semantics { contentDescription = sendLabel }
                            .border(1.dp, Ink18, RectangleShape),
                    ) {
                        SendGlyph()
                    }
                }
            }
        }
        if (selected != null) AnatomyDialog(onClose = { selected = null })
    }
}
