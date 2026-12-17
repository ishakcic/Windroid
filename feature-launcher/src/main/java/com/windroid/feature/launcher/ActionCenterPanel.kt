package com.windroid.feature.launcher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DoNotDisturb
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.windroid.core.ui.components.MicaSurface
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SettingCard
import com.windroid.core.ui.theme.FLUENT_DURATION_MS
import com.windroid.core.ui.theme.FluentEasing
import com.windroid.core.ui.theme.Win11Dimens
import com.windroid.core.ui.theme.Win11Theme

/** Sagdan acilan 380dp Mica Action Center + 2x4 Hizli Ayarlar */
@Composable
fun ActionCenterPanel(
    visible: Boolean,
    state: LauncherUiState,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleHotspot: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleLocation: () -> Unit,
    onToggleBatterySaver: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onClearNotifications: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = Win11Theme.colors
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(FLUENT_DURATION_MS)) + slideInHorizontally(tween(FLUENT_DURATION_MS, easing = FluentEasing)) { it },
        exit = fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onDismiss() },
            contentAlignment = Alignment.BottomEnd,
        ) {
            MicaSurface(
                modifier = Modifier
                    .padding(end = 8.dp, bottom = Win11Dimens.TaskbarHeight + 8.dp, top = 8.dp)
                    .width(Win11Dimens.ActionCenterWidth)
                    .fillMaxHeight()
                    .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {},
                shape = RoundedCornerShape(Win11Dimens.WindowRadius),
                shadowElevation = 18.dp,
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Hizli Ayarlar", style = Win11Theme.typography.subtitle, color = colors.textPrimary)

                    // 2x4 Hizli ayar grid
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickTile("Wi-Fi", Icons.Rounded.Wifi, state.wifiOn, onToggleWifi, Modifier.weight(1f))
                        QuickTile("Bluetooth", Icons.Rounded.Bluetooth, state.bluetoothOn, onToggleBluetooth, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickTile("Ucak", Icons.Rounded.Flight, state.airplaneOn, onToggleAirplane, Modifier.weight(1f))
                        QuickTile("Hotspot", Icons.Rounded.WifiTethering, state.hotspotOn, onToggleHotspot, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickTile("DND", Icons.Rounded.DoNotDisturb, state.dndOn, onToggleDnd, Modifier.weight(1f))
                        QuickTile("Konum", Icons.Rounded.LocationOn, state.locationOn, onToggleLocation, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickTile("Pil Tas.", Icons.Rounded.BatterySaver, state.batterySaverOn, onToggleBatterySaver, Modifier.weight(1f))
                        Spacer(Modifier.weight(1f))
                    }

                    Text("Parlaklik: ${state.brightness.toInt()}/255", style = Win11Theme.typography.caption, color = colors.textSecondary)
                    Slider(
                        value = state.brightness,
                        onValueChange = onBrightnessChange,
                        valueRange = 0f..255f,
                        colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent),
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Bildirimler", style = Win11Theme.typography.subtitle, color = colors.textPrimary)
                        Win11Button("Tumunu temizle", onClick = onClearNotifications)
                    }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (state.notifications.isEmpty()) {
                            item {
                                Text("Yeni bildirim yok.", style = Win11Theme.typography.body, color = colors.textSecondary)
                            }
                        } else {
                            items(state.notifications, key = { it.key }) { n ->
                                Win11SettingCard(title = n.title, subtitle = n.text)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Win11Theme.colors
    Column(
        modifier = modifier
            .height(62.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) colors.accent else colors.cardBg)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = if (active) colors.onAccent else colors.textPrimary)
        Spacer(Modifier.height(4.dp))
        Text(label, style = Win11Theme.typography.caption, color = if (active) colors.onAccent else colors.textPrimary)
    }
}
