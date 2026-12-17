package com.windroid.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.windroid.core.data.db.AuditLogEntity
import com.windroid.core.ui.components.Win11Badge
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SettingCard
import com.windroid.core.ui.theme.Win11Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AuditLogScreen(
    logs: List<AuditLogEntity>,
    onClear: () -> Unit,
) {
    val colors = Win11Theme.colors
    val formatter = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault())

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Root Gecmisi (Audit Log)", style = Win11Theme.typography.subtitle, color = colors.textPrimary)
            Win11Button(text = "Temizle", onClick = onClear)
        }
        if (logs.isEmpty()) {
            Text("Henuz kaydedilmis root komutu yok.", style = Win11Theme.typography.body, color = colors.textSecondary)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(logs, key = { it.id }) { log ->
                    Win11SettingCard(
                        title = log.command,
                        subtitle = "${formatter.format(Date(log.timestamp))} • Kod: ${log.exitCode}",
                        trailing = {
                            Win11Badge(
                                text = if (log.success) "OK" else "ERR",
                                color = if (log.success) colors.success else colors.danger,
                            )
                        },
                    )
                }
            }
        }
    }
}
