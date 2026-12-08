package sh.quantbit.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import sh.quantbit.R
import sh.quantbit.conversation.ConversationState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConversationHeader(state: ConversationState, actions: ChatActions) {
    val clock = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val peerLabel = stringResource(R.string.peer_label)
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = clock, style = MaterialTheme.typography.bodyMedium, color = Ink100)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            RelayGlyph()
            Text(text = state.connection.text(), style = MaterialTheme.typography.labelSmall, color = Ink50)
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(
                painter = painterResource(R.drawable.quantbit_mark),
                contentDescription = null,
                modifier = Modifier.size(16.dp, 20.dp),
            )
            Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.labelSmall, color = Ink100)
            Text(
                text = stringResource(R.string.pilot_badge),
                style = MaterialTheme.typography.labelSmall,
                color = Ink50,
                modifier = Modifier.border(1.dp, Ink18, RectangleShape).padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(text = stringResource(R.string.private_conversation), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = if (state.peerPublicKey == null) {
                    stringResource(R.string.private_route)
                } else {
                    stringResource(R.string.peer_subtitle, state.peerPublicKey.take(12))
                },
                style = MaterialTheme.typography.labelSmall,
                color = Ink50,
            )
        }
        if (state.identityPublicKey.isNotEmpty()) {
            Text(text = stringResource(R.string.identity_label), style = MaterialTheme.typography.labelSmall, color = Ink50)
            SelectionContainer {
                Text(text = state.identityPublicKey, style = MaterialTheme.typography.labelSmall, color = Ink62)
            }
        }
        Text(text = peerLabel, style = MaterialTheme.typography.labelSmall, color = Ink50)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = state.peerDraft,
                onValueChange = actions.onPeerChange,
                enabled = state.identityPublicKey.isNotEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .border(1.dp, Ink18, RectangleShape)
                    .semantics { contentDescription = peerLabel }
                    .padding(10.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink100),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { actions.onSelectPeer() }),
                maxLines = 2,
                decorationBox = { innerTextField ->
                    if (state.peerDraft.isEmpty()) {
                        Text(
                            text = stringResource(R.string.peer_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ink50,
                        )
                    }
                    innerTextField()
                },
            )
            TextButton(
                onClick = actions.onSelectPeer,
                enabled = state.peerDraft.isNotEmpty() && state.identityPublicKey.isNotEmpty(),
                shape = RectangleShape,
                modifier = Modifier.height(44.dp).border(1.dp, Ink18, RectangleShape),
            ) {
                Text(text = stringResource(R.string.set_peer), maxLines = 1)
            }
        }
    }
    HorizontalDivider(thickness = 1.dp, color = Ink18)
}
