package com.windroid.feature.wifi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WifiUiState(
    val isEnabled: Boolean = false,
    val isScanning: Boolean = false,
    val networks: List<WifiNetworkItem> = emptyList(),
    val statusMessage: String? = null,
)

@HiltViewModel
class WifiViewModel @Inject constructor(
    private val wifiRepository: WifiRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(WifiUiState(isEnabled = wifiRepository.isWifiEnabled()))
    val state: StateFlow<WifiUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun toggleWifi(enabled: Boolean) {
        viewModelScope.launch {
            val res = wifiRepository.setWifiEnabled(enabled)
            _state.update {
                it.copy(
                    isEnabled = if (res.isSuccess) enabled else wifiRepository.isWifiEnabled(),
                    statusMessage = res.exceptionOrNull()?.message,
                )
            }
            if (enabled) refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isScanning = true, isEnabled = wifiRepository.isWifiEnabled()) }
            val res = wifiRepository.scanNetworks()
            _state.update {
                it.copy(
                    isScanning = false,
                    networks = res.getOrDefault(emptyList()),
                    statusMessage = res.exceptionOrNull()?.message,
                )
            }
        }
    }
}
