package com.shelfie.app.presentation.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.PantryItem
import com.shelfie.app.domain.model.SavedRecipe
import com.shelfie.app.presentation.common.FALLBACK_INGREDIENT_EMOJI
import com.shelfie.app.presentation.common.ScreenHeader
import com.shelfie.app.presentation.common.displayEmoji
import com.shelfie.app.presentation.designsystem.FoodIcon
import com.shelfie.app.presentation.designsystem.FrizzyButton
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.designsystem.FrizzyTabs
import com.shelfie.app.presentation.designsystem.FrizzyTextButton
import com.shelfie.app.presentation.designsystem.ListRow
import com.shelfie.app.presentation.designsystem.SwipeAction
import com.shelfie.app.presentation.designsystem.SwipeActionsRow
import com.shelfie.app.presentation.designsystem.SwipeHint
import com.shelfie.app.presentation.mascot.Frizzy
import com.shelfie.app.presentation.mascot.FrizzyMood
import com.shelfie.app.presentation.mascot.MascotMessage
import com.shelfie.app.presentation.theme.freshnessPalette
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun RecipeHistoryRoute(
    onOpenRecipe: (Long) -> Unit,
    onNewRecipe: () -> Unit,
    onCookWithWhatIHave: () -> Unit = {},
    onOpenMealPlan: () -> Unit = {},
    viewModel: RecipeHistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Something may have been eaten, scanned or spoiled since the tab was last open.
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshExpiring()
        onPauseOrDispose {}
    }
    RecipeHistoryScreen(
        state = state,
        onFilterSelected = viewModel::selectFilter,
        onOpenRecipe = { onOpenRecipe(it.id) },
        onToggleFavorite = viewModel::toggleFavorite,
        onDelete = viewModel::delete,
        onNewRecipe = onNewRecipe,
        onCookWithWhatIHave = onCookWithWhatIHave,
        onOpenMealPlan = onOpenMealPlan,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeHistoryScreen(
    state: RecipeHistoryUiState,
    onFilterSelected: (HistoryFilter) -> Unit,
    onOpenRecipe: (SavedRecipe) -> Unit,
    onToggleFavorite: (SavedRecipe) -> Unit,
    onDelete: (SavedRecipe) -> Unit,
    onNewRecipe: () -> Unit,
    onCookWithWhatIHave: () -> Unit = {},
    onOpenMealPlan: () -> Unit = {},
) {
    var pendingDelete by remember { mutableStateOf<SavedRecipe?>(null) }
    val context = LocalContext.current
    val showSwipeHint = remember { SwipeHint.shouldShow(context, SWIPE_HINT_KEY) }
    val hintedId = if (showSwipeHint) state.recipes.firstOrNull()?.id else null

    Scaffold { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }
            !state.hasAnyRecipe -> EmptyHistory(onNewRecipe, onCookWithWhatIHave, Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                // Bottom padding keeps the last card clear of the dock's raised scan button.
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "header") {
                    ScreenHeader(
                        title = stringResource(R.string.history_title),
                        subtitle = stringResource(
                            R.string.history_counts,
                            state.counts[HistoryFilter.ALL] ?: 0,
                            state.counts[HistoryFilter.COOKED] ?: 0,
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
                item(key = "hero") {
                    RescueHero(
                        expiring = state.expiring,
                        onNewRecipe = onNewRecipe,
                        onCookWithWhatIHave = onCookWithWhatIHave,
                    )
                }
                item(key = "actions") {
                    // Two ways in, as rows of one list: not two equal cards side by side.
                    Column {
                        ListRow(
                            title = stringResource(R.string.picker_entry_title),
                            subtitle = stringResource(R.string.history_pick_sub),
                            leading = { RowIcon(painterResource(R.drawable.ic_restaurant)) },
                            onClick = onCookWithWhatIHave,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 44.dp))
                        ListRow(
                            leading = { RowIcon(painterResource(R.drawable.ic_calendar)) },
                            title = stringResource(R.string.plan_title),
                            subtitle = if (state.plannedThisWeek > 0) {
                                pluralStringResource(R.plurals.history_plan_sub, state.plannedThisWeek, state.plannedThisWeek)
                            } else {
                                stringResource(R.string.history_plan_empty)
                            },
                            onClick = onOpenMealPlan,
                        )
                    }
                }
                item(key = "filters") {
                    FrizzyTabs(
                        labels = HistoryFilter.entries.map { "${stringResource(it.labelRes)} ${state.counts[it] ?: 0}" },
                        selectedIndex = HistoryFilter.entries.indexOf(state.filter),
                        onSelect = { onFilterSelected(HistoryFilter.entries[it]) },
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (state.recipes.isEmpty()) {
                    item(key = "emptyFilter") {
                        Text(
                            text = stringResource(R.string.history_filter_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp).fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                items(state.recipes, key = { it.id }) { saved ->
                    // Deleting swipes left like everywhere else; it asks first (a recipe can't be
                    // made again for free), so the row comes back if the user cancels.
                    SwipeActionsRow(
                        end = SwipeAction(
                            label = stringResource(R.string.action_delete),
                            icon = painterResource(R.drawable.ic_delete),
                            color = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                            onAction = { pendingDelete = saved },
                        ),
                        hint = saved.id == hintedId,
                        onHintShown = { SwipeHint.markShown(context, SWIPE_HINT_KEY) },
                        onSwiped = { SwipeHint.markLearned(context, SWIPE_HINT_KEY) },
                        snapBack = true,
                        modifier = Modifier.animateItem(),
                    ) {
                        HistoryCard(
                            saved = saved,
                            onClick = { onOpenRecipe(saved) },
                            onToggleFavorite = { onToggleFavorite(saved) },
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { saved ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.history_delete_title)) },
            text = { Text(stringResource(R.string.history_delete_message, saved.recipe.title)) },
            confirmButton = {
                FrizzyTextButton(onClick = { onDelete(saved); pendingDelete = null }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                FrizzyTextButton(onClick = { pendingDelete = null }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

/**
 * The tab's point, on top: chef Frizzy shows what is about to spoil and cooks it in one tap.
 * With nothing at risk, the same card invites cooking with any products instead.
 */
@Composable
private fun RescueHero(
    expiring: List<PantryItem>,
    onNewRecipe: () -> Unit,
    onCookWithWhatIHave: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val hasExpiring = expiring.isNotEmpty()
    // Plain on the page, no tinted card: the pantry and the statistics keep the mint.
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Frizzy and the message side by side on the card itself: no speech bubble inside it.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hasExpiring) {
                            pluralStringResource(R.plurals.history_hero_expiring_title, expiring.size, expiring.size)
                        } else {
                            stringResource(R.string.history_hero_idle_title)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = stringResource(if (hasExpiring) R.string.history_hero_expiring_body else R.string.history_hero_idle_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Frizzy(mood = FrizzyMood.CHEF, size = 56.dp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.weight(1f).clearAndSetSemantics { },
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    expiring.forEach { item -> FoodIcon(emoji = item.displayEmoji, size = 32.dp) }
                }
                FrizzyButton(onClick = if (hasExpiring) onNewRecipe else onCookWithWhatIHave) {
                    Text(stringResource(if (hasExpiring) R.string.history_hero_cta else R.string.history_hero_pick))
                }
            }
        }
    }
}

/** A list row's picture for an entry point: a line icon in the brand colour. */
@Composable
private fun RowIcon(painter: Painter) {
    Icon(painter = painter, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
}

@Composable
private fun HistoryCard(
    saved: SavedRecipe,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recipe = saved.recipe
    val scheme = MaterialTheme.colorScheme
    val fresh = MaterialTheme.freshnessPalette.fresh
    val formatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }
    val date = remember(saved.createdAt) { saved.createdAt.atZone(ZoneId.systemDefault()).toLocalDate().format(formatter) }
    val emojis = recipe.rescuedIngredients.mapNotNull { it.emoji }.ifEmpty { listOf(FALLBACK_INGREDIENT_EMOJI) }
    val rescued = recipe.rescuedIngredients.size

    // A list row like the pantry's: picture, title, plain facts; a divider instead of a card.
    val meta = listOfNotNull(
        pluralStringResource(R.plurals.recipe_time_minutes, recipe.cookingTimeMinutes, recipe.cookingTimeMinutes),
        date,
        if (saved.isCooked) stringResource(R.string.recipe_badge_cooked) else null,
    ).joinToString(", ")
    Column(modifier = modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(FrizzyShapes.M)
                .clickable(onClick = onClick)
                .padding(top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlateThumb(emojis = emojis)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = meta, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, maxLines = 1)
                if (rescued > 0) {
                    Text(
                        text = pluralStringResource(R.plurals.history_rescued, rescued, rescued),
                        style = MaterialTheme.typography.labelLarge,
                        color = fresh.onContainer,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        painter = painterResource(if (saved.isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
                        contentDescription = stringResource(
                            if (saved.isFavorite) R.string.recipe_action_unfavorite else R.string.recipe_action_favorite,
                        ),
                        tint = if (saved.isFavorite) scheme.tertiary else scheme.outline,
                    )
                }
            }
        }
        HorizontalDivider(color = scheme.outlineVariant)
    }
}

/** The recipe's "cover": its first two rescued ingredients on a little plate, as on the recipe screen. */
@Composable
private fun PlateThumb(emojis: List<String>) {
    val scheme = MaterialTheme.colorScheme
    val plate = scheme.surfaceContainerLowest
    val bed = scheme.tertiary.copy(alpha = 0.16f)
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(FrizzyShapes.L)
            .background(scheme.tertiaryContainer)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(52.dp)) {
            val r = size.minDimension / 2
            drawCircle(color = plate, radius = r)
            drawCircle(color = bed, radius = r * 0.72f)
        }
        FoodIcon(emoji = emojis[0], size = 25.dp, modifier = Modifier.offset(x = (-8).dp, y = (-7).dp))
        emojis.getOrNull(1)?.let {
            FoodIcon(emoji = it, size = 21.dp, modifier = Modifier.offset(x = 11.dp, y = 10.dp))
        }
    }
}

@Composable
private fun EmptyHistory(onNewRecipe: () -> Unit, onCookWithWhatIHave: () -> Unit, modifier: Modifier = Modifier) {
    MascotMessage(
        mood = FrizzyMood.CHEF,
        title = stringResource(R.string.history_empty_title),
        message = stringResource(R.string.history_empty_subtitle),
        primaryAction = stringResource(R.string.dashboard_rescue_action) to onNewRecipe,
        secondaryAction = stringResource(R.string.picker_entry_title) to onCookWithWhatIHave,
        modifier = modifier,
    )
}

private val HistoryFilter.labelRes: Int
    get() = when (this) {
        HistoryFilter.ALL -> R.string.history_filter_all
        HistoryFilter.FAVORITES -> R.string.history_filter_favorites
        HistoryFilter.COOKED -> R.string.history_filter_cooked
    }

private const val SWIPE_HINT_KEY = "recipes"
