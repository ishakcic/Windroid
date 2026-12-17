package com.windroid.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.windroid.core.root.RootDeviceInfo
import com.windroid.core.ui.components.MicaSurface
import com.windroid.core.ui.components.Win11Badge
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.theme.Win11Dimens
import com.windroid.core.ui.theme.Win11Theme

@Composable
fun RootStatusCard(
    info: RootDeviceInfo,
    onRequestRoot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Win11Theme.colors
    MicaSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Win11Dimens.CardRadius),
        tint = colors.cardBg,
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Root Durumu (${info.managerName})", style = Win11Theme.typography.subtitle, color = colors.textPrimary)
                Win11Badge(
                    text = if (info.isRooted) "AKTIF" else "PASIF",
                    color = if (info.isRooted) colors.success else colors.danger,
                )
            }
            Text("Surum: ${info.version}  •  SELinux: ${info.selinux}  •  Kernel: ${info.kernel}", style = Win11Theme.typography.caption, color = colors.textSecondary)
            if (!info.isRooted) {
                Win11Button(text = "Root izni ver", primary = true, onClick = onRequestRoot)
            }
        }
    }
}
