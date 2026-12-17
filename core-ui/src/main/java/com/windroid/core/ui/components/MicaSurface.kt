package com.windroid.core.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.windroid.core.ui.theme.Win11Dimens
import com.windroid.core.ui.theme.Win11Theme

/**
 * Windows 11 Mica materyali:
 * API 31+ (Android 12+) uzerinde RenderEffect blur uygular;
 * API 26-30 uzerinde performansli yari saydam/solid fallback kullanir.
 * Elevation yerine 1dp border kullanir.
 */
@Composable
fun MicaSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(Win11Dimens.WindowRadius),
    tint: Color = Win11Theme.colors.micaTint,
    borderColor: Color = Win11Theme.colors.border,
    borderWidth: Dp = Win11Dimens.BorderWidth,
    shadowElevation: Dp = 0.dp,
    blurRadius: Float = 24f,
    content: @Composable BoxScope.() -> Unit,
) {
    val shadowMod = if (shadowElevation > 0.dp) {
        modifier.shadow(elevation = shadowElevation, shape = shape, clip = false)
    } else {
        modifier
    }

    Box(
        modifier = shadowMod
            .clip(shape)
            .border(width = borderWidth, color = borderColor, shape = shape),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0f) {
                        Modifier.graphicsLayer {
                            renderEffect = RenderEffect
                                .createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP)
                                .asComposeRenderEffect()
                        }
                    } else {
                        Modifier
                    }
                )
                .background(tint)
        )
        content()
    }
}
