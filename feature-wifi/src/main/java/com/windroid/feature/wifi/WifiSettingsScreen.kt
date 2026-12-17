package com.windroid.feature.wifi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.windroid.core.ui.components.Win11Badge
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SearchBox
import com.windroid.core.ui.components.Win11SettingCard
import com.windroid.core.ui.components.Win11Toggle
import com.windroid.core.ui.theme.Win11Theme

@Composable
fun WifiSettingsScreen(
    viewModel: WifiViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val colors = Win11Theme.colors
    var selectedSsid by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Win11SettingCard(
            title = "Wi-Fi",
            subtitle = if (state.isEnabled) "Acik — aglar listeleniyor" else "Kapali",
            icon = Icons.Rounded.Wifi,
            trailing = {
                Win11Toggle(
                    checked = state.isEnabled,
                    onCheckedChange = viewModel::toggleWifi,
                )
            },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Kullanilabilir aglar", style = Win11Theme.typography.subtitle, color = colors.textPrimary)
            Win11Button(
                text = if (state.isScanning) "Taraniyor..." else "Yenile",
                icon = Icons.Rounded.Refresh,
                onClick = viewModel::refresh,
                enabled = !state.isScanning,
            )
        }

        state.statusMessage?.let { msg ->
            Text(msg, style = Win11Theme.typography.caption, color = colors.warning)
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
        ) {
            items(state.networks, key = { it.bssid.ifBlank { it.ssid } }) { net ->
                Column {
                    Win11SettingCard(
                        title = net.ssid,
                        subtitle = if (net.isConnected) "Bagli" else "Sinyal: ${net.signalLevel + 1}/4",
                        icon = if (net.isSecured) Icons.Rounded.Lock else Icons.Rounded.Wifi,
                        onClick = { selectedSsid = if (selectedSsid == net.ssid) null else net.ssid },
                        trailing = {
                            if (net.isConnected) {
                                Win11Badge("Bagli", color = colors.success)
                            }
                        },
                    )
                    if (selectedSsid == net.ssid && !net.isConnected) {
                        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp)) {
                            if (net.isSecured) {
                                Win11SearchBox(
                                    value = password,
                                    onValueChange = { password = it },
                                    placeholder = "Wi-Fi sifresi",
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Win11Button(
                                    text = "Baglan",
                                    primary = true,
                                    onClick = {
                                        selectedSsid = null
                                        password = ""
                                    },
                                )
                                Win11Button(
                                    text = "Iptal",
                                    onClick = { selectedSsid = null },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
