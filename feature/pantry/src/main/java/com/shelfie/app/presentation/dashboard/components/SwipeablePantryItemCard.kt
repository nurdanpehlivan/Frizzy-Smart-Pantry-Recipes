package com.shelfie.app.presentation.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shelfie.app.core.ui.R
import com.shelfie.app.presentation.common.FreshnessRing
import com.shelfie.app.presentation.common.daysLeftText
import com.shelfie.app.presentation.common.displayEmoji
import com.shelfie.app.presentation.common.formatQuantity
import com.shelfie.app.presentation.common.labelRes
import com.shelfie.app.presentation.dashboard.DashboardItem
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.designsystem.SwipeAction
import com.shelfie.app.presentation.designsystem.SwipeActionsRow
import com.shelfie.app.presentation.theme.freshnessPalette

/**
 * A pantry row with the shared swipe actions (DESIGN.md): right for eaten, left for thrown
 * away. [hint] makes the row show both once by itself.
 */
@Composable
fun SwipeablePantryItemCard(
    entry: DashboardItem,
    onConsumed: () -> Unit,
    onWasted: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    hint: Boolean = false,
    onHintShown: () -> Unit = {},
    onSwiped: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    SwipeActionsRow(
        modifier = modifier,
        start = SwipeAction(
            label = stringResource(R.string.dashboard_action_consumed),
            icon = painterResource(R.drawable.ic_check),
            color = MaterialTheme.freshnessPalette.fresh.accent,
            // Light accents in dark mode need dark content; the card colour is the inverse in both modes.
            contentColor = scheme.surfaceContainerLowest,
            onAction = onConsumed,
        ),
        end = SwipeAction(
            label = stringResource(R.string.dashboard_action_wasted),
            icon = painterResource(R.drawable.ic_delete),
            color = scheme.error,
            contentColor = scheme.onError,
            onAction = onWasted,
        ),
        hint = hint,
        onHintShown = onHintShown,
        onSwiped = onSwiped,
    ) {
        PantryItemCard(entry = entry, onClick = onClick)
    }
}

/**
 * One pantry item as a flat row (DESIGN.md: rows, not cards): the food in its freshness ring,
 * name, amount and place, and the days left as a small tag in the freshness colour.
 */
@Composable
fun PantryItemCard(entry: DashboardItem, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val colors = MaterialTheme.freshnessPalette.forStatus(entry.status)
    val item = entry.item

    // An opaque base, so the swipe colours don't shine through the row.
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FreshnessRing(
                emoji = item.displayEmoji,
                shelfLifeLeft = entry.shelfLifeLeft,
                status = entry.status,
                size = 52.dp,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    // Where it is kept, so a frozen or moved item visibly changes.
                    text = formatQuantity(item.quantity) + " " + stringResource(item.unit.labelRes) +
                        ", " + stringResource(item.location.labelRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                // "≈": no printed date, the expiry is an estimate from the product type.
                text = (if (item.isExpiryEstimated) "≈ " else "") + daysLeftText(entry.daysLeft),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onContainer,
                maxLines = 1,
                modifier = Modifier
                    .background(colors.container, FrizzyShapes.S)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
