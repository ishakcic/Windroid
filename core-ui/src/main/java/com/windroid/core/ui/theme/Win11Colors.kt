package com.windroid.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Windows 11 Fluent Design System renk paleti.
 * Light ve Dark temalarin tum renk kodlari tasarim sartnamesine birebir uygundur.
 */
@Immutable
data class Win11ColorScheme(
    val isDark: Boolean,
    val surface: Color,
    val surfaceAlt: Color,
    val cardBg: Color,
    val hoverBg: Color,
    val pressedBg: Color,
    val accent: Color,
    val accentHover: Color,
    val accentPressed: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val divider: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
    val micaTint: Color,
    val taskbarBg: Color,
    val overlayScrim: Color,
)

val Win11LightColors = Win11ColorScheme(
    isDark = false,
    surface = Color(0xFFF3F3F3),
    surfaceAlt = Color(0xFFFAFAFA),
    cardBg = Color(0xFFFFFFFF),
    hoverBg = Color(0xFFF0F0F0),
    pressedBg = Color(0xFFE5E5E5),
    accent = Color(0xFF0067C0),
    accentHover = Color(0xFF1975C5),
    accentPressed = Color(0xFF005A9E),
    onAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1A1A1A),
    textSecondary = Color(0xFF5C5C5C),
    border = Color(0xFFE5E5E5),
    divider = Color(0xFFDADADA),
    danger = Color(0xFFC42B1C),
    success = Color(0xFF0F7B0F),
    warning = Color(0xFF9D5D00),
    micaTint = Color(0xD9F3F3F3),
    taskbarBg = Color(0xCCF3F3F3),
    overlayScrim = Color(0x33000000),
)

val Win11DarkColors = Win11ColorScheme(
    isDark = true,
    surface = Color(0xFF202020),
    surfaceAlt = Color(0xFF1C1C1C),
    cardBg = Color(0xFF2B2B2B),
    hoverBg = Color(0xFF333333),
    pressedBg = Color(0xFF3D3D3D),
    accent = Color(0xFF60CDFF),
    accentHover = Color(0xFF7AD6FF),
    accentPressed = Color(0xFF47B8EB),
    onAccent = Color(0xFF001B29),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB4B4B4),
    border = Color(0xFF3A3A3A),
    divider = Color(0xFF424242),
    danger = Color(0xFFFF99A4),
    success = Color(0xFF6CCB5F),
    warning = Color(0xFFFCE100),
    micaTint = Color(0xD9202020),
    taskbarBg = Color(0xCC202020),
    overlayScrim = Color(0x66000000),
)

val LocalWin11Colors = staticCompositionLocalOf { Win11DarkColors }
