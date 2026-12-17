package com.windroid.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.windroid.core.ui.theme.FLUENT_DURATION_MS
import com.windroid.core.ui.theme.FLUENT_HOVER_MS
import com.windroid.core.ui.theme.FluentEasing
import com.windroid.core.ui.theme.Win11Dimens
import com.windroid.core.ui.theme.Win11Theme

/** Ripple olmadan 150ms ease-out hover/pressed renk degisimli modifier */
@Composable
fun Modifier.win11InteractiveBg(
    baseColor: Color = Color.Transparent,
    hoverColor: Color = Win11Theme.colors.hoverBg,
    pressedColor: Color = Win11Theme.colors.pressedBg,
    interactionSource: MutableInteractionSource,
): Modifier {
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val target = when {
        isPressed -> pressedColor
        isHovered -> hoverColor
        else -> baseColor
    }
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = FLUENT_HOVER_MS, easing = EaseOut),
        label = "win11Bg",
    )
    return this
        .pointerHoverIcon(PointerIcon.Hand)
        .background(animated)
}

@Composable
fun Win11Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val colors = Win11Theme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(Win11Dimens.ButtonRadius)
    val baseBg = if (primary) colors.accent else colors.cardBg
    val hoverBg = if (primary) colors.accentHover else colors.hoverBg
    val pressedBg = if (primary) colors.accentPressed else colors.pressedBg
    val fg = if (primary) colors.onAccent else colors.textPrimary

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .border(1.dp, if (primary) Color.Transparent else colors.border, shape)
            .win11InteractiveBg(baseBg, hoverBg, pressedBg, interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = Win11Theme.typography.bodyStrong,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun Win11Toggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = Win11Theme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.accent else Color.Transparent,
        animationSpec = tween(FLUENT_DURATION_MS, easing = FluentEasing),
        label = "toggleTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 4.dp,
        animationSpec = tween(FLUENT_DURATION_MS, easing = FluentEasing),
        label = "toggleThumb",
    )
    val thumbColor = when {
        checked -> colors.onAccent
        else -> colors.textSecondary
    }

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .size(width = 40.dp, height = 20.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, if (checked) colors.accent else colors.textSecondary, CircleShape)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = { onCheckedChange(!checked) },
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(12.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Composable
fun Win11SearchBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = Win11Theme.colors
    val shape = RoundedCornerShape(Win11Dimens.InputRadius)

    Row(
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(colors.cardBg)
            .border(1.dp, colors.border, shape)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(placeholder, style = Win11Theme.typography.body, color = colors.textSecondary, maxLines = 1)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = Win11Theme.typography.body.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

/** Windows 11 Settings satiri: sol ikon, baslik+alt aciklama, sagda kontrol, hover'da 4dp accent serit */
@Composable
fun Win11SettingCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    val colors = Win11Theme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(Win11Dimens.CardRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f)
            .clip(shape)
            .border(1.dp, colors.border, shape)
            .win11InteractiveBg(colors.cardBg, colors.hoverBg, colors.pressedBg, interactionSource)
            .then(
                if (onClick != null && enabled) {
                    Modifier.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(vertical = 12.dp, horizontal = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Hover'da 4dp accent sol serit
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(if (isHovered && enabled) colors.accent else Color.Transparent)
        )
        Spacer(Modifier.width(12.dp))
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = Win11Theme.typography.bodyStrong, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = Win11Theme.typography.caption, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(12.dp))
        Box(modifier = Modifier.padding(end = 14.dp)) {
            trailing()
        }
    }
}

@Composable
fun Win11Badge(
    text: String,
    color: Color = Win11Theme.colors.accent,
    textColor: Color = Win11Theme.colors.onAccent,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = Win11Theme.typography.micro, color = textColor)
    }
}
