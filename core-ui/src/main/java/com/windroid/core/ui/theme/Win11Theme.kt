package com.windroid.core.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationInstance
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.unit.dp

/** Fluent Design easing: 250ms cubic-bezier(0.1, 0.9, 0.2, 1) */
val FluentEasing = CubicBezierEasing(0.1f, 0.9f, 0.2f, 1.0f)
const val FLUENT_DURATION_MS = 250
const val FLUENT_HOVER_MS = 150

/** Windows 11 kose yaricaplari ve sabit olculer */
object Win11Dimens {
    val WindowRadius = 8.dp
    val CardRadius = 8.dp
    val DialogRadius = 8.dp
    val ButtonRadius = 4.dp
    val InputRadius = 4.dp
    val BorderWidth = 1.dp
    val TaskbarHeight = 48.dp
    val StartMenuWidth = 480.dp
    val StartMenuHeight = 640.dp
    val StartMenuMargin = 8.dp
    val ActionCenterWidth = 380.dp
}

/** Ripple efektini tamamen devre disi birakan bos Indication (Fluent standardi) */
private object NoRippleIndication : Indication {
    private object NoIndicationInstance : IndicationInstance {
        override fun ContentDrawScope.drawIndication() {
            drawContent()
        }
    }

    @Composable
    override fun rememberUpdatedInstance(interactionSource: InteractionSource): IndicationInstance {
        return NoIndicationInstance
    }
}

val LocalWin11Typography = staticCompositionLocalOf { Win11Typography() }

object Win11Theme {
    val colors: Win11ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalWin11Colors.current

    val typography: Win11Typography
        @Composable
        @ReadOnlyComposable
        get() = LocalWin11Typography.current
}

/**
 * Material3 altyapisi uzerinde Material gorunumu ve ripple tamamen KAPALI
 * ozel Windows 11 temasi.
 */
@Composable
fun Win11Theme(
    darkTheme: Boolean = true,
    dynamicAccent: Color? = null,
    content: @Composable () -> Unit,
) {
    val baseColors = if (darkTheme) Win11DarkColors else Win11LightColors
    val winColors = if (dynamicAccent != null) {
        baseColors.copy(
            accent = dynamicAccent,
            accentHover = dynamicAccent.copy(alpha = 0.88f),
            accentPressed = dynamicAccent.copy(alpha = 0.76f),
        )
    } else {
        baseColors
    }

    val m3Fallback = if (darkTheme) {
        darkColorScheme(
            primary = winColors.accent,
            onPrimary = winColors.onAccent,
            background = winColors.surface,
            surface = winColors.surface,
            surfaceVariant = winColors.cardBg,
            onBackground = winColors.textPrimary,
            onSurface = winColors.textPrimary,
            outline = winColors.border,
            error = winColors.danger,
        )
    } else {
        lightColorScheme(
            primary = winColors.accent,
            onPrimary = winColors.onAccent,
            background = winColors.surface,
            surface = winColors.surface,
            surfaceVariant = winColors.cardBg,
            onBackground = winColors.textPrimary,
            onSurface = winColors.textPrimary,
            outline = winColors.border,
            error = winColors.danger,
        )
    }

    CompositionLocalProvider(
        LocalWin11Colors provides winColors,
        LocalWin11Typography provides Win11Typography(),
        LocalIndication provides NoRippleIndication,
    ) {
        MaterialTheme(
            colorScheme = m3Fallback,
            content = content,
        )
    }
}
