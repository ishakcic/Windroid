package com.windroid.core.root

import com.topjohnwu.superuser.Shell
import com.windroid.core.data.db.AuditLogDao
import com.windroid.core.data.db.AuditLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class RootExecutionResult(
    val command: String,
    val exitCode: Int,
    val output: List<String>,
    val error: List<String>,
    val isSuccess: Boolean,
)

data class RootDeviceInfo(
    val isRooted: Boolean,
    val managerName: String,
    val version: String,
    val selinux: String,
    val kernel: String,
)

/**
 * libsu (Magisk / KernelSU) tabanli merkezi Root Yonetici.
 * Tum komutlar bu siniftan gecer ve Room AuditLog tablosuna kaydedilir.
 */
@Singleton
class RootManager @Inject constructor(
    private val auditLogDao: AuditLogDao,
) {
    private val _isRooted = MutableStateFlow(false)
    val isRooted: StateFlow<Boolean> = _isRooted.asStateFlow()

    private val _rootInfo = MutableStateFlow(
        RootDeviceInfo(
            isRooted = false,
            managerName = "Yok",
            version = "-",
            selinux = "Bilinmiyor",
            kernel = "-",
        )
    )
    val rootInfo: StateFlow<RootDeviceInfo> = _rootInfo.asStateFlow()

    /** Uygulama acilisinda veya kullanici "Root izni ver" butonuna bastiginda cagrilir */
    suspend fun requestRootAccess(): Boolean = withContext(Dispatchers.IO) {
        val shell = runCatching { Shell.getShell() }.getOrNull()
        val granted = shell?.isRoot == true
        _isRooted.value = granted
        if (granted) {
            refreshDeviceInfo()
        }
        granted
    }

    suspend fun refreshDeviceInfo(): RootDeviceInfo = withContext(Dispatchers.IO) {
        if (!_isRooted.value) {
            return@withContext _rootInfo.value
        }
        val selinux = execRaw(RootCommands.GET_SELINUX).output.firstOrNull().orEmpty().ifBlank { "Bilinmiyor" }
        val kernel = execRaw(RootCommands.GET_KERNEL).output.firstOrNull().orEmpty().ifBlank { "-" }
        val ksuCheck = execRaw(RootCommands.CHECK_KSU).output.joinToString(" ")
        val magiskVer = execRaw(RootCommands.GET_MAGISK_VERSION).output.firstOrNull().orEmpty().ifBlank { "-" }
        val manager = if (ksuCheck.contains("KernelSU")) "KernelSU" else "Magisk"
        val info = RootDeviceInfo(
            isRooted = true,
            managerName = manager,
            version = magiskVer,
            selinux = selinux,
            kernel = kernel,
        )
        _rootInfo.value = info
        info
    }

    /** Tek seferlik guvenli komut calistirma + AuditLog kaydi */
    suspend fun execute(
        command: String,
        confirmedDangerous: Boolean = false,
    ): Result<RootExecutionResult> = withContext(Dispatchers.IO) {
        if (!_isRooted.value) {
            return@withContext Result.failure(SecurityException("Root izni aktif degil"))
        }
        if (RootCommands.isDangerousCommand(command) && !confirmedDangerous) {
            return@withContext Result.failure(
                SecurityException("Tehlikeli komut kullanici onayi olmadan calistirilamaz: $command")
            )
        }
        runCatching {
            val res = execRaw(command)
            auditLogDao.insert(
                AuditLogEntity(
                    timestamp = System.currentTimeMillis(),
                    command = command,
                    exitCode = res.exitCode,
                    outputPreview = res.output.joinToString("\n").take(300),
                    success = res.isSuccess,
                )
            )
            res
        }
    }

    /** Uzun suren veya reaktif akis gerektiren komutlar icin Flow */
    fun executeAsFlow(
        command: String,
        confirmedDangerous: Boolean = false,
    ): Flow<Result<RootExecutionResult>> = flow {
        emit(execute(command, confirmedDangerous))
    }.flowOn(Dispatchers.IO)

    private fun execRaw(command: String): RootExecutionResult {
        val result = Shell.cmd(command).exec()
        return RootExecutionResult(
            command = command,
            exitCode = result.code,
            output = result.out,
            error = result.err,
            isSuccess = result.isSuccess,
        )
    }
}
