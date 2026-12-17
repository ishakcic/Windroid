package com.windroid.feature.hotspot

import com.windroid.core.root.usecase.HotspotUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class HotspotConfig(
    val ssid: String = "Windroid-Win11",
    val password: String = "12345678",
    val isEnabled: Boolean = false,
)

@Singleton
class HotspotRepository @Inject constructor(
    private val hotspotUseCase: HotspotUseCase,
) {
    private val _config = MutableStateFlow(HotspotConfig())
    val config: StateFlow<HotspotConfig> = _config.asStateFlow()

    suspend fun toggleHotspot(enabled: Boolean): Result<Unit> {
        val result = hotspotUseCase(enabled)
        return if (result.isSuccess && result.getOrNull()?.isSuccess == true) {
            _config.value = _config.value.copy(isEnabled = enabled)
            Result.success(Unit)
        } else {
            Result.failure(
                result.exceptionOrNull()
                    ?: SecurityException("Hotspot degistirmek icin root izni (Magisk/KernelSU) gereklidir.")
            )
        }
    }

    fun updateCredentials(ssid: String, password: String): Result<Unit> {
        if (ssid.isBlank()) return Result.failure(IllegalArgumentException("Ag adi bos olamaz"))
        if (password.length < 8) return Result.failure(IllegalArgumentException("Sifre en az 8 karakter olmalidir"))
        _config.value = _config.value.copy(ssid = ssid.trim(), password = password)
        return Result.success(Unit)
    }
}
