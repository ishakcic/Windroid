package com.windroid.feature.dialer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.windroid.core.data.db.FavoriteContactEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class DialerTab { KEYPAD, RECENTS, CONTACTS, FAVORITES }

data class DialerState(
    val tab: DialerTab = DialerTab.KEYPAD,
    val numberInput: String = "",
    val contacts: List<ContactEntry> = emptyList(),
    val callLogs: List<CallLogEntry> = emptyList(),
    val activeCallNumber: String? = null,
    val statusMessage: String? = null,
)

@HiltViewModel
class DialerViewModel @Inject constructor(
    val repo: DialerRepository,
) : ViewModel() {
    val favorites: StateFlow<List<FavoriteContactEntity>> = repo.favorites
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _state = MutableStateFlow(DialerState())
    val state: StateFlow<DialerState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun selectTab(tab: DialerTab) {
        _state.update { it.copy(tab = tab) }
    }

    fun appendDigit(d: String) {
        _state.update { it.copy(numberInput = it.numberInput + d) }
    }

    fun backspace() {
        _state.update { it.copy(numberInput = it.numberInput.dropLast(1)) }
    }

    fun refresh() {
        viewModelScope.launch {
            val contacts = repo.getContacts().getOrDefault(emptyList())
            val logs = repo.getCallLogs().getOrDefault(emptyList())
            _state.update { it.copy(contacts = contacts, callLogs = logs) }
        }
    }

    fun call(number: String) {
        if (number.isBlank()) return
        val res = repo.placeCall(number)
        _state.update {
            it.copy(
                activeCallNumber = if (res.isSuccess) number else null,
                statusMessage = res.exceptionOrNull()?.message,
            )
        }
    }

    fun endInCallUi() {
        _state.update { it.copy(activeCallNumber = null) }
    }
}
