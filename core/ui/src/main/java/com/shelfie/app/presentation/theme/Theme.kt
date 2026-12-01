package com.shelfie.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.shelfie.app.presentation.designsystem.FrizzyShapes

/** White page, ink text, one green accent (DESIGN.md). Tertiary is green too: no second accent. */
private val LightColorScheme = lightColorScheme(
    primary = Leaf,
    onPrimary = Color.White,
    primaryContainer = LeafSoft,
    onPrimaryContainer = LeafDeep,
    inversePrimary = LeafLight,
    secondary = InkSub,
    onSecondary = Color.White,
    secondaryContainer = PaperSoft,
    onSecondaryContainer = Ink,
    tertiary = Leaf,
    onTertiary = Color.White,
    tertiaryContainer = LeafSoft,
    onTertiaryContainer = LeafDeep,
    error = Color(0xFFC93C2D),
    onError = Color.White,
    errorContainer = Color(0xFFFBE9E6),
    onErrorContainer = Color(0xFF7A1F15),
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperSoft,
    onSurfaceVariant = InkSub,
    outline = Color(0xFFC9C5BD),
    outlineVariant = Rule,
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = Color(0xFFFAF9F6),
    surfaceContainer = PaperSoft,
    surfaceContainerHigh = Color(0xFFEFECE6),
    surfaceContainerHighest = Color(0xFFE8E4DD),
)

/** Neutral near-black rather than warm espresso, matching the white light theme. */
private val DarkColorScheme = darkColorScheme(
    primary = LeafNight,
    onPrimary = Color(0xFF06240F),
    primaryContainer = LeafNightContainer,
    onPrimaryContainer = Color(0xFFCDEFD9),
    inversePrimary = Leaf,
    secondary = Color(0xFFA7B0AA),
    onSecondary = Color(0xFF1C201E),
    secondaryContainer = Color(0xFF232825),
    onSecondaryContainer = Color(0xFFE6E9E7),
    tertiary = LeafNight,
    onTertiary = Color(0xFF06240F),
    tertiaryContainer = LeafNightContainer,
    onTertiaryContainer = Color(0xFFCDEFD9),
    error = Color(0xFFE5776B),
    onError = Color(0xFF3A0B06),
    errorContainer = Color(0xFF4A1E19),
    onErrorContainer = Color(0xFFFAD9D4),
    background = Night,
    onBackground = Color(0xFFE6E9E7),
    surface = Night,
    onSurface = Color(0xFFE6E9E7),
    surfaceVariant = Color(0xFF232825),
    onSurfaceVariant = Color(0xFFA7B0AA),
    outline = Color(0xFF6B746F),
    outlineVariant = Color(0xFF2C322E),
    inverseSurface = Color(0xFFE6E9E7),
    inverseOnSurface = Ink,
    surfaceTint = Color.Transparent,
    // Each layer a step lighter than the one below it, the page darkest.
    surfaceContainerLowest = Color(0xFF171B19),
    surfaceContainerLow = Color(0xFF1B1F1D),
    surfaceContainer = Color(0xFF1F2421),
    surfaceContainerHigh = Color(0xFF252A27),
    surfaceContainerHighest = Color(0xFF2C322E),
)

/**
 * Radius by role (DESIGN.md): checkboxes and small tiles 8, fields and chips 12, buttons 16,
 * cards 20, sheets 24. Nothing is pill-shaped by default.
 */
private val ShelfieShapes = Shapes(
    extraSmall = FrizzyShapes.S,
    small = FrizzyShapes.M,
    medium = FrizzyShapes.L,
    large = FrizzyShapes.L,
    extraLarge = FrizzyShapes.XL,
)

/**
 * Brand colours always, not the wallpaper's dynamic colours: the app should look like Shelfie
 * on every phone, and the freshness red/honey/green must never clash with a random palette.
 * [darkTheme] comes from the user's theme setting (light by default), see MainActivity.
 */
@Composable
fun ShelfieTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalFreshnessPalette provides if (darkTheme) DarkFreshnessPalette else LightFreshnessPalette,
        LocalChartPalette provides if (darkTheme) DarkChartPalette else LightChartPalette,
        LocalExtendedColors provides if (darkTheme) DarkExtendedColors else LightExtendedColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = ShelfieShapes,
            content = content,
        )
    }
}

private val LocalFreshnessPalette = staticCompositionLocalOf { LightFreshnessPalette }

private val LocalChartPalette = staticCompositionLocalOf { LightChartPalette }

private val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

/** Colours for the rescued / thrown-away statistics chart, matching light/dark mode. */
val MaterialTheme.chartPalette: ChartPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalChartPalette.current

/** Red / amber / green colours for freshness groups, matching the current light/dark mode. */
val MaterialTheme.freshnessPalette: FreshnessPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalFreshnessPalette.current

/** Brand colours outside Material's scheme, such as the evergreen hero surface. */
val MaterialTheme.extendedColors: ShelfieExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendedColors.current
