package com.windroid.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        PinnedAppEntity::class,
        DesktopIconEntity::class,
        AuditLogEntity::class,
        SmsScheduleEntity::class,
        FavoriteContactEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class WindroidDatabase : RoomDatabase() {
    abstract fun pinnedAppDao(): PinnedAppDao
    abstract fun desktopIconDao(): DesktopIconDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun smsScheduleDao(): SmsScheduleDao
    abstract fun favoriteContactDao(): FavoriteContactDao
}
