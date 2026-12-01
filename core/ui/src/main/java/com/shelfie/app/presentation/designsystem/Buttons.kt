package com.shelfie.app.presentation.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/*
 * Frizzy's buttons (DESIGN.md), drawn with foundation instead of Material's. 16dp corners, not
 * pills; at least 48dp tall; the label says exactly what happens. Four kinds:
 *  - FrizzyButton: the screen's main action, solid green.
 *  - FrizzyTonalButton: a secondary action that should still stand out, soft green.
 *  - FrizzyOutlinedButton: a neutral secondary action, hairline outline.
 *  - FrizzyTextButton: low-emphasis actions in rows and dialogs, green text.
 * [colors] is accepted so screens written for Material's buttons keep their custom colours.
 */

private val ButtonShape = FrizzyShapes.L
private val DefaultPadding = PaddingValues(horizontal = FrizzySpacing.ScreenEdge, vertical = 12.dp)
private val TextPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
private const val DISABLED_ALPHA = 0.4f
private const val PRESSED_SCALE = 0.97f
private const val PRESS_MILLIS = 120

@Composable
fun FrizzyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    contentPadding: PaddingValues = DefaultPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    BaseButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        container = colors?.containerColor ?: scheme.primary,
        content = colors?.contentColor ?: scheme.onPrimary,
        border = null,
        contentPadding = contentPadding,
        body = content,
    )
}

@Composable
fun FrizzyTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    contentPadding: PaddingValues = DefaultPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    BaseButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        container = colors?.containerColor ?: scheme.primaryContainer,
        content = colors?.contentColor ?: scheme.onPrimaryContainer,
        border = null,
        contentPadding = contentPadding,
        body = content,
    )
}

@Composable
fun FrizzyOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = DefaultPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    BaseButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        container = colors?.containerColor ?: Color.Transparent,
        content = colors?.contentColor ?: scheme.onSurface,
        border = border ?: BorderStroke(2.dp, scheme.outlineVariant),
        contentPadding = contentPadding,
        body = content,
    )
}

@Composable
fun FrizzyTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    contentPadding: PaddingValues = TextPadding,
    content: @Composable RowScope.() -> Unit,
) {
    BaseButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        container = colors?.containerColor ?: Color.Transparent,
        content = colors?.contentColor ?: MaterialTheme.colorScheme.primary,
        border = null,
        contentPadding = contentPadding,
        body = content,
    )
}

@Composable
private fun BaseButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    container: Color,
    content: Color,
    border: BorderStroke?,
    contentPadding: PaddingValues,
    body: @Composable RowScope.() -> Unit,
) {
    // A small, quick press: the button gives a little under the finger and springs back.
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) PRESSED_SCALE else 1f,
        animationSpec = tween(durationMillis = PRESS_MILLIS),
        label = "buttonPress",
    )
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(ButtonShape)
            .background(container)
            .then(if (border != null) Modifier.border(border, ButtonShape) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides content,
            LocalTextStyle provides MaterialTheme.typography.labelLarge,
        ) {
            body()
        }
    }
}

/**
 * A button's face: an icon and the label. [large] is for the tall buttons of a screen's main
 * actions (bigger icon, title-size label).
 */
@Composable
fun ButtonLabel(icon: Painter, text: String, large: Boolean = false) {
    Icon(painter = icon, contentDescription = null, modifier = Modifier.size(if (large) 26.dp else 18.dp))
    Spacer(modifier = Modifier.width(if (large) FrizzySpacing.M else FrizzySpacing.S))
    Text(text = text, style = if (large) MaterialTheme.typography.titleMedium else LocalTextStyle.current)
}
