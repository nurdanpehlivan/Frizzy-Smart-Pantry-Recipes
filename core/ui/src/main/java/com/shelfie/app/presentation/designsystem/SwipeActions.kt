package com.shelfie.app.presentation.designsystem

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** What a swipe does: its label and icon on a solid [color], shown behind the row. */
class SwipeAction(
    val label: String,
    val icon: Painter,
    val color: Color,
    val contentColor: Color,
    val onAction: () -> Unit,
)

/**
 * A list row with swipe actions, the same on every screen (DESIGN.md): swiping right runs
 * [start], swiping left runs [end], each on its own solid colour with icon and label; the icon
 * grows once the swipe is far enough. Both are also offered to TalkBack. With [hint], the row
 * slides by itself (left, then right if it has both) to show what is behind it, since swipes
 * can't be seen otherwise; [onHintShown] is called after it played. With [snapBack], the row
 * returns to place after the action, for actions that ask for confirmation first.
 */
@Composable
fun SwipeActionsRow(
    modifier: Modifier = Modifier,
    start: SwipeAction? = null,
    end: SwipeAction? = null,
    hint: Boolean = false,
    onHintShown: () -> Unit = {},
    onSwiped: () -> Unit = {},
    snapBack: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val currentStart by rememberUpdatedState(start)
    val currentEnd by rememberUpdatedState(end)
    val state = rememberSwipeToDismissBoxState(
        // A deliberate swipe, so scrolling never triggers an action.
        positionalThreshold = { totalDistance -> totalDistance * 0.4f },
    )
    val peek = remember { Animatable(0f) }
    val peekDistance = with(LocalDensity.current) { HintDistance.toPx() }
    val context = LocalContext.current
    if (hint) {
        LaunchedEffect(Unit) {
            if (!animationsOn(context)) return@LaunchedEffect
            delay(HINT_DELAY_MILLIS)
            if (end != null) peekTo(peek, -peekDistance)
            if (start != null) peekTo(peek, peekDistance)
            onHintShown()
        }
    }

    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = start != null,
        enableDismissFromEndToStart = end != null,
        modifier = modifier.semantics {
            customActions = listOfNotNull(start, end).map { action ->
                CustomAccessibilityAction(action.label) { action.onAction(); true }
            }
        },
        onDismiss = { direction ->
            when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> currentStart?.let { onSwiped(); it.onAction() }
                SwipeToDismissBoxValue.EndToStart -> currentEnd?.let { onSwiped(); it.onAction() }
                SwipeToDismissBoxValue.Settled -> Unit
            }
            if (snapBack) scope.launch { state.reset() }
        },
        backgroundContent = {
            // While the hint plays the row isn't being swiped, so its offset picks the side.
            val direction = when {
                state.dismissDirection != SwipeToDismissBoxValue.Settled -> state.dismissDirection
                peek.value < 0f -> SwipeToDismissBoxValue.EndToStart
                peek.value > 0f -> SwipeToDismissBoxValue.StartToEnd
                else -> SwipeToDismissBoxValue.Settled
            }
            SwipeBackground(
                action = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> start
                    SwipeToDismissBoxValue.EndToStart -> end
                    SwipeToDismissBoxValue.Settled -> null
                },
                alignEnd = direction == SwipeToDismissBoxValue.EndToStart,
                armed = state.progress > 0.4f && state.dismissDirection != SwipeToDismissBoxValue.Settled,
            )
        },
    ) {
        Box(modifier = Modifier.offset { IntOffset(peek.value.roundToInt(), 0) }) { content() }
    }
}

@Composable
private fun SwipeBackground(action: SwipeAction?, alignEnd: Boolean, armed: Boolean) {
    val color by animateColorAsState(action?.color ?: Color.Transparent, label = "swipeColor")
    val iconScale by animateFloatAsState(if (armed) 1.15f else 0.9f, label = "swipeIcon")
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(FrizzyShapes.M)
            .background(color)
            .padding(horizontal = FrizzySpacing.XXL),
        contentAlignment = if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        if (action != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painter = action.icon, contentDescription = null, tint = action.contentColor, modifier = Modifier.scale(iconScale))
                Spacer(modifier = Modifier.width(FrizzySpacing.S))
                Text(text = action.label, color = action.contentColor, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private suspend fun peekTo(peek: Animatable<Float, *>, distance: Float) {
    peek.animateTo(distance, tween(durationMillis = 350))
    delay(HINT_HOLD_MILLIS)
    peek.animateTo(0f, tween(durationMillis = 300))
    delay(HINT_GAP_MILLIS)
}

private val HintDistance = 112.dp
private const val HINT_DELAY_MILLIS = 700L
private const val HINT_HOLD_MILLIS = 600L
private const val HINT_GAP_MILLIS = 200L

private fun animationsOn(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

/**
 * Whether a screen's swipe hint should still play: on every visit until the user has swiped on
 * that screen once, which shows they know. [screen] keeps each screen apart. ("v2": the earlier
 * rule stopped after three plays, which tab switching used up in minutes; this starts afresh.)
 */
object SwipeHint {
    private const val PREFS = "swipe_hints_v2"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun shouldShow(context: Context, screen: String): Boolean = !prefs(context).getBoolean(screen, false)

    /** Kept for callers; playing the hint no longer counts toward anything. */
    @Suppress("UNUSED_PARAMETER")
    fun markShown(context: Context, screen: String) = Unit

    fun markLearned(context: Context, screen: String) {
        prefs(context).edit().putBoolean(screen, true).apply()
    }
}
