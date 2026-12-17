package com.windroid.core.root

import com.windroid.core.data.db.AuditLogDao
import com.windroid.core.data.db.AuditLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tum root islemlerinin tek giris noktasi.
 * UI ve ViewModel'ler yalnizca UseCase veya bu repository uzerinden iletisim kurar.
 */
@Singleton
class RootRepository @Inject constructor(
    private val rootManager: RootManager,
    private val auditLogDao: AuditLogDao,
) {
    val isRooted: StateFlow<Boolean> = rootManager.isRooted
    val rootInfo: StateFlow<RootDeviceInfo> = rootManager.rootInfo

    fun observeAuditLogs(limit: Int = 200): Flow<List<AuditLogEntity>> =
        auditLogDao.observeRecent(limit)

    suspend fun clearAuditLogs() = auditLogDao.clearAll()

    suspend fun requestRootAccess(): Boolean = rootManager.requestRootAccess()
    suspend fun refreshInfo(): RootDeviceInfo = rootManager.refreshDeviceInfo()

    suspend fun setAirplaneMode(enabled: Boolean) = rootManager.execute(RootCommands.airplaneMode(enabled))
    suspend fun setMobileData(enabled: Boolean) = rootManager.execute(RootCommands.mobileData(enabled))
    suspend fun setWifi(enabled: Boolean) = rootManager.execute(RootCommands.wifi(enabled))
    suspend fun setHotspot(enabled: Boolean) = rootManager.execute(RootCommands.hotspot(enabled))
    suspend fun setBluetooth(enabled: Boolean) = rootManager.execute(RootCommands.bluetooth(enabled))
    suspend fun setLocation(enabled: Boolean) = rootManager.execute(RootCommands.location(enabled))
    suspend fun setNightMode(enabled: Boolean) = rootManager.execute(RootCommands.nightMode(enabled))
    suspend fun setScreenBrightness(level: Int) = rootManager.execute(RootCommands.screenBrightness(level))
    suspend fun setAnimationScale(scale: Float) = rootManager.execute(RootCommands.animationScale(scale))
    suspend fun setDnd(enabled: Boolean) = rootManager.execute(RootCommands.dnd(enabled))

    suspend fun lockScreen() = rootManager.execute(RootCommands.LOCK_SCREEN)
    suspend fun reboot(confirmed: Boolean) = rootManager.execute(RootCommands.POWER_REBOOT, confirmed)
    suspend fun rebootRecovery(confirmed: Boolean) = rootManager.execute(RootCommands.POWER_REBOOT_RECOVERY, confirmed)
    suspend fun rebootBootloader(confirmed: Boolean) = rootManager.execute(RootCommands.POWER_REBOOT_BOOTLOADER, confirmed)
    suspend fun shutdown(confirmed: Boolean) = rootManager.execute(RootCommands.POWER_SHUTDOWN, confirmed)

    suspend fun addToBatteryWhitelist(pkg: String) = rootManager.execute(RootCommands.batteryWhitelistAdd(pkg))
    suspend fun removeFromBatteryWhitelist(pkg: String) = rootManager.execute(RootCommands.batteryWhitelistRemove(pkg))
    suspend fun uninstallSystemApp(pkg: String, confirmed: Boolean) =
        rootManager.execute(RootCommands.uninstallSystemAppForUser(pkg), confirmed)
    suspend fun grantPermission(pkg: String, perm: String) =
        rootManager.execute(RootCommands.grantPermission(pkg, perm))
    suspend fun forceStopApp(pkg: String) = rootManager.execute(RootCommands.forceStopApp(pkg))
    suspend fun readLogcat(lines: Int = 500) = rootManager.execute(RootCommands.logcat(lines))

    // Root Dosya Islemleri
    suspend fun listRootDir(path: String) = rootManager.execute(RootCommands.listDir(path))
    suspend fun readRootText(path: String) = rootManager.execute(RootCommands.readTextFile(path))
    suspend fun readRootBase64(path: String) = rootManager.execute(RootCommands.readBinaryBase64(path))
    suspend fun copyRoot(src: String, dst: String) = rootManager.execute(RootCommands.copyFile(src, dst))
    suspend fun moveRoot(src: String, dst: String) = rootManager.execute(RootCommands.moveFile(src, dst))
    suspend fun deleteRoot(path: String, confirmed: Boolean) = rootManager.execute(RootCommands.removeFile(path), confirmed)
    suspend fun mkdirRoot(path: String) = rootManager.execute(RootCommands.makeDir(path))
}
