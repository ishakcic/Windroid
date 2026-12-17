package com.windroid.feature.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.windroid.core.ui.components.MicaSurface
import com.windroid.core.ui.components.Win11Badge
import com.windroid.core.ui.components.Win11Logo
import com.windroid.core.ui.theme.Win11Dimens
import com.windroid.core.ui.theme.Win11Theme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Taskbar(
    activeWindow: ActiveWindow,
    isRooted: Boolean,
    onStartClick: () -> Unit,
    onOpenWindow: (ActiveWindow) -> Unit,
    onActionCenterClick: () -> Unit,
    onAltTabClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Win11Theme.colors
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFmt = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }

    MicaSurface(
        modifier = modifier.fillMaxWidth().height(Win11Dimens.TaskbarHeight),
        shape = RoundedCornerShape(0.dp),
        tint = colors.taskbarBg,
        borderWidth = 1.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Sol widget / Task View
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onAltTabClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Text("22°C", style = Win11Theme.typography.caption, color = colors.textPrimary)
            }

            // Orta: Baslat + Sabitlenmis 4 sistem uygulamasi
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TaskbarIconButton(active = false, onClick = onStartClick) {
                    Win11Logo(size = 20.dp, color = colors.accent)
                }
                TaskbarIconButton(active = activeWindow == ActiveWindow.FILES, onClick = { onOpenWindow(ActiveWindow.FILES) }) {
                    Icon(Icons.Rounded.Folder, contentDescription = "Dosyalar", tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                }
                TaskbarIconButton(active = activeWindow == ActiveWindow.SETTINGS, onClick = { onOpenWindow(ActiveWindow.SETTINGS) }) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Ayarlar", tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                }
                TaskbarIconButton(active = activeWindow == ActiveWindow.DIALER, onClick = { onOpenWindow(ActiveWindow.DIALER) }) {
                    Icon(Icons.Rounded.Phone, contentDescription = "Telefon", tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                }
                TaskbarIconButton(active = activeWindow == ActiveWindow.MESSAGING, onClick = { onOpenWindow(ActiveWindow.MESSAGING) }) {
                    Icon(Icons.Rounded.Message, contentDescription = "Mesajlar", tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                }
            }

            // Sag Sistem Tepsisi (System Tray) + Root Badge (R)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onActionCenterClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Win11Badge(
                    text = "R",
                    color = if (isRooted) colors.success else colors.border,
                    textColor = if (isRooted) Color.White else colors.textSecondary,
                )
                Icon(Icons.Rounded.Wifi, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.VolumeUp, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.BatteryChargingFull, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.Notifications, null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(timeFmt.format(now), style = Win11Theme.typography.micro, color = colors.textPrimary)
                    Text(dateFmt.format(now), style = Win11Theme.typography.micro, color = colors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun TaskbarIconButton(
    active: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = Win11Theme.colors
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) colors.hoverBg else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
        if (active) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .width(16.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.accent)
            )
        }
    }
}
