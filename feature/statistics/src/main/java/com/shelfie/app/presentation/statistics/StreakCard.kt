package com.shelfie.app.presentation.statistics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.WasteFreeStreak
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.mascot.Frizzy
import com.shelfie.app.presentation.mascot.FrizzyMood
import com.shelfie.app.presentation.mascot.SproutMark
import com.shelfie.app.presentation.theme.chartPalette
import java.time.LocalDate
import java.time.format.TextStyle

/**
 * The streak on top of the statistics: the days in a row without throwing food away, the best
 * run so far, and this week as seven marks (eaten-only days ticked, thrown-away days crossed).
 */
@Composable
internal fun StreakCard(streak: WasteFreeStreak.Summary, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = FrizzyShapes.L,
        color = scheme.tertiaryContainer,
        contentColor = scheme.onTertiaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Frizzy(mood = FrizzyMood.HAPPY, size = 76.dp, sprout = streak.sproutStage)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(text = streak.current.toString(), style = MaterialTheme.typography.displaySmall)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pluralStringResource(R.plurals.stats_streak_unit, streak.current),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }
                    Text(text = stringResource(R.string.stats_streak_body), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = if (streak.current > 0 && streak.current >= streak.best) {
                            stringResource(R.string.stats_streak_best_now)
                        } else {
                            pluralStringResource(R.plurals.stats_streak_best, streak.best, streak.best)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.tertiary,
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val today = LocalDate.now()
                streak.week.forEach { (day, mark) ->
                    DayMark(day = day, mark = mark, isToday = day == today, modifier = Modifier.weight(1f))
                }
            }
            SproutTrack(stage = streak.sproutStage, daysToNext = streak.daysToNextSproutStage)
        }
    }
}

@Composable
private fun DayMark(day: LocalDate, mark: WasteFreeStreak.Day, isToday: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val locale = LocalConfiguration.current.locales[0]
    val dayName = day.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
    val description = when (mark) {
        WasteFreeStreak.Day.CLEAN -> stringResource(R.string.stats_day_clean, dayName)
        WasteFreeStreak.Day.WASTED -> stringResource(R.string.stats_day_wasted, dayName)
        WasteFreeStreak.Day.FUTURE, WasteFreeStreak.Day.BEFORE_START -> dayName
    }
    // A short bar per day, like a week strip: green eaten-only, red something thrown away,
    // grey still to come. The day name under it; today in bold.
    val color = when (mark) {
        WasteFreeStreak.Day.CLEAN -> MaterialTheme.chartPalette.rescued
        WasteFreeStreak.Day.WASTED -> MaterialTheme.chartPalette.wasted
        WasteFreeStreak.Day.FUTURE, WasteFreeStreak.Day.BEFORE_START -> scheme.onTertiaryContainer.copy(alpha = 0.15f)
    }
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(color, FrizzyShapes.XS),
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isToday) FontWeight.Bold else null,
            color = if (isToday) scheme.onTertiaryContainer else scheme.onTertiaryContainer.copy(alpha = 0.7f),
        )
    }
}

/** Day of an unbroken streak on which each sprout stage is reached (see WasteFreeStreak). */
private val SproutStageDays = listOf(1, 7, 14, 30)

private val SproutStageNames = listOf(
    R.string.stats_sprout_stage_1,
    R.string.stats_sprout_stage_2,
    R.string.stats_sprout_stage_3,
    R.string.stats_sprout_stage_4,
)

/**
 * The four stages of Frizzy's sprout as a track: stages reached in green, the rest grey, and
 * one line on what comes next. It answers "where is this going", the week row "how is this week".
 */
@Composable
private fun SproutTrack(stage: Int, daysToNext: Int?, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            SproutStageNames.forEachIndexed { index, nameRes ->
                val number = index + 1
                val reached = number <= stage
                val name = stringResource(nameRes)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clearAndSetSemantics { contentDescription = name },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Just the sprout: greyed until reached, the current stage's name in bold.
                    SproutMark(stage = number, size = 32.dp, reached = reached)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (number == stage) FontWeight.Bold else FontWeight.Medium,
                        color = if (reached) scheme.onTertiaryContainer else scheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Text(
                        text = pluralStringResource(R.plurals.stats_sprout_stage_day, SproutStageDays[index], SproutStageDays[index]),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }
        // One short line on what comes next; the rule (waste sets it back) opens on a tap, since
        // it only needs reading once.
        var showRule by rememberSaveable { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = stringResource(R.string.stats_sprout_rule)) { showRule = !showRule },
        ) {
            Text(
                text = if (daysToNext != null && stage < SproutStageNames.size) {
                    pluralStringResource(R.plurals.stats_sprout_next_short, daysToNext, daysToNext, stringResource(SproutStageNames[stage]))
                } else {
                    stringResource(R.string.stats_sprout_full)
                },
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onTertiaryContainer,
            )
            AnimatedVisibility(visible = showRule) {
                Text(
                    text = stringResource(R.string.stats_sprout_rule),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
