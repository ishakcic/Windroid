package com.windroid.feature.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.windroid.core.root.debug.RootTestScreen
import com.windroid.core.ui.components.MicaSurface
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.theme.Win11Dimens
import com.windroid.core.ui.theme.Win11Theme
import com.windroid.feature.dialer.DialerScreen
import com.windroid.feature.files.FileExplorerScreen
import com.windroid.feature.messaging.MessagingScreen
import com.windroid.feature.settings.SettingsScreen

@Composable
fun HomeScreen(
    viewModel: LauncherViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val isRooted by viewModel.isRooted.collectAsState()
    val darkTheme by viewModel.darkTheme.collectAsState()

    Win11Theme(darkTheme = darkTheme) {
        val colors = Win11Theme.colors
        val wallpaperBrush = if (darkTheme) {
            Brush.linearGradient(listOf(Color(0xFF0A192F), Color(0xFF102A43), Color(0xFF0B3B59)))
        } else {
            Brush.linearGradient(listOf(Color(0xFFB3E5FC), Color(0xFFE1F5FE), Color(0xFFC5CAE9)))
        }

        Box(modifier = Modifier.fillMaxSize().background(wallpaperBrush)) {
            // Acik sistem penceresi (Win11 Window Frame)
            if (state.activeWindow != ActiveWindow.NONE) {
                MicaSurface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = Win11Dimens.TaskbarHeight + 10.dp),
                    shape = RoundedCornerShape(Win11Dimens.WindowRadius),
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceAlt)
                                .border(1.dp, colors.border)
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = when (state.activeWindow) {
                                    ActiveWindow.SETTINGS -> "Ayarlar"
                                    ActiveWindow.FILES -> "Dosya Gezgini"
                                    ActiveWindow.DIALER -> "Telefon"
                                    ActiveWindow.MESSAGING -> "Mesajlar"
                                    ActiveWindow.ROOT_TEST -> "Root Test"
                                    ActiveWindow.NONE -> ""
                                },
                                style = Win11Theme.typography.bodyStrong,
                                color = colors.textPrimary,
                            )
                            Win11Button("Kapat", icon = Icons.Rounded.Close, onClick = viewModel::closeWindow)
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (state.activeWindow) {
                                ActiveWindow.SETTINGS -> SettingsScreen(onOpenRootTest = { viewModel.openWindow(ActiveWindow.ROOT_TEST) })
                                ActiveWindow.FILES -> FileExplorerScreen()
                                ActiveWindow.DIALER -> DialerScreen()
                                ActiveWindow.MESSAGING -> MessagingScreen()
                                ActiveWindow.ROOT_TEST -> RootTestScreen()
                                ActiveWindow.NONE -> Unit
                            }
                        }
                    }
                }
            }

            // Baslat Menusu (SOLA HIZALI)
            StartMenuOverlay(
                visible = state.startMenuOpen,
                searchQuery = state.startSearch,
                pinnedApps = state.apps,
                recentApps = state.recentApps,
                onSearchChange = viewModel::updateStartSearch,
                onLaunchApp = viewModel::launchApp,
                onOpenSystemWindow = viewModel::openWindow,
                onPowerAction = viewModel::executePower,
                onDismiss = viewModel::closeStartMenu,
            )

            // Sagdan acilan Bildirim & Hizli Ayar Paneli
            ActionCenterPanel(
                visible = state.actionCenterOpen,
                state = state,
                onToggleWifi = viewModel::toggleQuickWifi,
                onToggleBluetooth = viewModel::toggleQuickBluetooth,
                onToggleAirplane = viewModel::toggleQuickAirplane,
                onToggleHotspot = viewModel::toggleQuickHotspot,
                onToggleDnd = viewModel::toggleQuickDnd,
                onToggleLocation = viewModel::toggleQuickLocation,
                onToggleBatterySaver = viewModel::toggleQuickBatterySaver,
                onBrightnessChange = viewModel::setQuickBrightness,
                onClearNotifications = viewModel::clearNotifications,
                onDismiss = viewModel::closeActionCenter,
            )

            // Alt+Tab Recents Overlay
            if (state.altTabOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.overlayScrim)
                        .clickable { viewModel.toggleAltTab() },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.cardBg)
                            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Win11Button("Ayarlar", onClick = { viewModel.openWindow(ActiveWindow.SETTINGS) })
                        Win11Button("Dosyalar", onClick = { viewModel.openWindow(ActiveWindow.FILES) })
                        Win11Button("Telefon", onClick = { viewModel.openWindow(ActiveWindow.DIALER) })
                        Win11Button("Mesajlar", onClick = { viewModel.openWindow(ActiveWindow.MESSAGING) })
                    }
                }
            }

            // Toast / Fallback mesaji
            state.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.cardBg)
                        .border(1.dp, colors.border, RoundedCornerShape(6.dp))
                        .clickable(onClick = viewModel::dismissToast)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text(msg, style = Win11Theme.typography.body, color = colors.textPrimary)
                }
            }

            // Alt Gorev Cubugu (Taskbar)
            Taskbar(
                activeWindow = state.activeWindow,
                isRooted = isRooted,
                onStartClick = viewModel::toggleStartMenu,
                onOpenWindow = viewModel::openWindow,
                onActionCenterClick = viewModel::toggleActionCenter,
                onAltTabClick = viewModel::toggleAltTab,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
