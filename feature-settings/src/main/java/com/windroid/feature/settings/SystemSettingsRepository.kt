package com.windroid.feature.settings

import android.content.Context
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import com.windroid.core.data.prefs.WindroidPrefs
import com.windroid.core.root.usecase.AirplaneModeUseCase
import com.windroid.core.root.usecase.AnimationScaleUseCase
import com.windroid.core.root.usecase.BluetoothUseCase
import com.windroid.core.root.usecase.BrightnessUseCase
import com.windroid.core.root.usecase.DndUseCase
import com.windroid.core.root.usecase.LocationUseCase
import com.windroid.core.root.usecase.MobileDataUseCase
import com.windroid.core.root.usecase.NightModeUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

data class StorageSummary(
    val usedGb: Float,
    val totalGb: Float,
)

@Singleton
class SystemSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefs: WindroidPrefs,
    private val airplaneModeUseCase: AirplaneModeUseCase,
    private val mobileDataUseCase: MobileDataUseCase,
    private val bluetoothUseCase: BluetoothUseCase,
    private val locationUseCase: LocationUseCase,
    private val nightModeUseCase: NightModeUseCase,
    private val brightnessUseCase: BrightnessUseCase,
    private val animationScaleUseCase: AnimationScaleUseCase,
    private val dndUseCase: DndUseCase,
) {
    private val audioManager get() = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val batteryManager get() = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager

    val darkTheme: Flow<Boolean> = prefs.darkTheme
    val dynamicColor: Flow<Boolean> = prefs.dynamicColor
    val languageTag: Flow<String> = prefs.languageTag

    suspend fun setDarkTheme(enabled: Boolean) {
        prefs.setDarkTheme(enabled)
        nightModeUseCase(enabled)
    }

    suspend fun setDynamicColor(enabled: Boolean) = prefs.setDynamicColor(enabled)
    suspend fun setLanguageTag(tag: String) = prefs.setLanguageTag(tag)

    suspend fun setAirplaneMode(enabled: Boolean) = airplaneModeUseCase(enabled)
    suspend fun setMobileData(enabled: Boolean) = mobileDataUseCase(enabled)
    suspend fun setBluetooth(enabled: Boolean) = bluetoothUseCase(enabled)
    suspend fun setLocation(enabled: Boolean) = locationUseCase(enabled)
    suspend fun setDnd(enabled: Boolean) = dndUseCase(enabled)
    suspend fun setAnimationScale(scale: Float) = animationScaleUseCase(scale)

    suspend fun setBrightness(level: Int): Result<Unit> {
        val clamped = level.coerceIn(0, 255)
        val rootRes = brightnessUseCase(clamped)
        if (rootRes.isSuccess && rootRes.getOrNull()?.isSuccess == true) {
            return Result.success(Unit)
        }
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.System.canWrite(context)) {
                Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, clamped)
            }
        }
    }

    fun getMediaVolumeRatio(): Float {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max
    }

    fun setMediaVolumeRatio(ratio: Float) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (ratio.coerceIn(0f, 1f) * max).toInt()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    fun getBatteryPercent(): Int =
        batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)

    fun getStorageSummary(): StorageSummary {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes / (1024f * 1024f * 1024f)
        val free = stat.availableBytes / (1024f * 1024f * 1024f)
        return StorageSummary(usedGb = (total - free).coerceAtLeast(0f), totalGb = total)
    }
}
