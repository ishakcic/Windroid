package com.windroid.core.data.model

import android.graphics.drawable.Drawable

data class AppEntry(
    val packageName: String,
    val label: String,
    val icon: Drawable? = null,
    val isSystemApp: Boolean = false,
    val lastUsedTime: Long = 0L,
)

data class NotificationItem(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val isOngoing: Boolean = false,
)

enum class PowerAction {
    SLEEP,
    LOCK,
    RESTART,
    RECOVERY,
    BOOTLOADER,
    SHUTDOWN,
}
