package com.windroid.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.windroid.core.ui.theme.Win11Theme

/** Windows 11 logosu — 4 kare, varsayilan 20x20dp */
@Composable
fun Win11Logo(
    size: Dp = 20.dp,
    color: Color = Win11Theme.colors.accent,
    modifier: Modifier = Modifier,
) {
    val gap = (size * 0.08f)
    val tileSize = (size - gap) / 2f
    Column(
        modifier = modifier.size(size),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Box(Modifier.size(tileSize).clip(RoundedCornerShape(1.5.dp)).background(color))
            Box(Modifier.size(tileSize).clip(RoundedCornerShape(1.5.dp)).background(color))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Box(Modifier.size(tileSize).clip(RoundedCornerShape(1.5.dp)).background(color))
            Box(Modifier.size(tileSize).clip(RoundedCornerShape(1.5.dp)).background(color))
        }
    }
}
