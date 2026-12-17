package com.windroid.core.root.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.windroid.core.root.BuildConfig
import com.windroid.core.root.RootRepository
import com.windroid.core.ui.components.Win11Badge
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SettingCard
import com.windroid.core.ui.theme.Win11Theme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RootTestViewModel @Inject constructor(
    val rootRepository: RootRepository,
) : ViewModel()

/**
 * Sadece DEBUG build'lerde calisan root komut dogrulama ekrani.
 * Release derlemelerinde kapali tutulur.
 */
@Composable
fun RootTestScreen(
    viewModel: RootTestViewModel = hiltViewModel(),
) {
    val colors = Win11Theme.colors
    if (!BuildConfig.DEBUG) {
        Text("RootTestScreen yalnizca debug build'de aktiftir.", color = colors.textSecondary, modifier = Modifier.padding(16.dp))
        return
    }

    val isRooted by viewModel.rootRepository.isRooted.collectAsState()
    val info by viewModel.rootRepository.rootInfo.collectAsState()
    val scope = rememberCoroutineScope()
    val statuses = remember { mutableStateMapOf<String, String>() }

    val tests = listOf<Pair<String, suspend () -> Result<Any>>>(
        "SELinux & Kernel Bilgisi" to { runCatching { viewModel.rootRepository.refreshInfo() } },
        "WiFi Ac (svc wifi enable)" to { viewModel.rootRepository.setWifi(true) },
        "DND Kapat (cmd notification)" to { viewModel.rootRepository.setDnd(false) },
        "Animasyon 0.5x" to { viewModel.rootRepository.setAnimationScale(0.5f) },
        "Logcat (son 50 satir)" to { viewModel.rootRepository.readLogcat(50) },
        "/system dizin listele" to { viewModel.rootRepository.listRootDir("/system") },
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Root Test Laboratuvari (DEBUG)", style = Win11Theme.typography.title, color = colors.textPrimary)
            Win11Badge(
                text = if (isRooted) "${info.managerName} AKTIF" else "ROOT YOK",
                color = if (isRooted) colors.success else colors.danger,
            )
        }
        Win11Button(
            text = "Root Izni Iste / Yenile",
            primary = true,
            onClick = { scope.launch { viewModel.rootRepository.requestRootAccess() } },
        )
        Spacer(Modifier.height(4.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tests) { (label, action) ->
                val resultText = statuses[label] ?: "Calistirilmadi"
                Win11SettingCard(
                    title = label,
                    subtitle = resultText,
                    trailing = {
                        Win11Button(
                            text = "Test",
                            onClick = {
                                scope.launch {
                                    val res = action()
                                    statuses[label] = if (res.isSuccess) "BASARILI" else "HATA: ${res.exceptionOrNull()?.message}"
                                }
                            },
                        )
                    },
                )
            }
        }
    }
}
