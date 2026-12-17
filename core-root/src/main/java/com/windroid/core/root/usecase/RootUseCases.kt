package com.windroid.core.root.usecase

import com.windroid.core.root.RootExecutionResult
import com.windroid.core.root.RootRepository
import javax.inject.Inject

class AirplaneModeUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(enabled: Boolean): Result<RootExecutionResult> = repo.setAirplaneMode(enabled)
}

class MobileDataUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(enabled: Boolean): Result<RootExecutionResult> = repo.setMobileData(enabled)
}

class WifiRootUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(enabled: Boolean): Result<RootExecutionResult> = repo.setWifi(enabled)
}

class HotspotUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(enabled: Boolean): Result<RootExecutionResult> = repo.setHotspot(enabled)
}

class BluetoothUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(enabled: Boolean): Result<RootExecutionResult> = repo.setBluetooth(enabled)
}

class LocationUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(enabled: Boolean): Result<RootExecutionResult> = repo.setLocation(enabled)
}

class NightModeUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(enabled: Boolean): Result<RootExecutionResult> = repo.setNightMode(enabled)
}

class BrightnessUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(level: Int): Result<RootExecutionResult> = repo.setScreenBrightness(level)
}

class AnimationScaleUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(scale: Float): Result<RootExecutionResult> = repo.setAnimationScale(scale)
}

class DndUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(enabled: Boolean): Result<RootExecutionResult> = repo.setDnd(enabled)
}

class PowerUseCase @Inject constructor(private val repo: RootRepository) {
    suspend fun lock() = repo.lockScreen()
    suspend fun reboot(confirmed: Boolean) = repo.reboot(confirmed)
    suspend fun rebootRecovery(confirmed: Boolean) = repo.rebootRecovery(confirmed)
    suspend fun rebootBootloader(confirmed: Boolean) = repo.rebootBootloader(confirmed)
    suspend fun shutdown(confirmed: Boolean) = repo.shutdown(confirmed)
}

class BatteryWhitelistUseCase @Inject constructor(private val repo: RootRepository) {
    suspend fun add(packageName: String) = repo.addToBatteryWhitelist(packageName)
    suspend fun remove(packageName: String) = repo.removeFromBatteryWhitelist(packageName)
}

class PackageRootUseCase @Inject constructor(private val repo: RootRepository) {
    suspend fun forceStop(packageName: String) = repo.forceStopApp(packageName)
    suspend fun grantPermission(packageName: String, permission: String) = repo.grantPermission(packageName, permission)
    suspend fun uninstallSystemApp(packageName: String, confirmed: Boolean) = repo.uninstallSystemApp(packageName, confirmed)
}

class LogcatUseCase @Inject constructor(private val repo: RootRepository) {
    suspend operator fun invoke(lines: Int = 500) = repo.readLogcat(lines)
}

class RootFileUseCase @Inject constructor(private val repo: RootRepository) {
    suspend fun list(path: String) = repo.listRootDir(path)
    suspend fun readText(path: String) = repo.readRootText(path)
    suspend fun readBase64(path: String) = repo.readRootBase64(path)
    suspend fun copy(src: String, dst: String) = repo.copyRoot(src, dst)
    suspend fun move(src: String, dst: String) = repo.moveRoot(src, dst)
    suspend fun delete(path: String, confirmed: Boolean) = repo.deleteRoot(path, confirmed)
    suspend fun mkdir(path: String) = repo.mkdirRoot(path)
}
