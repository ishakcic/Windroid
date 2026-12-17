package com.windroid.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pinned_apps")
data class PinnedAppEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val position: Int,
    val showOnTaskbar: Boolean = false,
)

@Entity(tableName = "desktop_icons")
data class DesktopIconEntity(
    @PrimaryKey val id: String,
    val packageName: String,
    val label: String,
    val gridX: Int,
    val gridY: Int,
    val isShortcut: Boolean = false,
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val command: String,
    val exitCode: Int,
    val outputPreview: String,
    val success: Boolean,
    val userId: String = "owner",
)

@Entity(tableName = "scheduled_sms")
data class SmsScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val address: String,
    val body: String,
    val scheduledAtMillis: Long,
    val sent: Boolean = false,
)

@Entity(tableName = "favorite_contacts")
data class FavoriteContactEntity(
    @PrimaryKey val contactId: String,
    val displayName: String,
    val phoneNumber: String,
    val orderIndex: Int = 0,
)
