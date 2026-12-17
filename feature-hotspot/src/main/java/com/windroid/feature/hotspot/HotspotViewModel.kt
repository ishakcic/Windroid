package com.windroid.feature.hotspot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HotspotViewModel @Inject constructor(
    private val repo: HotspotRepository,
) : ViewModel() {
    val config: StateFlow<HotspotConfig> = repo.config

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun setEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val res = repo.toggleHotspot(enabled)
            _message.value = res.exceptionOrNull()?.message
        }
    }

    fun saveConfig(ssid: String, password: String) {
        val res = repo.updateCredentials(ssid, password)
        _message.value = if (res.isSuccess) "Hotspot bilgileri guncellendi" else res.exceptionOrNull()?.message
    }
}
