package com.windroid.feature.messaging

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.windroid.core.ui.components.MicaSurface
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SearchBox
import com.windroid.core.ui.theme.Win11Theme

@Composable
fun MessagingScreen(
    viewModel: MessagingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val colors = Win11Theme.colors
    val thread = state.allMessages.filter { it.address == state.selectedAddress }.sortedBy { it.timestamp }

    Row(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        // Sol sohbet listesi
        MicaSurface(
            modifier = Modifier.width(220.dp).fillMaxHeight(),
            shape = RoundedCornerShape(0.dp),
            tint = colors.surfaceAlt,
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                item { Text("Mesajlar", style = Win11Theme.typography.title, color = colors.textPrimary, modifier = Modifier.padding(8.dp)) }
                items(state.conversations, key = { it.address }) { conv ->
                    val active = conv.address == state.selectedAddress
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) colors.hoverBg else Color.Transparent)
                            .clickable { viewModel.selectConversation(conv.address) }
                            .padding(10.dp),
                    ) {
                        Text(conv.address, style = Win11Theme.typography.bodyStrong, color = colors.textPrimary, maxLines = 1)
                        Text(conv.lastBody, style = Win11Theme.typography.caption, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Sag sohbet detayi
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Box(modifier = Modifier.fillMaxWidth().background(colors.surfaceAlt).border(1.dp, colors.border).padding(12.dp)) {
                Text(state.selectedAddress ?: "Sohbet secin", style = Win11Theme.typography.subtitle, color = colors.textPrimary)
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(thread, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (msg.isOutgoing) colors.accent else colors.cardBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                msg.body,
                                style = Win11Theme.typography.body,
                                color = if (msg.isOutgoing) colors.onAccent else colors.textPrimary,
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Win11SearchBox(
                    value = state.draft,
                    onValueChange = viewModel::updateDraft,
                    placeholder = "Mesaj yazin...",
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Win11Button("Gonder", primary = true, icon = Icons.Rounded.Send, onClick = viewModel::sendCurrentDraft)
            }
        }
    }
}
