package com.windroid.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.windroid.core.data.db.AuditLogEntity
import com.windroid.core.root.RootDeviceInfo
import com.windroid.core.root.RootRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SettingsCategory(val title: String) {
    SYSTEM("Sistem"),
    BLUETOOTH("Bluetooth ve cihazlar"),
    NETWORK("Ag ve Internet"),
    PERSONALIZATION("Kisisellestirme"),
    APPS("Uygulamalar"),
    ACCOUNTS("Hesaplar"),
    TIME_LANGUAGE("Zaman ve Dil"),
    GAMING("Oyun"),
    ACCESSIBILITY("Erisilebilirlik"),
    PRIVACY("Gizlilik ve guvenlik"),
    UPDATE("Sistem Guncelleme"),
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val systemRepo: SystemSettingsRepository,
    val rootRepository: RootRepository,
) : ViewModel() {
    val isRooted: StateFlow<Boolean> = rootRepository.isRooted
    val rootInfo: StateFlow<RootDeviceInfo> = rootRepository.rootInfo
    val darkTheme: StateFlow<Boolean> = systemRepo.darkTheme.stateIn(viewModelScope, SharingStarted.Lazily, true)
    val dynamicColor: StateFlow<Boolean> = systemRepo.dynamicColor.stateIn(viewModelScope, SharingStarted.Lazily, false)
    val auditLogs: StateFlow<List<AuditLogEntity>> = rootRepository.observeAuditLogs(200)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedCategory = MutableStateFlow(SettingsCategory.SYSTEM)
    val selectedCategory: StateFlow<SettingsCategory> = _selectedCategory.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val batteryPercent: Int get() = systemRepo.getBatteryPercent()
    val storageSummary: StorageSummary get() = systemRepo.getStorageSummary()

    fun selectCategory(category: SettingsCategory) {
        _selectedCategory.value = category
    }

    fun requestRoot() {
        viewModelScope.launch {
            val granted = rootRepository.requestRootAccess()
            _snackbarMessage.value = if (granted) "Root izni onaylandi" else "Root izni reddedildi — kisitli mod aktif"
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { systemRepo.setDarkTheme(enabled) }
    }

    fun toggleDynamicColor(enabled: Boolean) {
        viewModelScope.launch { systemRepo.setDynamicColor(enabled) }
    }

    fun toggleAirplaneMode(enabled: Boolean) = runRootAction("Ucak modu") { systemRepo.setAirplaneMode(enabled) }
    fun toggleMobileData(enabled: Boolean) = runRootAction("Mobil veri") { systemRepo.setMobileData(enabled) }
    fun toggleBluetooth(enabled: Boolean) = runRootAction("Bluetooth") { systemRepo.setBluetooth(enabled) }
    fun toggleLocation(enabled: Boolean) = runRootAction("Konum") { systemRepo.setLocation(enabled) }
    fun toggleDnd(enabled: Boolean) = runRootAction("Rahatsiz etme") { systemRepo.setDnd(enabled) }

    fun setBrightness(value: Int) {
        viewModelScope.launch { systemRepo.setBrightness(value) }
    }

    fun setAnimationScale(scale: Float) = runRootAction("Animasyon olcegi") { systemRepo.setAnimationScale(scale) }

    fun getMediaVolumeRatio(): Float = systemRepo.getMediaVolumeRatio()
    fun setMediaVolumeRatio(ratio: Float) = systemRepo.setMediaVolumeRatio(ratio)

    fun clearAuditLogs() {
        viewModelScope.launch { rootRepository.clearAuditLogs() }
    }

    fun dismissMessage() {
        _snackbarMessage.value = null
    }

    private fun runRootAction(name: String, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            val res = block()
            _snackbarMessage.value = if (res.isSuccess) {
                "$name guncellendi"
            } else {
                res.exceptionOrNull()?.message ?: "Root izni gerekli"
            }
        }
    }
}
