package com.windroid.feature.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.windroid.core.data.model.AppEntry
import com.windroid.core.data.model.NotificationItem
import com.windroid.core.data.model.PowerAction
import com.windroid.core.data.prefs.WindroidPrefs
import com.windroid.core.data.repo.AppRepository
import com.windroid.core.data.repo.UsageStatsRepository
import com.windroid.core.root.RootRepository
import com.windroid.core.root.usecase.AirplaneModeUseCase
import com.windroid.core.root.usecase.BluetoothUseCase
import com.windroid.core.root.usecase.BrightnessUseCase
import com.windroid.core.root.usecase.DndUseCase
import com.windroid.core.root.usecase.HotspotUseCase
import com.windroid.core.root.usecase.LocationUseCase
import com.windroid.core.root.usecase.PowerUseCase
import com.windroid.core.root.usecase.WifiRootUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ActiveWindow {
    NONE,
    SETTINGS,
    FILES,
    DIALER,
    MESSAGING,
    ROOT_TEST,
}

data class LauncherUiState(
    val apps: List<AppEntry> = emptyList(),
    val recentApps: List<AppEntry> = emptyList(),
    val startMenuOpen: Boolean = false,
    val actionCenterOpen: Boolean = false,
    val altTabOpen: Boolean = false,
    val activeWindow: ActiveWindow = ActiveWindow.NONE,
    val startSearch: String = "",
    val notifications: List<NotificationItem> = emptyList(),
    val wifiOn: Boolean = true,
    val bluetoothOn: Boolean = false,
    val airplaneOn: Boolean = false,
    val hotspotOn: Boolean = false,
    val dndOn: Boolean = false,
    val locationOn: Boolean = true,
    val batterySaverOn: Boolean = false,
    val brightness: Float = 160f,
    val toastMessage: String? = null,
)

@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val appRepo: AppRepository,
    private val usageRepo: UsageStatsRepository,
    private val prefs: WindroidPrefs,
    val rootRepository: RootRepository,
    private val wifiUseCase: WifiRootUseCase,
    private val bluetoothUseCase: BluetoothUseCase,
    private val airplaneUseCase: AirplaneModeUseCase,
    private val hotspotUseCase: HotspotUseCase,
    private val dndUseCase: DndUseCase,
    private val locationUseCase: LocationUseCase,
    private val brightnessUseCase: BrightnessUseCase,
    private val powerUseCase: PowerUseCase,
) : ViewModel() {

    val darkTheme: StateFlow<Boolean> = prefs.darkTheme.stateIn(viewModelScope, SharingStarted.Lazily, true)
    val isRooted: StateFlow<Boolean> = rootRepository.isRooted

    private val _state = MutableStateFlow(LauncherUiState())
    val state: StateFlow<LauncherUiState> = _state.asStateFlow()

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            val all = appRepo.getLaunchableApps().getOrDefault(emptyList())
            val recentsPkg = usageRepo.getRecentPackages(6).getOrDefault(emptyList())
            val recents = recentsPkg.mapNotNull { pkg -> all.find { it.packageName == pkg } }
            _state.update { it.copy(apps = all, recentApps = recents.ifEmpty { all.take(6) }) }
        }
    }

    fun toggleStartMenu() {
        _state.update { it.copy(startMenuOpen = !it.startMenuOpen, actionCenterOpen = false) }
    }

    fun closeStartMenu() {
        _state.update { it.copy(startMenuOpen = false, startSearch = "") }
    }

    fun toggleActionCenter() {
        _state.update { it.copy(actionCenterOpen = !it.actionCenterOpen, startMenuOpen = false) }
    }

    fun closeActionCenter() {
        _state.update { it.copy(actionCenterOpen = false) }
    }

    fun openWindow(window: ActiveWindow) {
        _state.update { it.copy(activeWindow = window, startMenuOpen = false, actionCenterOpen = false, altTabOpen = false) }
    }

    fun closeWindow() {
        _state.update { it.copy(activeWindow = ActiveWindow.NONE) }
    }

    fun toggleAltTab() {
        _state.update { it.copy(altTabOpen = !it.altTabOpen, startMenuOpen = false, actionCenterOpen = false) }
    }

    fun updateStartSearch(q: String) {
        _state.update { it.copy(startSearch = q) }
    }

    fun launchApp(pkg: String) {
        appRepo.launchApp(pkg)
        closeStartMenu()
    }

    fun clearNotifications() {
        _state.update { it.copy(notifications = emptyList()) }
    }

    fun dismissToast() {
        _state.update { it.copy(toastMessage = null) }
    }

    fun toggleQuickWifi() = quickRoot("Wi-Fi", !_state.value.wifiOn, { wifiUseCase(it) }) { copy(wifiOn = it) }
    fun toggleQuickBluetooth() = quickRoot("Bluetooth", !_state.value.bluetoothOn, { bluetoothUseCase(it) }) { copy(bluetoothOn = it) }
    fun toggleQuickAirplane() = quickRoot("Ucak modu", !_state.value.airplaneOn, { airplaneUseCase(it) }) { copy(airplaneOn = it) }
    fun toggleQuickHotspot() = quickRoot("Hotspot", !_state.value.hotspotOn, { hotspotUseCase(it) }) { copy(hotspotOn = it) }
    fun toggleQuickDnd() = quickRoot("Rahatsiz etme", !_state.value.dndOn, { dndUseCase(it) }) { copy(dndOn = it) }
    fun toggleQuickLocation() = quickRoot("Konum", !_state.value.locationOn, { locationUseCase(it) }) { copy(locationOn = it) }
    fun toggleQuickBatterySaver() { _state.update { it.copy(batterySaverOn = !it.batterySaverOn) } }

    fun setQuickBrightness(value: Float) {
        _state.update { it.copy(brightness = value) }
        viewModelScope.launch { brightnessUseCase(value.toInt()) }
    }

    fun executePower(action: PowerAction, confirmed: Boolean = false) {
        viewModelScope.launch {
            val res = when (action) {
                PowerAction.SLEEP, PowerAction.LOCK -> powerUseCase.lock()
                PowerAction.RESTART -> powerUseCase.reboot(confirmed)
                PowerAction.RECOVERY -> powerUseCase.rebootRecovery(confirmed)
                PowerAction.BOOTLOADER -> powerUseCase.rebootBootloader(confirmed)
                PowerAction.SHUTDOWN -> powerUseCase.shutdown(confirmed)
            }
            if (res.isFailure) {
                _state.update { it.copy(toastMessage = res.exceptionOrNull()?.message ?: "Root izni gerekli") }
            }
            closeStartMenu()
        }
    }

    private fun quickRoot(
        label: String,
        target: Boolean,
        action: suspend (Boolean) -> Result<*>,
        reducer: LauncherUiState.(Boolean) -> LauncherUiState,
    ) {
        viewModelScope.launch {
            val res = action(target)
            if (res.isSuccess) {
                _state.update { it.reducer(target) }
            } else {
                _state.update { it.copy(toastMessage = "$label icin root izni gerekli") }
            }
        }
    }
}
