package com.windroid.core.root

import android.os.Build

/**
 * Tum sabit root komutlari, Android surum dallanmalari,
 * escapeShell guvenlik fonksiyonu ve tehlikeli komut listesi.
 * UI katmanindan direkt shell cagrisi KESINLIKLE yasaktir.
 */
object RootCommands {

    /** Kullanici girdisi iceren tum parametrelerde ZORUNLU kacis fonksiyonu */
    fun escapeShell(input: String): String {
        return "'" + input.replace("'", "'\''") + "'"
    }

    /** Onay dialog'u gerektiren tehlikeli komut desenleri */
    private val DANGEROUS_PREFIXES = listOf(
        "reboot",
        "svc power reboot",
        "svc power shutdown",
        "rm -rf",
        "dd ",
        "mkfs",
        "mount ",
        "pm uninstall",
    )

    fun isDangerousCommand(command: String): Boolean {
        val normalized = command.trim().lowercase()
        return DANGEROUS_PREFIXES.any { normalized.contains(it) }
    }

    // ---- Durum / Bilgi Komutlari ----
    const val GET_SELINUX = "getenforce"
    const val GET_KERNEL = "uname -r"
    const val GET_MAGISK_VERSION = "magisk -v 2>/dev/null || echo 'KernelSU/Diger'"
    const val CHECK_KSU = "ls /data/adb/ksu 2>/dev/null && echo 'KernelSU' || echo 'No'"

    // ---- Ag ve Baglanti ----
    fun airplaneMode(enabled: Boolean): String {
        val value = if (enabled) 1 else 0
        val state = if (enabled) "true" else "false"
        return "settings put global airplane_mode_on $value && am broadcast -a android.intent.action.AIRPLANE_MODE --ez state $state"
    }

    fun mobileData(enabled: Boolean): String {
        return if (enabled) "svc data enable" else "svc data disable"
    }

    fun wifi(enabled: Boolean): String {
        return if (enabled) "svc wifi enable" else "svc wifi disable"
    }

    fun hotspot(enabled: Boolean): String {
        // Android 11+ (API 30+) icin modern cmd tethering; eski surumlerde connectivity fallback
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (enabled) "cmd tethering start-tethering wifi" else "cmd tethering stop-tethering wifi"
        } else {
            if (enabled) "service call connectivity 24 i32 0" else "service call connectivity 25 i32 0"
        }
    }

    fun bluetooth(enabled: Boolean): String {
        // Android 10+ (API 29+) cmd bluetooth_manager; eski surumlerde service call
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (enabled) "cmd bluetooth_manager enable" else "cmd bluetooth_manager disable"
        } else {
            if (enabled) "service call bluetooth_manager 6" else "service call bluetooth_manager 8"
        }
    }

    fun location(enabled: Boolean): String {
        val mode = if (enabled) 3 else 0 // 3 = High Accuracy, 0 = Off
        return "settings put secure location_mode $mode"
    }

    // ---- Ekran ve Sistem ----
    fun nightMode(enabled: Boolean): String {
        return if (enabled) "cmd uimode night yes" else "cmd uimode night no"
    }

    fun screenBrightness(level: Int): String {
        val clamped = level.coerceIn(0, 255)
        return "settings put system screen_brightness $clamped"
    }

    fun animationScale(scale: Float): String {
        val safe = scale.coerceIn(0f, 2f)
        return "settings put global window_animation_scale $safe && " +
            "settings put global transition_animation_scale $safe && " +
            "settings put global animator_duration_scale $safe"
    }

    fun dnd(enabled: Boolean): String {
        return if (enabled) "cmd notification set_dnd on" else "cmd notification set_dnd off"
    }

    const val LOCK_SCREEN = "input keyevent 26"
    const val POWER_REBOOT = "svc power reboot"
    const val POWER_REBOOT_RECOVERY = "svc power reboot recovery"
    const val POWER_REBOOT_BOOTLOADER = "svc power reboot bootloader"
    const val POWER_SHUTDOWN = "svc power shutdown"

    // ---- Paket ve Izin Yonetimi ----
    fun batteryWhitelistAdd(packageName: String): String {
        return "dumpsys deviceidle whitelist +" + escapeShell(packageName)
    }

    fun batteryWhitelistRemove(packageName: String): String {
        return "dumpsys deviceidle whitelist -" + escapeShell(packageName)
    }

    fun uninstallSystemAppForUser(packageName: String): String {
        return "pm uninstall -k --user 0 " + escapeShell(packageName)
    }

    fun grantPermission(packageName: String, permission: String): String {
        return "pm grant " + escapeShell(packageName) + " " + escapeShell(permission)
    }

    fun forceStopApp(packageName: String): String {
        return "am force-stop " + escapeShell(packageName)
    }

    fun logcat(lines: Int = 500): String {
        val safeLines = lines.coerceIn(10, 5000)
        return "logcat -d -t $safeLines"
    }

    // ---- Root Dosya Yonetimi ----
    fun listDir(path: String): String = "ls -la " + escapeShell(path)
    fun readTextFile(path: String): String = "cat " + escapeShell(path)
    fun readBinaryBase64(path: String): String = "base64 " + escapeShell(path)
    fun copyFile(src: String, dst: String): String = "cp -rf " + escapeShell(src) + " " + escapeShell(dst)
    fun moveFile(src: String, dst: String): String = "mv " + escapeShell(src) + " " + escapeShell(dst)
    fun removeFile(path: String): String = "rm -rf " + escapeShell(path)
    fun makeDir(path: String): String = "mkdir -p " + escapeShell(path)
}
