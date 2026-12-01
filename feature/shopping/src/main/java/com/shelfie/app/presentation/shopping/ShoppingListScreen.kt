package com.shelfie.app.presentation.shopping

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.Category
import com.shelfie.app.domain.model.FoodCategories
import com.shelfie.app.domain.model.ShoppingItem
import com.shelfie.app.presentation.common.MemberAvatar
import com.shelfie.app.presentation.common.ScreenHeader
import com.shelfie.app.presentation.common.ShelfieCard
import com.shelfie.app.presentation.common.displayName
import com.shelfie.app.presentation.common.emoji
import com.shelfie.app.presentation.common.foodEmoji
import com.shelfie.app.presentation.common.labelRes
import com.shelfie.app.presentation.designsystem.FoodIcon
import com.shelfie.app.presentation.designsystem.FrizzyButton
import com.shelfie.app.presentation.designsystem.FrizzyRadius
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.designsystem.FrizzySpacing
import com.shelfie.app.presentation.designsystem.FrizzyTextButton
import com.shelfie.app.presentation.designsystem.SectionTitle
import com.shelfie.app.presentation.designsystem.SwipeAction
import com.shelfie.app.presentation.designsystem.SwipeActionsRow
import com.shelfie.app.presentation.designsystem.SwipeHint
import com.shelfie.app.presentation.mascot.Frizzy
import com.shelfie.app.presentation.mascot.FrizzyMood
import com.shelfie.app.presentation.theme.extendedColors
import kotlinx.coroutines.launch

@Composable
fun ShoppingListRoute(viewModel: ShoppingListViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ShoppingEffect.Bought -> launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = resources.getString(R.string.shopping_bought_one, effect.item.name),
                        actionLabel = resources.getString(R.string.shopping_action_to_pantry),
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) viewModel.stockUp(effect.item)
                }
                is ShoppingEffect.Deleted -> launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = resources.getString(R.string.shopping_deleted, effect.item.name),
                        actionLabel = resources.getString(R.string.action_undo),
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) viewModel.restore(effect.item)
                }
                is ShoppingEffect.StockedUp -> launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        resources.getQuantityString(R.plurals.shopping_stocked_up, effect.count, effect.count),
                    )
                }
            }
        }
    }
    ShoppingListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onStockUpBought = viewModel::stockUpBought,
        onAdd = { viewModel.add(it) },
        onCheckedChange = viewModel::setChecked,
        onDelete = viewModel::delete,
        onClearBought = viewModel::clearBought,
    )
}

/** One rounded card per aisle: rows join into it, only the first and last round their corners. */
private val GroupRadius = FrizzyRadius.L

@Composable
fun ShoppingListScreen(
    state: ShoppingListUiState,
    onAdd: (String) -> Unit,
    onCheckedChange: (ShoppingItem, Boolean) -> Unit,
    onDelete: (ShoppingItem) -> Unit,
    onClearBought: () -> Unit,
    onStockUpBought: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var newItem by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    // The first row nudges left once to show that rows swipe away, until the user has done it.
    val showSwipeHint = remember { SwipeHint.shouldShow(context, SWIPE_HINT_KEY) }
    val hintedId = if (showSwipeHint) state.aisles.firstOrNull()?.items?.firstOrNull()?.id else null
    val swipe = SwipeCallbacks(
        hintedId = hintedId,
        onHintShown = { SwipeHint.markShown(context, SWIPE_HINT_KEY) },
        onSwiped = { SwipeHint.markLearned(context, SWIPE_HINT_KEY) },
    )
    fun submit() {
        onAdd(newItem)
        newItem = ""
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // Above the dock's raised scan button, which reaches ~30 dp into the screen.
            if (state.bought.isNotEmpty()) {
                StockUpBar(
                    count = state.bought.size,
                    onStockUp = onStockUpBought,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                )
            }
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = FrizzySpacing.ScreenEdge, end = FrizzySpacing.ScreenEdge, top = 4.dp, bottom = 48.dp),
        ) {
            item(key = "header") {
                ScreenHeader(
                    title = stringResource(R.string.shopping_title),
                    subtitle = if (state.toBuy.isNotEmpty()) {
                        pluralStringResource(R.plurals.shopping_to_buy, state.toBuy.size, state.toBuy.size)
                    } else {
                        null
                    },
                )
            }
            item(key = "input") {
                AddField(
                    value = newItem,
                    onValueChange = { newItem = it },
                    onSubmit = ::submit,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            if (state.suggestions.isNotEmpty()) {
                item(key = "suggestionsTitle") { SectionTitle(stringResource(R.string.shopping_suggestions)) }
                item(key = "suggestions") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.suggestions, key = { it }) { name ->
                            SuggestionTile(name = name, onClick = { onAdd(name) })
                        }
                    }
                }
            }

            if (state.toBuy.isEmpty()) {
                item(key = "empty") {
                    ShelfieCard(
                        modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = null,
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Frizzy(mood = FrizzyMood.SLEEPY, size = 64.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.shopping_empty),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            // One card per aisle, in walking order through the shop.
            state.aisles.forEach { aisle ->
                item(key = "aisle_${aisle.category}") {
                    SectionTitle(stringResource(aisle.category.labelRes))
                }
                itemsInGroup(aisle.items, category = { aisle.category }, state.myEmail, onCheckedChange, onDelete, swipe)
            }

            if (state.bought.isNotEmpty()) {
                item(key = "boughtTitle") {
                    SectionTitle(stringResource(R.string.shopping_bought)) {
                        FrizzyTextButton(onClick = onClearBought) {
                            Text(stringResource(R.string.shopping_clear_bought))
                        }
                    }
                }
                itemsInGroup(
                    state.bought,
                    category = { FoodCategories.guess(it.name) ?: Category.OTHER },
                    state.myEmail,
                    onCheckedChange,
                    onDelete,
                    swipe,
                )
            }
        }
    }
}

/** The rows of one group, each shaped as its slice of a single rounded card. */
private fun LazyListScope.itemsInGroup(
    items: List<ShoppingItem>,
    category: (ShoppingItem) -> Category,
    myEmail: String?,
    onCheckedChange: (ShoppingItem, Boolean) -> Unit,
    onDelete: (ShoppingItem) -> Unit,
    swipe: SwipeCallbacks,
) {
    items.forEachIndexed { index, entry ->
        item(key = entry.id) {
            // Deleting is rare, so it lives in a swipe (with undo), not a bin on every row; the
            // swipe looks and behaves the same as the pantry's.
            val scheme = MaterialTheme.colorScheme
            SwipeActionsRow(
                end = SwipeAction(
                    label = stringResource(R.string.action_delete),
                    icon = painterResource(R.drawable.ic_delete),
                    color = scheme.error,
                    contentColor = scheme.onError,
                    onAction = { onDelete(entry) },
                ),
                hint = entry.id == swipe.hintedId,
                onHintShown = swipe.onHintShown,
                onSwiped = swipe.onSwiped,
                modifier = Modifier.animateItem(),
            ) {
                ShoppingRow(
                    item = entry,
                    emoji = foodEmoji(entry.name, category(entry)),
                    // Your own items need no face; only what someone else in the household added.
                    addedByOther = entry.addedBy?.takeUnless { myEmail != null && it.equals(myEmail, ignoreCase = true) },
                    isFirst = index == 0,
                    isLast = index == items.lastIndex,
                    onCheckedChange = onCheckedChange,
                    onDelete = { onDelete(entry) },
                )
            }
        }
    }
}

/** Who gets the swipe hint, and what to remember about it. */
private class SwipeCallbacks(val hintedId: Long?, val onHintShown: () -> Unit, val onSwiped: () -> Unit)

private const val SWIPE_HINT_KEY = "shopping"

/**
 * The composer: one field with its + inside, which turns green once there is something to add.
 * Done on the keyboard adds too.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddField(value: String, onValueChange: (String) -> Unit, onSubmit: () -> Unit, modifier: Modifier = Modifier) {
    val extended = MaterialTheme.extendedColors
    val scheme = MaterialTheme.colorScheme
    val enabled = value.isNotBlank()
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(stringResource(R.string.shopping_add_hint)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        trailingIcon = {
            Box(
                modifier = Modifier
                    .padding(end = FrizzySpacing.XS)
                    .size(44.dp)
                    .clip(FrizzyShapes.M)
                    .background(if (enabled) scheme.primary else Color.Transparent)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onSubmit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.shopping_add),
                    tint = if (enabled) scheme.onPrimary else scheme.outline,
                )
            }
        },
        shape = FrizzyShapes.L,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = scheme.surfaceContainerLowest,
            unfocusedContainerColor = scheme.surfaceContainerLowest,
            disabledContainerColor = scheme.surfaceContainerLowest,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, extended.glassBorder, FrizzyShapes.L),
    )
}

/** "Recently ran out": the food as a small tile, like a shelf; one tap puts it back on the list. */
@Composable
private fun SuggestionTile(name: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(FrizzyShapes.L)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.shopping_add), onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, FrizzyShapes.L),
            contentAlignment = Alignment.Center,
        ) {
            FoodIcon(emoji = foodEmoji(name, FoodCategories.guess(name) ?: Category.OTHER), size = 36.dp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShoppingRow(
    item: ShoppingItem,
    emoji: String,
    addedByOther: String?,
    isFirst: Boolean,
    isLast: Boolean,
    onCheckedChange: (ShoppingItem, Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = MaterialTheme.extendedColors
    // Long press opens a small menu: the visible way to delete, besides the swipe.
    var menuOpen by remember { mutableStateOf(false) }
    val deleteLabel = stringResource(R.string.action_delete)
    val top = if (isFirst) GroupRadius else 0.dp
    val bottom = if (isLast) GroupRadius else 0.dp
    val shape = RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
    val checkedLabel = stringResource(R.string.shopping_bought)

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            shape = shape,
            color = if (item.isChecked) scheme.surfaceContainerLow else scheme.surfaceContainerLowest,
            contentColor = scheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .combinedClickable(
                    onClick = { onCheckedChange(item, !item.isChecked) },
                    onLongClick = { menuOpen = true },
                    onLongClickLabel = deleteLabel,
                )
                .semantics {
                    role = Role.Checkbox
                    toggleableState = ToggleableState(item.isChecked)
                    if (item.isChecked) stateDescription = checkedLabel
                },
        ) {
            Column {
                if (!isFirst) HorizontalDivider(color = extended.glassBorder, modifier = Modifier.padding(start = 70.dp))
                Row(
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .padding(end = FrizzySpacing.M),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // The row is the toggle; this is only its picture, sized like a 44 dp target.
                    // Starts on the same edge as the group titles above.
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        RoundCheck(checked = item.isChecked)
                    }
                    FoodIcon(
                        emoji = emoji,
                        size = 24.dp,
                        modifier = Modifier.alpha(if (item.isChecked) 0.5f else 1f),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f).alpha(if (item.isChecked) 0.6f else 1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        // Amount and, for a recipe's missing ingredient, what it is for; plain text, no tag.
                        val meta = listOfNotNull(
                            item.amount.takeIf { it.isNotEmpty() },
                            if (item.fromRecipe) stringResource(R.string.shopping_for_recipe) else null,
                        ).joinToString(", ")
                        if (meta.isNotEmpty()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (addedByOther != null) {
                        AddedByAvatar(email = addedByOther, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(deleteLabel) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_delete), contentDescription = null) },
                onClick = {
                    menuOpen = false
                    onDelete()
                },
            )
        }
    }
}

/** Who added the item, in their household colour; read out as "Added by …". */
@Composable
private fun AddedByAvatar(email: String, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.shopping_added_by, displayName(email))
    MemberAvatar(
        email = email,
        size = 26.dp,
        modifier = modifier.semantics { contentDescription = description },
    )
}

@Composable
private fun RoundCheck(checked: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(24.dp)
            .then(
                if (checked) {
                    Modifier.background(scheme.primary, CircleShape)
                } else {
                    Modifier.border(2.dp, scheme.outline, CircleShape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = scheme.onPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}


/** Once something is ticked off: what was bought, and one button that puts it all in the pantry. */
@Composable
private fun StockUpBar(count: Int, onStockUp: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(FrizzyShapes.L)
            .background(scheme.surfaceVariant)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = pluralStringResource(R.plurals.shopping_bought_ready, count, count),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            modifier = Modifier.weight(1f),
        )
        FrizzyButton(onClick = onStockUp) {
            Text(text = stringResource(R.string.shopping_action_to_pantry))
        }
    }
}
