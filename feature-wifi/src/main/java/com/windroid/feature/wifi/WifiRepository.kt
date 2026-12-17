package com.windroid.feature.wifi

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Build
import com.windroid.core.root.usecase.WifiRootUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class WifiNetworkItem(
    val ssid: String,
    val bssid: String,
    val signalLevel: Int,
    val isSecured: Boolean,
    val isConnected: Boolean,
)

@Singleton
class WifiRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val wifiRootUseCase: WifiRootUseCase,
) {
    private val wifiManager: WifiManager?
        get() = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    fun isWifiEnabled(): Boolean = wifiManager?.isWifiEnabled == true

    /**
     * Android 10+ (API 29+) uzerinde WifiManager.setWifiEnabled kisitli oldugu icin
     * once root (svc wifi enable/disable) dener, root yoksa API 28 altinda direkt API kullanir.
     */
    suspend fun setWifiEnabled(enabled: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        val rootResult = wifiRootUseCase(enabled)
        if (rootResult.isSuccess && rootResult.getOrNull()?.isSuccess == true) {
            return@withContext Result.success(Unit)
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            @Suppress("DEPRECATION")
            val ok = wifiManager?.setWifiEnabled(enabled) == true
            if (ok) return@withContext Result.success(Unit)
        }
        Result.failure(
            SecurityException("WiFi durumu degistirilemedi. Android 10+ icin root izni gereklidir.")
        )
    }

    @SuppressLint("MissingPermission")
    suspend fun scanNetworks(): Result<List<WifiNetworkItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val wm = wifiManager ?: return@runCatching emptyList()
            @Suppress("DEPRECATION")
            wm.startScan()
            @Suppress("DEPRECATION")
            val connectedSsid = wm.connectionInfo?.ssid?.trim('"').orEmpty()
            val results: List<ScanResult> = wm.scanResults.orEmpty()
            results
                .filter { !it.SSID.isNullOrBlank() }
                .distinctBy { it.SSID }
                .map { res ->
                    WifiNetworkItem(
                        ssid = res.SSID,
                        bssid = res.BSSID.orEmpty(),
                        signalLevel = WifiManager.calculateSignalLevel(res.level, 4),
                        isSecured = res.capabilities.contains("WPA") || res.capabilities.contains("WEP"),
                        isConnected = res.SSID == connectedSsid,
                    )
                }
                .sortedWith(compareByDescending<WifiNetworkItem> { it.isConnected }.thenByDescending { it.signalLevel })
        }
    }
}
