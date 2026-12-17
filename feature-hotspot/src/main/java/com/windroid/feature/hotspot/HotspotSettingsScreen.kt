package com.windroid.feature.hotspot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SearchBox
import com.windroid.core.ui.components.Win11SettingCard
import com.windroid.core.ui.components.Win11Toggle
import com.windroid.core.ui.theme.Win11Theme

@Composable
fun HotspotSettingsScreen(
    viewModel: HotspotViewModel = hiltViewModel(),
) {
    val config by viewModel.config.collectAsState()
    val message by viewModel.message.collectAsState()
    val colors = Win11Theme.colors
    var ssid by remember(config.ssid) { mutableStateOf(config.ssid) }
    var password by remember(config.password) { mutableStateOf(config.password) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Win11SettingCard(
            title = "Mobil Etkin Nokta (Hotspot)",
            subtitle = if (config.isEnabled) "Yayin aktif: ${config.ssid}" else "Kapali (Root ile yonetilir)",
            icon = Icons.Rounded.WifiTethering,
            trailing = {
                Win11Toggle(checked = config.isEnabled, onCheckedChange = viewModel::setEnabled)
            },
        )
        Text("Ag Adi (SSID)", style = Win11Theme.typography.caption, color = colors.textSecondary)
        Win11SearchBox(value = ssid, onValueChange = { ssid = it }, placeholder = "Hotspot SSID", modifier = Modifier.fillMaxWidth())
        Text("Sifre (en az 8 karakter)", style = Win11Theme.typography.caption, color = colors.textSecondary)
        Win11SearchBox(value = password, onValueChange = { password = it }, placeholder = "Hotspot sifresi", modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(4.dp))
        Win11Button(text = "Kaydet", primary = true, onClick = { viewModel.saveConfig(ssid, password) })
        message?.let { Text(it, style = Win11Theme.typography.caption, color = colors.accent) }
    }
}
