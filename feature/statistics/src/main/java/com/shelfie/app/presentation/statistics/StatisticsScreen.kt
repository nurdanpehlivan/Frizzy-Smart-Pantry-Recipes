package com.shelfie.app.presentation.statistics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.PantryStatistics
import com.shelfie.app.domain.model.StatisticsPeriod
import com.shelfie.app.domain.model.WasteFreeStreak
import com.shelfie.app.presentation.common.GlassIconButton
import com.shelfie.app.presentation.common.ScreenHeader
import com.shelfie.app.presentation.common.ShelfieCard
import com.shelfie.app.presentation.common.labelRes
import com.shelfie.app.presentation.common.rememberMoneyFormat
import com.shelfie.app.presentation.common.shortDateFormatter
import com.shelfie.app.presentation.designsystem.FrizzyLinkButton
import com.shelfie.app.presentation.designsystem.FrizzySpacing
import com.shelfie.app.presentation.designsystem.FrizzyTabs
import com.shelfie.app.presentation.designsystem.FrizzyTextButton
import com.shelfie.app.presentation.mascot.Frizzy
import com.shelfie.app.presentation.theme.chartPalette
import java.text.NumberFormat

@Composable
fun StatisticsRoute(
    onNavigateUp: (() -> Unit)? = null,
    viewModel: StatisticsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val streak by viewModel.streak.collectAsStateWithLifecycle()
    StatisticsScreen(
        state = state,
        streak = streak,
        onNavigateUp = onNavigateUp,
        onPeriodSelected = viewModel::selectPeriod,
        onAverageValueChange = viewModel::setAverageItemValue,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    state: StatisticsUiState,
    onPeriodSelected: (StatisticsPeriod) -> Unit,
    onAverageValueChange: (Double) -> Unit = {},
    /** Opened from the pantry's streak badge, so there is a way back; `null` hides the arrow. */
    onNavigateUp: (() -> Unit)? = null,
    /** The waste-free streak, shown above the period filter: it doesn't depend on it. */
    streak: WasteFreeStreak.Summary? = null,
) {
    var breakdownName by rememberSaveable { mutableStateOf<String?>(null) }
    val breakdown = ValueBreakdown.entries.firstOrNull { it.name == breakdownName }
    val loaded = state.statistics
    if (breakdown != null && loaded != null) {
        ValueBreakdownSheet(
            kind = breakdown,
            stats = loaded,
            onAverageValueChange = onAverageValueChange,
            onDismiss = { breakdownName = null },
        )
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = FrizzySpacing.ScreenEdge, end = FrizzySpacing.ScreenEdge, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onNavigateUp != null) {
                    GlassIconButton(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.action_navigate_up),
                        onClick = onNavigateUp,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                ScreenHeader(title = stringResource(R.string.stats_title), modifier = Modifier.weight(1f))
            }
            streak?.let { StreakCard(it) }
            // Filters sit in one row above everything they affect.
            FrizzyTabs(
                labels = StatisticsPeriod.entries.map { stringResource(it.labelRes) },
                selectedIndex = StatisticsPeriod.entries.indexOf(state.period),
                onSelect = { onPeriodSelected(StatisticsPeriod.entries[it]) },
            )

            val stats = state.statistics
            if (stats == null) {
                Box(Modifier.fillMaxWidth().padding(48.dp), Alignment.Center) { CircularProgressIndicator() }
                return@Column
            }

            HeroNumber(stats)
            // Nothing marked in this period: no list of zeros, just a way to a period with data.
            if (stats.rescueRate == null) {
                if (state.period != StatisticsPeriod.ALL_TIME) {
                    FrizzyLinkButton(
                        text = stringResource(R.string.stats_see_all_time),
                        onClick = { onPeriodSelected(StatisticsPeriod.ALL_TIME) },
                    )
                }
            } else {
                // The period's numbers as one statement: label left, value right, like a bank's.
                val currency = rememberMoneyFormat(stats.currencyCode)
                val weight = remember { NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 } }
                ShelfieCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        StatRow(stringResource(R.string.stats_tile_rescued), stats.rescuedCount.toString())
                        StatDivider()
                        StatRow(stringResource(R.string.stats_tile_wasted), stats.wastedCount.toString())
                        StatDivider()
                        // Tappable: each opens what the amount is made of.
                        StatRow(
                            stringResource(R.string.stats_tile_savings),
                            currency.format(stats.estimatedSavings),
                            detail = stringResource(R.string.stats_savings_rescued, stats.savedCount),
                            onClick = { breakdownName = ValueBreakdown.SAVED.name },
                        )
                        StatDivider()
                        StatRow(
                            stringResource(R.string.stats_tile_wasted_value),
                            currency.format(stats.wastedValue),
                            onClick = { breakdownName = ValueBreakdown.WASTED.name },
                        )
                        StatDivider()
                        // What the saved food means beyond money; both are estimates, hence "≈".
                        StatRow(stringResource(R.string.stats_tile_kg), "≈ ${weight.format(stats.savedKg)} kg")
                        StatDivider()
                        StatRow(stringResource(R.string.stats_tile_co2), "≈ ${weight.format(stats.co2AvoidedKg)} kg")
                        StatDivider()
                        StatRow(stringResource(R.string.stats_tile_cooked), stats.cookedRecipeCount.toString())
                    }
                }
            }

            ChartCard(stats)

            if (stats.topWastedCategories.isNotEmpty()) TopWastedCard(stats)

            // How the estimates are made: a quiet link, opened on demand rather than a paragraph.
            var showMethod by rememberSaveable { mutableStateOf(false) }
            FrizzyLinkButton(text = stringResource(R.string.stats_how_calculated), onClick = { showMethod = !showMethod })
            AnimatedVisibility(visible = showMethod) {
                Text(
                    text = stringResource(R.string.stats_footnote) + " " + stringResource(R.string.stats_impact_footnote),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

/**
 * The headline, without a second card or mascot (the streak card above already has Frizzy):
 * the share of food that left the pantry and was eaten, big, with a bar of the same share.
 */
@Composable
private fun HeroNumber(stats: PantryStatistics) {
    val rate = stats.rescueRate
    val chart = MaterialTheme.chartPalette
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
        // "%42" in Turkish, "42%" in English.
        val percent = remember { NumberFormat.getPercentInstance() }
        if (rate != null) {
            Text(
                text = percent.format(rate),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(if (rate == null) R.string.stats_hero_empty else R.string.stats_hero_caption),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (rate != null) {
            Spacer(modifier = Modifier.height(10.dp))
            // Eaten and thrown away side by side; decorative, the number says it.
            Row(
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).clearAndSetSemantics { },
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (rate > 0f) Box(Modifier.weight(rate).fillMaxHeight().background(chart.rescued))
                if (rate < 1f) Box(Modifier.weight(1f - rate).fillMaxHeight().background(chart.wasted))
            }
        }
    }
}

/**
 * One line of the statement: a short label, and under it an optional [detail] in small grey,
 * so no label wraps. With [onClick], a chevron says it opens the breakdown.
 */
@Composable
private fun StatRow(label: String, value: String, detail: String? = null, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 52.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = label.replaceFirstChar { it.titlecase() }, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(text = value, style = MaterialTheme.typography.titleMedium)
        if (onClick != null) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = stringResource(R.string.stats_breakdown_open),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp).size(20.dp),
            )
        }
    }
}

@Composable
private fun StatDivider() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

/** Weekly chart with a table view of the same numbers for anyone who'd rather read them. */
@Composable
private fun ChartCard(stats: PantryStatistics) {
    var showTable by rememberSaveable { mutableStateOf(false) }
    val formatter = remember { shortDateFormatter() }
    ShelfieCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.stats_chart_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                FrizzyTextButton(onClick = { showTable = !showTable }) {
                    Text(stringResource(if (showTable) R.string.stats_show_chart else R.string.stats_show_table))
                }
            }
            Column(modifier = Modifier.padding(end = 8.dp)) {
                if (showTable) {
                    Row {
                        TableCell(stringResource(R.string.stats_table_week), Modifier.weight(1.4f), header = true)
                        TableCell(stringResource(R.string.stats_legend_rescued), Modifier.weight(1f), header = true)
                        TableCell(stringResource(R.string.stats_legend_wasted), Modifier.weight(1f), header = true)
                    }
                    stats.weekly.asReversed().forEach { week ->
                        Row {
                            TableCell(week.weekStart.format(formatter), Modifier.weight(1.4f))
                            TableCell(week.rescued.toString(), Modifier.weight(1f))
                            TableCell(week.wasted.toString(), Modifier.weight(1f))
                        }
                    }
                } else {
                    WeeklyChart(weeks = stats.weekly)
                }
            }
        }
    }
}

/** Most-wasted categories as bars relative to the worst one, so the ranking reads at a glance. */
@Composable
private fun TopWastedCard(stats: PantryStatistics) {
    val barColor = MaterialTheme.chartPalette.wasted
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val max = stats.topWastedCategories.maxOf { it.second }.coerceAtLeast(1)
    ShelfieCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = stringResource(R.string.stats_top_wasted), style = MaterialTheme.typography.titleMedium)
            stats.topWastedCategories.forEach { (category, count) ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(category.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = pluralStringResource(R.plurals.stats_items, count, count),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(trackColor, CircleShape),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(count.toFloat() / max)
                                .height(6.dp)
                                .background(barColor, CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(text: String, modifier: Modifier, header: Boolean = false) {
    Text(
        text = text,
        style = if (header) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium,
        color = if (header) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(vertical = 6.dp),
    )
}

private val StatisticsPeriod.labelRes: Int
    get() = when (this) {
        StatisticsPeriod.WEEK -> R.string.stats_period_week
        StatisticsPeriod.MONTH -> R.string.stats_period_month
        StatisticsPeriod.ALL_TIME -> R.string.stats_period_all
    }
