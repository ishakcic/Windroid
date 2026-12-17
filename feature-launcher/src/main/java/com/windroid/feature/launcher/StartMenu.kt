package com.windroid.feature.launcher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.windroid.core.data.model.AppEntry
import com.windroid.core.data.model.PowerAction
import com.windroid.core.ui.components.MicaSurface
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SearchBox
import com.windroid.core.ui.theme.FLUENT_DURATION_MS
import com.windroid.core.ui.theme.FluentEasing
import com.windroid.core.ui.theme.Win11Dimens
import com.windroid.core.ui.theme.Win11Theme

/**
 * SOLA HIZALI Windows 11 Baslat Menusu:
 * - Ekranin SOL ALT kosesinden acilir (bottom-start)
 * - Genislik: 480dp (kucuk ekranlarda maxWidth'e uyarlanir), Yukseklik: 640dp
 * - Alt ve sol kenardan 8dp margin
 * - Mica arka plan, 8dp kose, 1dp border
 */
@Composable
fun StartMenuOverlay(
    visible: Boolean,
    searchQuery: String,
    pinnedApps: List<AppEntry>,
    recentApps: List<AppEntry>,
    onSearchChange: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenSystemWindow: (ActiveWindow) -> Unit,
    onPowerAction: (PowerAction, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = Win11Theme.colors
    var powerMenuOpen by remember { mutableStateOf(false) }
    var pendingPowerConfirm by remember { mutableStateOf<PowerAction?>(null) }

    val filtered = remember(pinnedApps, searchQuery) {
        if (searchQuery.isBlank()) pinnedApps.take(24)
        else pinnedApps.filter { it.label.contains(searchQuery, ignoreCase = true) }.take(24)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(FLUENT_DURATION_MS, easing = FluentEasing)) +
            slideInVertically(tween(FLUENT_DURATION_MS, easing = FluentEasing)) { it / 6 },
        exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 6 },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {
                    onDismiss()
                },
            contentAlignment = Alignment.BottomStart,
        ) {
            MicaSurface(
                modifier = Modifier
                    .padding(
                        start = Win11Dimens.StartMenuMargin,
                        bottom = Win11Dimens.TaskbarHeight + Win11Dimens.StartMenuMargin,
                        end = Win11Dimens.StartMenuMargin,
                    )
                    .width(Win11Dimens.StartMenuWidth)
                    .height(Win11Dimens.StartMenuHeight)
                    .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) {},
                shape = RoundedCornerShape(Win11Dimens.WindowRadius),
                shadowElevation = 18.dp,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 1) Ust Arama Kutusu
                    Box(modifier = Modifier.padding(18.dp)) {
                        Win11SearchBox(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = "Uygulama, ayar veya dosya ara",
                            leadingIcon = Icons.Rounded.Search,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    // 2) Sabitlenmis Grid (4 kolon, max 6 satir)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Sabitlenmis", style = Win11Theme.typography.subtitle, color = colors.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Win11Button("Ayarlar", icon = Icons.Rounded.Settings, onClick = { onOpenSystemWindow(ActiveWindow.SETTINGS) })
                            Win11Button("Dosyalar", icon = Icons.Rounded.Folder, onClick = { onOpenSystemWindow(ActiveWindow.FILES) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            listOf(
                                Triple("Telefon", Icons.Rounded.Phone, ActiveWindow.DIALER),
                                Triple("Mesajlar", Icons.Rounded.Message, ActiveWindow.MESSAGING),
                            )
                        ) { (label, icon, win) ->
                            Column(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onOpenSystemWindow(win) }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(label, style = Win11Theme.typography.caption, color = colors.textPrimary, maxLines = 2, textAlign = TextAlign.Center)
                            }
                        }

                        items(filtered, key = { it.packageName }) { app ->
                            Column(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onLaunchApp(app.packageName) }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(Icons.Rounded.Apps, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    app.label,
                                    style = Win11Theme.typography.caption,
                                    color = colors.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    // 3) Onerilen (son 6 kullanilan)
                    Text(
                        "Onerilen",
                        style = Win11Theme.typography.subtitle,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.height(104.dp).padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(recentApps.take(6), key = { "rec_" + it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { onLaunchApp(app.packageName) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Apps, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(app.label, style = Win11Theme.typography.caption, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    // 4) Alt bar: kullanici avatari (sol), guc butonu (sag)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceAlt)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(30.dp).clip(CircleShape).background(colors.accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Person, null, tint = colors.onAccent, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text("Windroid Kullanicisi", style = Win11Theme.typography.bodyStrong, color = colors.textPrimary)
                        }
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { powerMenuOpen = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Guc", tint = colors.textPrimary)
                            }
                            DropdownMenu(expanded = powerMenuOpen, onDismissRequest = { powerMenuOpen = false }) {
                                DropdownMenuItem(text = { Text("Kilitle") }, onClick = { powerMenuOpen = false; onPowerAction(PowerAction.LOCK, true) })
                                DropdownMenuItem(text = { Text("Uyku") }, onClick = { powerMenuOpen = false; onPowerAction(PowerAction.SLEEP, true) })
                                DropdownMenuItem(text = { Text("Yeniden Baslat") }, onClick = { powerMenuOpen = false; pendingPowerConfirm = PowerAction.RESTART })
                                DropdownMenuItem(text = { Text("Kapat") }, onClick = { powerMenuOpen = false; pendingPowerConfirm = PowerAction.SHUTDOWN })
                            }
                        }
                    }
                }
            }
        }
    }

    pendingPowerConfirm?.let { act ->
        AlertDialog(
            onDismissRequest = { pendingPowerConfirm = null },
            containerColor = colors.cardBg,
            title = { Text("Guc Islemi Onayi", color = colors.textPrimary) },
            text = { Text("${act.name} islemi gerceklestirilsin mi?", color = colors.textSecondary) },
            confirmButton = {
                Win11Button("Onayla", primary = true, onClick = {
                    onPowerAction(act, true)
                    pendingPowerConfirm = null
                })
            },
            dismissButton = { Win11Button("Iptal", onClick = { pendingPowerConfirm = null }) },
        )
    }
}
