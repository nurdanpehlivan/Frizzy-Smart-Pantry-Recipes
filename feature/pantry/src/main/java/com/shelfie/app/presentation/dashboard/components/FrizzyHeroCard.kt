package com.shelfie.app.presentation.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.shelfie.app.core.ui.R
import com.shelfie.app.presentation.common.AiAllowance
import com.shelfie.app.presentation.common.AiAllowanceLine
import com.shelfie.app.presentation.common.HighlightCard
import com.shelfie.app.presentation.dashboard.PantryFilter
import com.shelfie.app.presentation.designsystem.FoodIcon
import com.shelfie.app.presentation.designsystem.FrizzyButton
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.designsystem.FrizzySpacing
import com.shelfie.app.presentation.mascot.Frizzy
import com.shelfie.app.presentation.mascot.FrizzyMood
import com.shelfie.app.presentation.theme.StatusColors
import com.shelfie.app.presentation.theme.extendedColors
import com.shelfie.app.presentation.theme.freshnessPalette

/**
 * The top of the pantry (DESIGN.md): one summary card with the total, Frizzy, and a bar of the
 * pantry's split into safe, soon and urgent; the three counts under it filter the list (tap
 * again for everything). While something can still be saved, the rescue
 * recipe follows as the screen's main call to action, showing the very foods it would use.
 */
@Composable
fun FrizzyHeroCard(
    criticalCount: Int,
    warningCount: Int,
    freshCount: Int,
    selectedFilter: PantryFilter?,
    onFilterSelected: (PantryFilter?) -> Unit,
    showRescueRecipe: Boolean,
    onRescueRecipe: () -> Unit,
    rescueEmojis: List<String> = emptyList(),
    onOpenPremium: () -> Unit = {},
    modifier: Modifier = Modifier,
    sprout: Int = 0,
) {
    val extended = MaterialTheme.extendedColors
    val palette = MaterialTheme.freshnessPalette
    val total = criticalCount + warningCount + freshCount
    val mood: FrizzyMood
    val message: String
    when {
        criticalCount > 0 -> {
            mood = FrizzyMood.WORRIED
            message = pluralStringResource(R.plurals.dashboard_hero_critical_title, criticalCount, criticalCount)
        }
        warningCount > 0 -> {
            mood = FrizzyMood.HAPPY
            message = pluralStringResource(R.plurals.dashboard_hero_warning_title, warningCount, warningCount)
        }
        else -> {
            mood = FrizzyMood.HAPPY
            message = stringResource(R.string.dashboard_hero_fresh_title)
        }
    }
    fun toggle(filter: PantryFilter) = onFilterSelected(if (selectedFilter == filter) null else filter)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HighlightCard(modifier = Modifier.fillMaxWidth(), shape = FrizzyShapes.L) {
            Column(modifier = Modifier.padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pluralStringResource(R.plurals.dashboard_product_count_total, total, total),
                            style = MaterialTheme.typography.headlineMedium,
                            color = extended.onHero,
                        )
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.onHeroVariant,
                        )
                    }
                    // Frizzy's mood tells how the pantry is doing; the bar below shows the split.
                    Frizzy(mood = mood, size = 56.dp, sprout = sprout)
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (total > 0) {
                    SplitBar(
                        parts = listOf(
                            freshCount to palette.fresh,
                            warningCount to palette.warning,
                            criticalCount to palette.critical,
                        ),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    CountFilter(
                        count = freshCount,
                        label = stringResource(R.string.freshness_fresh),
                        colors = palette.fresh,
                        selected = selectedFilter == PantryFilter.SAFE,
                        onClick = { toggle(PantryFilter.SAFE) },
                    )
                    CountFilter(
                        count = warningCount,
                        label = stringResource(R.string.dashboard_count_soon),
                        colors = palette.warning,
                        selected = selectedFilter == PantryFilter.SOON,
                        onClick = { toggle(PantryFilter.SOON) },
                    )
                    CountFilter(
                        count = criticalCount,
                        label = stringResource(R.string.dashboard_count_urgent),
                        colors = palette.critical,
                        selected = selectedFilter == PantryFilter.URGENT,
                        onClick = { toggle(PantryFilter.URGENT) },
                    )
                }
            }
        }
        if (showRescueRecipe) {
            RescueRecipeCard(emojis = rescueEmojis, onClick = onRescueRecipe, onOpenPremium = onOpenPremium)
        }
    }
}

/** The pantry's split as one bar: each status takes its share of the width. Decorative. */
@Composable
private fun SplitBar(parts: List<Pair<Int, StatusColors>>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        parts.filter { it.first > 0 }.forEach { (count, colors) ->
            Box(
                modifier = Modifier
                    .weight(count.toFloat())
                    .fillMaxHeight()
                    .background(colors.accent),
            )
        }
    }
}

/** A count under the bar, with its status dot; a filter, underlined and bold while selected. */
@Composable
private fun CountFilter(count: Int, label: String, colors: StatusColors, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(FrizzyShapes.S)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colors.accent))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$count $label",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textDecoration = if (selected) TextDecoration.Underline else null,
            color = MaterialTheme.extendedColors.onHero,
            maxLines = 1,
        )
    }
}

/**
 * The rescue recipe, the app's signature feature, as the pantry's one solid green card: the
 * foods about to spoil, as pictures, and a big white button that turns them into a meal.
 */
@Composable
private fun RescueRecipeCard(emojis: List<String>, onClick: () -> Unit, onOpenPremium: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    // Solid brand green on the white page; on the dark page a deep green with light text, so
    // there is no big bright block (DESIGN.md).
    val dark = scheme.background.luminance() < 0.5f
    val cardColor = if (dark) scheme.primaryContainer else scheme.primary
    val textColor = if (dark) scheme.onPrimaryContainer else scheme.onPrimary
    val tileColor = if (dark) scheme.surfaceContainerHigh else scheme.onPrimary
    val buttonColor = if (dark) scheme.primary else scheme.onPrimary
    val buttonText = if (dark) scheme.onPrimary else scheme.primary
    val shown = emojis.take(MAX_RESCUE_ICONS)
    val more = emojis.size - shown.size
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FrizzyShapes.L)
            .background(cardColor)
            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.dashboard_rescue_title),
            style = MaterialTheme.typography.titleLarge,
            color = textColor,
        )
        Text(
            text = stringResource(R.string.dashboard_rescue_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = textColor.copy(alpha = 0.85f),
        )
        if (shown.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            // Decorative: the list below names each food.
            Row(
                modifier = Modifier.clearAndSetSemantics { },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                shown.forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(tileColor, FrizzyShapes.L),
                        contentAlignment = Alignment.Center,
                    ) {
                        FoodIcon(emoji = emoji, size = 36.dp)
                    }
                }
                if (more > 0) {
                    Text(text = "+$more", style = MaterialTheme.typography.titleMedium, color = textColor)
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        FrizzyButton(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = buttonColor, contentColor = buttonText),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(text = stringResource(R.string.dashboard_rescue_action), style = MaterialTheme.typography.titleMedium)
        }
        // Free recipes left today, before the limit is hit; nothing for Premium users.
        AiAllowanceLine(
            kind = AiAllowance.RECIPES,
            onOpenPremium = onOpenPremium,
            contentColor = textColor.copy(alpha = 0.85f),
            linkColor = textColor,
            modifier = Modifier.padding(top = FrizzySpacing.S),
        )
    }
}

private const val MAX_RESCUE_ICONS = 4
