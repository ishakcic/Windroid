package com.windroid.feature.messaging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MessagingState(
    val conversations: List<SmsConversation> = emptyList(),
    val allMessages: List<SmsMessageItem> = emptyList(),
    val selectedAddress: String? = null,
    val draft: String = "",
    val status: String? = null,
)

@HiltViewModel
class MessagingViewModel @Inject constructor(
    private val repo: MessagingRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(MessagingState())
    val state: StateFlow<MessagingState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val res = repo.getMessages()
            val msgs = res.getOrDefault(emptyList())
            val convs = repo.groupConversations(msgs)
            _state.update {
                it.copy(
                    allMessages = msgs,
                    conversations = convs,
                    selectedAddress = it.selectedAddress ?: convs.firstOrNull()?.address,
                    status = res.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun selectConversation(address: String) {
        _state.update { it.copy(selectedAddress = address) }
    }

    fun updateDraft(text: String) {
        _state.update { it.copy(draft = text) }
    }

    fun sendCurrentDraft() {
        val addr = _state.value.selectedAddress ?: return
        val body = _state.value.draft.trim()
        if (body.isEmpty()) return
        val res = repo.sendSms(addr, body)
        _state.update {
            it.copy(
                draft = if (res.isSuccess) "" else it.draft,
                status = if (res.isSuccess) "Gonderildi" else res.exceptionOrNull()?.message,
            )
        }
        if (res.isSuccess) refresh()
    }
}
