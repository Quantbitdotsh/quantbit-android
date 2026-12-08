package sh.quantbit.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sh.quantbit.R
import sh.quantbit.conversation.ConversationState

@Composable
fun MessageComposer(state: ConversationState, actions: ChatActions) {
    val sendLabel = stringResource(R.string.send_message)
    val messageLabel = stringResource(R.string.message_hint)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.error?.let {
            Text(text = it.text(), style = MaterialTheme.typography.bodyMedium, color = Ink100)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            BasicTextField(
                value = state.draft,
                onValueChange = actions.onDraftChange,
                enabled = state.identityPublicKey.isNotEmpty() && !state.sending,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .border(1.dp, Ink18, RectangleShape)
                    .semantics { contentDescription = messageLabel }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink100, fontSize = 16.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { actions.onSend() }),
                maxLines = 4,
                decorationBox = { innerTextField ->
                    if (state.draft.isEmpty()) {
                        Text(
                            text = messageLabel,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = Ink50,
                        )
                    }
                    innerTextField()
                },
            )
            IconButton(
                onClick = actions.onSend,
                enabled = state.identityPublicKey.isNotEmpty() && !state.sending,
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = sendLabel }
                    .border(1.dp, Ink18, RectangleShape),
            ) {
                SendGlyph()
            }
        }
    }
}
