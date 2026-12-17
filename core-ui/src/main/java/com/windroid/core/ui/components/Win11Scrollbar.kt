package com.windroid.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.windroid.core.ui.theme.Win11Theme

/** Otomatik gizlenen ince Windows 11 dikey kaydirma cubugu */
@Composable
fun Modifier.win11VerticalScrollbar(
    state: LazyListState,
    width: Dp = 3.dp,
    color: Color = Win11Theme.colors.textSecondary,
): Modifier {
    val alpha by animateFloatAsState(
        targetValue = if (state.isScrollInProgress) 0.65f else 0.0f,
        animationSpec = tween(durationMillis = if (state.isScrollInProgress) 120 else 500),
        label = "scrollbarAlpha",
    )

    return this.drawWithContent {
        drawContent()
        val info = state.layoutInfo
        val totalItems = info.totalItemsCount
        val visibleItems = info.visibleItemsInfo.size
        if (totalItems > 0 && visibleItems < totalItems && alpha > 0f) {
            val proportion = visibleItems.toFloat() / totalItems.toFloat()
            val barHeight = (size.height * proportion).coerceAtLeast(24.dp.toPx())
            val scrollProgress = state.firstVisibleItemIndex.toFloat() / (totalItems - visibleItems).coerceAtLeast(1)
            val barTop = (size.height - barHeight) * scrollProgress.coerceIn(0f, 1f)
            val barWidth = width.toPx()

            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(x = size.width - barWidth - 2.dp.toPx(), y = barTop),
                size = Size(width = barWidth, height = barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}
