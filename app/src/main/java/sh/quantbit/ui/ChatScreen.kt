package sh.quantbit.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import sh.quantbit.R
import sh.quantbit.conversation.ChatMessage
import sh.quantbit.conversation.ConversationState
import sh.quantbit.conversation.ConversationViewModel

@Composable
fun ChatScreen(model: ConversationViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    ChatContent(
        state = state,
        actions = ChatActions(
            onPeerChange = model::updatePeer,
            onSelectPeer = model::selectPeer,
            onDraftChange = model::updateDraft,
            onSend = model::send,
            onRead = model::markRead,
        ),
    )
}

data class ChatActions(
    val onPeerChange: (String) -> Unit = {},
    val onSelectPeer: () -> Unit = {},
    val onDraftChange: (String) -> Unit = {},
    val onSend: () -> Unit = {},
    val onRead: (ChatMessage) -> Unit = {},
)

@Composable
fun ChatContent(state: ConversationState, actions: ChatActions = ChatActions()) {
    val listState = rememberLazyListState()
    var selected by remember { mutableStateOf<ChatMessage?>(null) }
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) listState.scrollToItem(state.messages.lastIndex)
    }
    Box(modifier = Modifier.fillMaxSize()) {
        PrismLattice()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            ConversationHeader(state = state, actions = actions)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (state.messages.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.empty_conversation),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Ink100,
                        )
                        Text(
                            text = stringResource(R.string.peer_unselected),
                            style = MaterialTheme.typography.labelSmall,
                            color = Ink50,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.anatomy_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink50,
                        modifier = Modifier.align(Alignment.TopCenter).padding(20.dp),
                    )
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 64.dp, bottom = 16.dp),
                ) {
                    items(state.messages, key = { it.id }) { message ->
                        MessageBubble(
                            message = message,
                            onOpen = {
                                selected = message
                                actions.onRead(message)
                            },
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }
                }
            }
            MessageComposer(state = state, actions = actions)
        }
        if (selected != null) AnatomyDialog(onClose = { selected = null })
    }
}
