package com.windroid.core.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PinnedAppDao {
    @Query("SELECT * FROM pinned_apps ORDER BY position ASC")
    fun observeAll(): Flow<List<PinnedAppEntity>>

    @Query("SELECT * FROM pinned_apps WHERE showOnTaskbar = 1 ORDER BY position ASC LIMIT 5")
    fun observeTaskbarPinned(): Flow<List<PinnedAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PinnedAppEntity)

    @Query("DELETE FROM pinned_apps WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)
}

@Dao
interface DesktopIconDao {
    @Query("SELECT * FROM desktop_icons ORDER BY gridY ASC, gridX ASC")
    fun observeAll(): Flow<List<DesktopIconEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DesktopIconEntity)

    @Delete
    suspend fun delete(entity: DesktopIconEntity)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 200): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insert(entity: AuditLogEntity)

    @Query("DELETE FROM audit_logs")
    suspend fun clearAll()
}

@Dao
interface SmsScheduleDao {
    @Query("SELECT * FROM scheduled_sms WHERE sent = 0 ORDER BY scheduledAtMillis ASC")
    fun observePending(): Flow<List<SmsScheduleEntity>>

    @Insert
    suspend fun insert(entity: SmsScheduleEntity): Long

    @Query("UPDATE scheduled_sms SET sent = 1 WHERE id = :id")
    suspend fun markSent(id: Long)

    @Query("DELETE FROM scheduled_sms WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FavoriteContactDao {
    @Query("SELECT * FROM favorite_contacts ORDER BY orderIndex ASC, displayName ASC")
    fun observeAll(): Flow<List<FavoriteContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoriteContactEntity)

    @Query("DELETE FROM favorite_contacts WHERE contactId = :contactId")
    suspend fun deleteById(contactId: String)
}
