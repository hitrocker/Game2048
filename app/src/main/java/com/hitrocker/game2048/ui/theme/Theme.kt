package com.hitrocker.game2048.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Orange40,
    background = Beige90,
    surface = Beige90,
    onBackground = Brown40,
    onSurface = Brown40,
    // Cards, sheets, dialogs and the selected segment use these roles; keep them in the beige
    // family instead of Material's default lavender.
    surfaceVariant = LightCard,
    onSurfaceVariant = Brown40,
    secondaryContainer = Color(0xFFE3D3C1),
    onSecondaryContainer = Color(0xFF3D352E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F3EA),
    surfaceContainer = Color(0xFFF3EEE4),
    surfaceContainerHigh = Color(0xFFF1EADF),
    surfaceContainerHighest = LightCard,
    outline = Color(0xFF9C8F82),
    outlineVariant = LightEmptyCell
)

private val DarkColors = darkColorScheme(
    primary = Orange80,
    onPrimary = Color(0xFF3D2200),
    background = DarkBackground,
    surface = DarkBackground,
    onBackground = DarkTextMuted,
    onSurface = DarkTextStrong,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextMuted,
    secondaryContainer = DarkEmptyCell,
    onSecondaryContainer = DarkTextStrong,
    // Sheets, dialogs and menus use the container roles; keep them in the warm brown family instead
    // of Material's default purple-tinted greys.
    surfaceContainerLowest = Color(0xFF1A1612),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF2A241E),
    surfaceContainerHigh = DarkCard,
    surfaceContainerHighest = Color(0xFF39322A),
    outline = Color(0xFF8A7F74),
    outlineVariant = DarkEmptyCell
)

/** How the app picks light or dark: follow the device, or force one. */
enum class ThemeMode(val storedName: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromStored(name: String?): ThemeMode = entries.firstOrNull { it.storedName == name } ?: SYSTEM
    }
}

/**
 * The game's own colors (board, cards, text, tiles) for the active theme. Material's color scheme
 * covers standard components; these cover the 2048-specific chrome that Material has no role for.
 */
@Immutable
data class GameColors(
    val isDark: Boolean,
    val highContrastTiles: Boolean,
    val board: Color,
    val emptyCell: Color,
    val card: Color,
    val textStrong: Color,
    val textMuted: Color
)

private fun lightGameColors(highContrast: Boolean) = GameColors(
    isDark = false,
    highContrastTiles = highContrast,
    board = LightBoard,
    emptyCell = LightEmptyCell,
    card = LightCard,
    textStrong = LightTextStrong,
    textMuted = Brown40
)

private fun darkGameColors(highContrast: Boolean) = GameColors(
    isDark = true,
    highContrastTiles = highContrast,
    board = DarkBoard,
    emptyCell = DarkEmptyCell,
    card = DarkCard,
    textStrong = DarkTextStrong,
    textMuted = DarkTextMuted
)

val LocalGameColors = staticCompositionLocalOf { lightGameColors(highContrast = false) }

/**
 * The player's appearance choices plus the callbacks that change them, provided app-wide so the
 * settings sheet can show and edit them without threading them through every screen.
 */
@Immutable
data class AppearanceSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val highContrastTiles: Boolean = false,
    val onThemeModeChange: (ThemeMode) -> Unit = {},
    val onHighContrastTilesChange: (Boolean) -> Unit = {}
)

val LocalAppearanceSettings = staticCompositionLocalOf { AppearanceSettings() }

/** Shorthand for the active [GameColors]. */
object GameTheme {
    val colors: GameColors
        @Composable @ReadOnlyComposable get() = LocalGameColors.current
}

// Theme-aware names for the board chrome, kept from the original single-theme palette so every
// screen picks up dark mode without renaming its colors.
val BoardBackground: Color @Composable @ReadOnlyComposable get() = LocalGameColors.current.board
val EmptyCell: Color @Composable @ReadOnlyComposable get() = LocalGameColors.current.emptyCell
val ScoreBoxBackground: Color @Composable @ReadOnlyComposable get() = LocalGameColors.current.card
val TileTextDark: Color @Composable @ReadOnlyComposable get() = LocalGameColors.current.textStrong

/**
 * App-wide Material 3 theme. Light keeps the classic beige 2048 look; dark swaps the chrome to warm
 * browns while the tiles keep their colors. [appearance] decides light/dark and the tile palette.
 */
@Composable
fun Game2048Theme(
    appearance: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit
) {
    val dark = when (appearance.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val gameColors = if (dark) {
        darkGameColors(appearance.highContrastTiles)
    } else {
        lightGameColors(appearance.highContrastTiles)
    }
    CompositionLocalProvider(
        LocalGameColors provides gameColors,
        LocalAppearanceSettings provides appearance
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = Typography,
            content = content
        )
    }
}
