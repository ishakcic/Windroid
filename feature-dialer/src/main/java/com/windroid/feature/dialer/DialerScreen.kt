package com.windroid.feature.dialer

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SettingCard
import com.windroid.core.ui.theme.Win11Theme

@Composable
fun DialerScreen(
    viewModel: DialerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val colors = Win11Theme.colors

    if (state.activeCallNumber != null) {
        InCallScreen(number = state.activeCallNumber!!, onHangUp = viewModel::endInCallUi)
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(14.dp)) {
            when (state.tab) {
                DialerTab.KEYPAD -> {
                    val t9Matches = state.contacts.filter { viewModel.repo.matchesT9(it, state.numberInput) }.take(2)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        t9Matches.forEach { match ->
                            Text("${match.name} • ${match.phone}", style = Win11Theme.typography.caption, color = colors.accent, modifier = Modifier.clickable { viewModel.call(match.phone) })
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            state.numberInput.ifBlank { "Numara girin" },
                            style = Win11Theme.typography.display,
                            color = if (state.numberInput.isBlank()) colors.textSecondary else colors.textPrimary,
                        )
                        Spacer(Modifier.height(16.dp))
                        val keys = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("*", "0", "#"))
                        keys.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 5.dp)) {
                                row.forEach { digit ->
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(colors.cardBg)
                                            .clickable { viewModel.appendDigit(digit) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(digit, style = Win11Theme.typography.title, color = colors.textPrimary)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Win11Button("Sil", icon = Icons.Rounded.Backspace, onClick = viewModel::backspace)
                            Win11Button("Ara", primary = true, icon = Icons.Rounded.Call, onClick = { viewModel.call(state.numberInput) })
                        }
                    }
                }

                DialerTab.RECENTS -> LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.callLogs) { log ->
                        Win11SettingCard(
                            title = log.name ?: log.number,
                            subtitle = log.number,
                            onClick = { viewModel.call(log.number) },
                            trailing = { Icon(Icons.Rounded.Call, null, tint = colors.accent) },
                        )
                    }
                }

                DialerTab.CONTACTS -> LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.contacts, key = { it.id + it.phone }) { c ->
                        Win11SettingCard(
                            title = c.name,
                            subtitle = c.phone,
                            onClick = { viewModel.call(c.phone) },
                            trailing = { Icon(Icons.Rounded.Call, null, tint = colors.accent) },
                        )
                    }
                }

                DialerTab.FAVORITES -> LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(favorites, key = { it.contactId }) { fav ->
                        Win11SettingCard(
                            title = fav.displayName,
                            subtitle = fav.phoneNumber,
                            onClick = { viewModel.call(fav.phoneNumber) },
                            trailing = { Icon(Icons.Rounded.Star, null, tint = colors.warning) },
                        )
                    }
                }
            }
        }

        // Alt navigasyon
        Row(
            modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            listOf(
                DialerTab.KEYPAD to Pair("Tus", Icons.Rounded.Dialpad),
                DialerTab.RECENTS to Pair("Gecmis", Icons.Rounded.History),
                DialerTab.CONTACTS to Pair("Kisiler", Icons.Rounded.Contacts),
                DialerTab.FAVORITES to Pair("Favoriler", Icons.Rounded.Star),
            ).forEach { (tab, pair) ->
                val active = state.tab == tab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { viewModel.selectTab(tab) }.padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Icon(pair.second, null, tint = if (active) colors.accent else colors.textSecondary)
                    Text(pair.first, style = Win11Theme.typography.micro, color = if (active) colors.accent else colors.textSecondary)
                }
            }
        }
    }
}

@Composable
fun InCallScreen(number: String, onHangUp: () -> Unit) {
    val colors = Win11Theme.colors
    Column(
        modifier = Modifier.fillMaxSize().background(colors.surface).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(Modifier.height(24.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Araniyor...", style = Win11Theme.typography.subtitle, color = colors.textSecondary)
            Spacer(Modifier.height(8.dp))
            Text(number, style = Win11Theme.typography.display, color = colors.textPrimary)
        }
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(colors.danger)
                .clickable(onClick = onHangUp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.CallEnd, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}
