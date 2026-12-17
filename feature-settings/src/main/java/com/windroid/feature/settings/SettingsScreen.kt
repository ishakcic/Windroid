package com.windroid.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturb
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.windroid.core.ui.components.MicaSurface
import com.windroid.core.ui.components.Win11Badge
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SettingCard
import com.windroid.core.ui.components.Win11Toggle
import com.windroid.core.ui.theme.Win11Dimens
import com.windroid.core.ui.theme.Win11Theme
import com.windroid.feature.hotspot.HotspotSettingsScreen
import com.windroid.feature.wifi.WifiSettingsScreen

/**
 * Windows 11 Settings birebir klonu:
 * Sol navigasyon menusu + Sag icerik paneli.
 * Stock Android ayarlarina yonlendirme YOKTUR; tum islemler kendi UI + root ile calisir.
 */
@Composable
fun SettingsScreen(
    onOpenRootTest: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val colors = Win11Theme.colors
    val selected by viewModel.selectedCategory.collectAsState()
    val isRooted by viewModel.isRooted.collectAsState()
    val rootInfo by viewModel.rootInfo.collectAsState()
    val darkTheme by viewModel.darkTheme.collectAsState()
    val dynamicColor by viewModel.dynamicColor.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val snackbar by viewModel.snackbarMessage.collectAsState()

    var airplane by remember { mutableStateOf(false) }
    var mobileData by remember { mutableStateOf(true) }
    var bluetooth by remember { mutableStateOf(false) }
    var location by remember { mutableStateOf(true) }
    var dnd by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(160f) }
    var volume by remember { mutableFloatStateOf(viewModel.getMediaVolumeRatio()) }

    Row(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        // SOL MENU
        MicaSurface(
            modifier = Modifier.width(220.dp).fillMaxHeight(),
            shape = RoundedCornerShape(0.dp),
            tint = colors.surfaceAlt,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                item {
                    Text(
                        "Ayarlar",
                        style = Win11Theme.typography.title,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    )
                }
                items(SettingsCategory.entries) { cat ->
                    val active = cat == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (active) colors.hoverBg else Color.Transparent)
                            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {
                                viewModel.selectCategory(cat)
                            }
                            .padding(vertical = 9.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (active) colors.accent else Color.Transparent)
                        )
                        Spacer(Modifier.width(10.dp))
                        Icon(categoryIcon(cat), contentDescription = null, tint = if (active) colors.accent else colors.textSecondary)
                        Spacer(Modifier.width(10.dp))
                        Text(cat.title, style = Win11Theme.typography.bodyStrong, color = colors.textPrimary, maxLines = 1)
                    }
                }
            }
        }

        // SAG ICERIK PANELI
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(selected.title, style = Win11Theme.typography.display, color = colors.textPrimary)
                Win11Badge(
                    text = if (isRooted) "Root modu aktif" else "Root modu pasif",
                    color = if (isRooted) colors.success else colors.danger,
                )
            }

            snackbar?.let { msg ->
                Win11SettingCard(
                    title = msg,
                    trailing = { Win11Button("Kapat", onClick = viewModel::dismissMessage) },
                )
            }

            when (selected) {
                SettingsCategory.SYSTEM -> {
                    RootStatusCard(info = rootInfo, onRequestRoot = viewModel::requestRoot)
                    val storage = viewModel.storageSummary
                    Win11SettingCard(
                        title = "Pil ve Depolama",
                        subtitle = "Pil: %${viewModel.batteryPercent}  •  Depolama: ${"%.1f".format(storage.usedGb)} / ${"%.1f".format(storage.totalGb)} GB",
                    )
                    Win11SettingCard(
                        title = "Ekran Parlakligi",
                        subtitle = "Seviye: ${brightness.toInt()} / 255",
                        trailing = {
                            Slider(
                                value = brightness,
                                onValueChange = {
                                    brightness = it
                                    viewModel.setBrightness(it.toInt())
                                },
                                valueRange = 0f..255f,
                                modifier = Modifier.width(160.dp),
                                colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent),
                            )
                        },
                    )
                    Win11SettingCard(
                        title = "Medya Sesi",
                        subtitle = "%${(volume * 100).toInt()}",
                        trailing = {
                            Slider(
                                value = volume,
                                onValueChange = {
                                    volume = it
                                    viewModel.setMediaVolumeRatio(it)
                                },
                                modifier = Modifier.width(160.dp),
                                colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent),
                            )
                        },
                    )
                    Win11SettingCard(
                        title = "Rahatsiz Etme (DND)",
                        subtitle = "Bildirim seslerini kapat",
                        icon = Icons.Rounded.DoNotDisturb,
                        enabled = isRooted,
                        trailing = {
                            Win11Toggle(checked = dnd, enabled = isRooted, onCheckedChange = { dnd = it; viewModel.toggleDnd(it) })
                        },
                    )
                }

                SettingsCategory.NETWORK -> {
                    Win11SettingCard(
                        title = "Ucak Modu",
                        subtitle = "Tum kablosuz baglantilari kapat (Root)",
                        icon = Icons.Rounded.Flight,
                        enabled = isRooted,
                        trailing = {
                            Win11Toggle(checked = airplane, enabled = isRooted, onCheckedChange = { airplane = it; viewModel.toggleAirplaneMode(it) })
                        },
                    )
                    Win11SettingCard(
                        title = "Mobil Veri",
                        subtitle = "svc data enable/disable",
                        icon = Icons.Rounded.SignalCellularAlt,
                        enabled = isRooted,
                        trailing = {
                            Win11Toggle(checked = mobileData, enabled = isRooted, onCheckedChange = { mobileData = it; viewModel.toggleMobileData(it) })
                        },
                    )
                    WifiSettingsScreen()
                    HotspotSettingsScreen()
                }

                SettingsCategory.BLUETOOTH -> {
                    Win11SettingCard(
                        title = "Bluetooth",
                        subtitle = "cmd bluetooth_manager enable/disable",
                        icon = Icons.Rounded.Bluetooth,
                        enabled = isRooted,
                        trailing = {
                            Win11Toggle(checked = bluetooth, enabled = isRooted, onCheckedChange = { bluetooth = it; viewModel.toggleBluetooth(it) })
                        },
                    )
                }

                SettingsCategory.PERSONALIZATION -> {
                    Win11SettingCard(
                        title = "Karanlik Tema",
                        subtitle = "Windows 11 Dark / Light Mica paleti",
                        icon = Icons.Rounded.DarkMode,
                        trailing = { Win11Toggle(checked = darkTheme, onCheckedChange = viewModel::toggleDarkTheme) },
                    )
                    Win11SettingCard(
                        title = "Dinamik Vurgu Rengi",
                        subtitle = "Sistem renk paleti ile eslestir",
                        icon = Icons.Rounded.ColorLens,
                        trailing = { Win11Toggle(checked = dynamicColor, onCheckedChange = viewModel::toggleDynamicColor) },
                    )
                    Win11SettingCard(
                        title = "Animasyon Olcegi (0.5x)",
                        subtitle = "Daha hizli gecisler icin Root ile ayarla",
                        enabled = isRooted,
                        trailing = { Win11Button("0.5x Uygula", enabled = isRooted, onClick = { viewModel.setAnimationScale(0.5f) }) },
                    )
                }

                SettingsCategory.PRIVACY -> {
                    Win11SettingCard(
                        title = "Konum (GPS)",
                        subtitle = "settings put secure location_mode",
                        icon = Icons.Rounded.LocationOn,
                        enabled = isRooted,
                        trailing = {
                            Win11Toggle(checked = location, enabled = isRooted, onCheckedChange = { location = it; viewModel.toggleLocation(it) })
                        },
                    )
                    Win11SettingCard(
                        title = "Root Test Laboratuvari",
                        subtitle = "Debug modunda tum root komutlarini dogrula",
                        trailing = { Win11Button("Ac", onClick = onOpenRootTest) },
                    )
                    AuditLogScreen(logs = auditLogs, onClear = viewModel::clearAuditLogs)
                }

                else -> {
                    Win11SettingCard(
                        title = selected.title,
                        subtitle = "Bu bolum Windroid sistem kabugu tarafindan yerel olarak yonetilir.",
                    )
                }
            }
        }
    }
}

private fun categoryIcon(cat: SettingsCategory): ImageVector = when (cat) {
    SettingsCategory.SYSTEM -> Icons.Rounded.Computer
    SettingsCategory.BLUETOOTH -> Icons.Rounded.Bluetooth
    SettingsCategory.NETWORK -> Icons.Rounded.Wifi
    SettingsCategory.PERSONALIZATION -> Icons.Rounded.ColorLens
    SettingsCategory.APPS -> Icons.Rounded.Apps
    SettingsCategory.ACCOUNTS -> Icons.Rounded.Person
    SettingsCategory.TIME_LANGUAGE -> Icons.Rounded.Language
    SettingsCategory.GAMING -> Icons.Rounded.SportsEsports
    SettingsCategory.ACCESSIBILITY -> Icons.Rounded.Accessibility
    SettingsCategory.PRIVACY -> Icons.Rounded.Security
    SettingsCategory.UPDATE -> Icons.Rounded.SystemUpdate
}
