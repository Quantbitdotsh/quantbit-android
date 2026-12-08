package sh.quantbit.conversation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sh.quantbit.BuildConfig
import sh.quantbit.identity.AndroidIdentityStore

class ConversationViewModel(application: Application) : AndroidViewModel(application) {
    private val mutableState = MutableStateFlow(ConversationState(identityPublicKey = ""))
    val state: StateFlow<ConversationState> = mutableState.asStateFlow()
    private var controller: ConversationController? = null

    init {
        viewModelScope.launch {
            val identity = try {
                withContext(Dispatchers.IO) { AndroidIdentityStore(application).loadOrCreate() }
            } catch (_: Exception) {
                mutableState.value = ConversationState(
                    identityPublicKey = "",
                    connection = ConnectionStatus.UNAVAILABLE,
                    error = ConversationError.IDENTITY_UNAVAILABLE,
                )
                return@launch
            }
            controller = ConversationController(identity, BuildConfig.RELAY_ENDPOINT, viewModelScope)
            controller?.state?.collect { mutableState.value = it }
        }
    }

    fun updatePeer(value: String) = controller?.updatePeer(value) ?: Unit

    fun selectPeer() = controller?.selectPeer() ?: Unit

    fun updateDraft(value: String) = controller?.updateDraft(value) ?: Unit

    fun send() = controller?.send() ?: Unit

    fun markRead(message: ChatMessage) = controller?.markRead(message) ?: Unit

    override fun onCleared() {
        controller?.close()
        super.onCleared()
    }
}
