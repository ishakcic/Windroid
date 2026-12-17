package com.windroid.core.data.di

import android.content.Context
import androidx.room.Room
import com.windroid.core.data.db.AuditLogDao
import com.windroid.core.data.db.DesktopIconDao
import com.windroid.core.data.db.FavoriteContactDao
import com.windroid.core.data.db.PinnedAppDao
import com.windroid.core.data.db.SmsScheduleDao
import com.windroid.core.data.db.WindroidDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WindroidDatabase {
        return Room.databaseBuilder(
            context,
            WindroidDatabase::class.java,
            "windroid.db",
        ).fallbackToDestructiveMigration().build()
    }

    @Provides fun providePinnedAppDao(db: WindroidDatabase): PinnedAppDao = db.pinnedAppDao()
    @Provides fun provideDesktopIconDao(db: WindroidDatabase): DesktopIconDao = db.desktopIconDao()
    @Provides fun provideAuditLogDao(db: WindroidDatabase): AuditLogDao = db.auditLogDao()
    @Provides fun provideSmsScheduleDao(db: WindroidDatabase): SmsScheduleDao = db.smsScheduleDao()
    @Provides fun provideFavoriteContactDao(db: WindroidDatabase): FavoriteContactDao = db.favoriteContactDao()
}
