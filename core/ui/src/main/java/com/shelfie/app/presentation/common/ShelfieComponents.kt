package com.shelfie.app.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelfie.app.core.ui.R
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.theme.extendedColors

/*
 * Shelfie's small component kit, built on Compose foundation rather than Material's cards, top
 * bars and buttons (DESIGN.md). Surfaces are flat: white with a 1dp rule, no shadows, no glow.
 */

/** A flat surface: [color] fill, optional [border], clickable when [onClick] is set. */
@Composable
private fun FlatSurface(
    modifier: Modifier,
    shape: Shape,
    color: Color,
    contentColor: Color,
    border: BorderStroke?,
    onClick: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(shape)
            .background(color)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
    }
}

/**
 * The one highlighted block a screen may have (pantry summary, statistics headline, Premium):
 * a soft green fill, no border.
 */
@Composable
fun HighlightCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = FrizzyShapes.L,
    content: @Composable () -> Unit,
) {
    val extended = MaterialTheme.extendedColors
    FlatSurface(
        modifier = modifier,
        shape = shape,
        color = extended.hero,
        contentColor = extended.onHero,
        border = null,
        onClick = onClick,
    ) { content() }
}

/**
 * The standard content card: white with a hairline. Pass a [containerColor] for a tinted card,
 * or leave [Color.Unspecified] for the plain one.
 */
@Composable
fun ShelfieCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.large,
    containerColor: Color = Color.Unspecified,
    border: BorderStroke? = BorderStroke(1.dp, MaterialTheme.extendedColors.glassBorder),
    content: @Composable ColumnScope.() -> Unit,
) {
    val plain = containerColor == Color.Unspecified
    FlatSurface(
        modifier = modifier,
        shape = shape,
        color = if (plain) MaterialTheme.extendedColors.glassTop else containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = if (plain) border else null,
        onClick = onClick,
        content = content,
    )
}

/**
 * Kept for callers from the earlier design; it draws nothing now, as the design uses no
 * coloured shadows (DESIGN.md).
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.glow(color: Color, shape: Shape, radius: Dp = 18.dp): Modifier = this

/**
 * Screen title of the main tabs: a bold, large heading with an optional muted subtitle and
 * actions on the right. It scrolls with the content, so the list gets the whole screen.
 */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = title, style = MaterialTheme.typography.headlineLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        actions()
    }
}

/** Square soft icon button for header actions such as search, notifications and back. */
@Composable
fun GlassIconButton(
    painter: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(FrizzyShapes.M)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Heading above a group of content, with an optional trailing element (count, action). */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

/**
 * Segmented buttons and filter chips share one look: the selected option in solid ink, the
 * rest white with a hairline. High contrast, and it never competes with the brand green.
 */
@Composable
fun shelfieSegmentedColors(): SegmentedButtonColors = SegmentedButtonDefaults.colors(
    activeContainerColor = MaterialTheme.colorScheme.inverseSurface,
    activeContentColor = MaterialTheme.colorScheme.inverseOnSurface,
    activeBorderColor = MaterialTheme.colorScheme.inverseSurface,
    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
)

/** See [shelfieSegmentedColors]. */
@Composable
fun shelfieFilterChipColors(): SelectableChipColors = FilterChipDefaults.filterChipColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    selectedContainerColor = MaterialTheme.colorScheme.inverseSurface,
    selectedLabelColor = MaterialTheme.colorScheme.inverseOnSurface,
)

/** Thin rule plus a flat bar for actions pinned to the bottom of a screen. */
@Composable
fun BottomActionBar(content: @Composable RowScope.() -> Unit) {
    Column(modifier = Modifier.background(MaterialTheme.extendedColors.navBar)) {
        HorizontalDivider(color = MaterialTheme.extendedColors.glassBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

/** Small label for counts, cooking time and "cooked" marks. Rounded, never a pill. */
@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Box(modifier = modifier.background(containerColor, FrizzyShapes.S)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/**
 * Top bar of pushed screens (recipe, scanner, settings): a soft square back button and a
 * compact title, drawn below the status bar. [scrollBehavior] is accepted for the callers
 * written for Material's top bar; the bar stays flat and doesn't change colour on scroll.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShelfieTopBar(
    title: String,
    onNavigateUp: (() -> Unit)?,
    navigationContentDescription: String = stringResource(R.string.action_navigate_up),
    @Suppress("UNUSED_PARAMETER") scrollBehavior: TopAppBarScrollBehavior? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onNavigateUp != null) {
            GlassIconButton(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = navigationContentDescription,
                onClick = onNavigateUp,
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}
