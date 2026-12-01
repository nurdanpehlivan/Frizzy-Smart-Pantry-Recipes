package com.shelfie.app.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.shelfie.app.domain.model.FreshnessStatus

// region Brand: white kitchen, one green. See DESIGN.md.
//
// White surfaces, near-black ink and Frizzy green as the only accent. Red and amber mean
// "use it soon" and nothing else; chart colours have their own colour-blind-safe pair. There is
// no cream page and no orange cooking accent any more.

val Leaf = Color(0xFF1F8A48)
val LeafDeep = Color(0xFF145A30)
val LeafLight = Color(0xFF5BD48A)
val LeafSoft = Color(0xFFE8F5EC)
val Paper = Color(0xFFFFFFFF)
val PaperSoft = Color(0xFFF5F3EF)
val Ink = Color(0xFF1F2421)
val InkSub = Color(0xFF4E5651)
val Rule = Color(0xFFECE9E3)
val Night = Color(0xFF121614)

// Dark theme: one calm green instead of neon, on a green-tinted charcoal; layers get lighter as
// they rise, so cards sit above the page rather than sinking into it.
val LeafNight = Color(0xFF57B97F)
val LeafNightContainer = Color(0xFF1D4A30)

/** The scan action, flat green in both themes. Kept as a brush so callers need no change. */
val ScanGradient = Brush.linearGradient(listOf(Leaf, Leaf))

/** White on [Leaf] reaches 4.6:1. */
val OnScanGradient = Color.White

// endregion

/** Colours of one freshness group: [accent] for dots/bars, [container]/[onContainer] for tags. */
@Immutable
data class StatusColors(val accent: Color, val container: Color, val onContainer: Color)

/**
 * Fixed red / honey / green palette for freshness groups. It deliberately ignores dynamic colour
 * so "critical" always reads as red, whatever the wallpaper.
 */
@Immutable
data class FreshnessPalette(
    val critical: StatusColors,
    val warning: StatusColors,
    val fresh: StatusColors,
) {
    fun forStatus(status: FreshnessStatus): StatusColors = when (status) {
        FreshnessStatus.CRITICAL -> critical
        FreshnessStatus.WARNING -> warning
        FreshnessStatus.FRESH -> fresh
    }
}

val LightFreshnessPalette = FreshnessPalette(
    critical = StatusColors(Color(0xFFC93C2D), Color(0xFFFBE9E6), Color(0xFF7A1F15)),
    warning = StatusColors(Color(0xFFE3A21A), Color(0xFFFDF3DC), Color(0xFF6B4708)),
    fresh = StatusColors(Leaf, LeafSoft, LeafDeep),
)

val DarkFreshnessPalette = FreshnessPalette(
    critical = StatusColors(Color(0xFFE5776B), Color(0xFF3A1D1A), Color(0xFFF4B4AC)),
    warning = StatusColors(Color(0xFFE0B24A), Color(0xFF3A2F14), Color(0xFFF2D58F)),
    fresh = StatusColors(LeafNight, Color(0xFF173523), Color(0xFFBFE8CF)),
)

/**
 * Two-series chart colours (rescued vs thrown away). Teal/orange instead of the freshness
 * green/red because red-green pairs are indistinguishable for deutan/protan colour vision.
 */
@Immutable
data class ChartPalette(val rescued: Color, val wasted: Color)

// Eaten in the brand green, waste in orange: unlike green and red, the pair stays apart for
// colour-blind eyes, and red keeps its one meaning (urgent) in the pantry.
val LightChartPalette = ChartPalette(rescued = Leaf, wasted = Color(0xFFEA580C))

val DarkChartPalette = ChartPalette(rescued = LeafNight, wasted = Color(0xFFF0904A))

/**
 * Colours Material's scheme has no slot for.
 *
 * - [hero]/[onHero]: the soft leaf-tinted highlight, used once per screen at most (recipe
 *   header, statistics headline, Premium) through [HighlightCard]; [heroTile] sits on it and
 *   [heroBorder] outlines it. Light on purpose: the app has no solid dark-green blocks.
 * - [glassTop]/[glassBottom]/[glassBorder]: the card surface. In light mode a white card with a
 *   warm hairline on the cream page; in dark mode a faint sheen over the espresso background.
 * - [glow]: transparent: the design uses no coloured shadows (DESIGN.md), kept for callers.
 */
@Immutable
data class ShelfieExtendedColors(
    val hero: Color,
    val onHero: Color,
    val onHeroVariant: Color,
    val heroTile: Color,
    val heroBorder: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val glassBorder: Color,
    val glow: Color,
    val navBar: Color,
)

val LightExtendedColors = ShelfieExtendedColors(
    hero = LeafSoft,
    onHero = LeafDeep,
    onHeroVariant = Color(0xFF2F5E41),
    heroTile = Paper,
    heroBorder = Color.Transparent,
    glassTop = Paper,
    glassBottom = Paper,
    glassBorder = Rule,
    glow = Color.Transparent,
    navBar = Paper,
)

val DarkExtendedColors = ShelfieExtendedColors(
    hero = Color(0xFF182A20),
    onHero = Color(0xFFD6F0E0),
    onHeroVariant = Color(0xFFA3C9B2),
    heroTile = Color(0xFF1F2421),
    heroBorder = Color.Transparent,
    glassTop = Color(0xFF171B19),
    glassBottom = Color(0xFF171B19),
    glassBorder = Color(0xFF2C322E),
    glow = Color.Transparent,
    navBar = Color(0xFF161A18),
)
