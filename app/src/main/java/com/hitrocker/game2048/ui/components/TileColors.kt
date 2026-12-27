package com.hitrocker.game2048.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.hitrocker.game2048.ui.theme.ContrastTextBrown
import com.hitrocker.game2048.ui.theme.ContrastTextGold
import com.hitrocker.game2048.ui.theme.ContrastTextOrange
import com.hitrocker.game2048.ui.theme.ContrastTile1024
import com.hitrocker.game2048.ui.theme.ContrastTile2048
import com.hitrocker.game2048.ui.theme.ContrastTile32
import com.hitrocker.game2048.ui.theme.ContrastTile512
import com.hitrocker.game2048.ui.theme.ContrastTile64
import com.hitrocker.game2048.ui.theme.LocalGameColors
import com.hitrocker.game2048.ui.theme.Tile1024
import com.hitrocker.game2048.ui.theme.Tile128
import com.hitrocker.game2048.ui.theme.Tile16
import com.hitrocker.game2048.ui.theme.Tile2
import com.hitrocker.game2048.ui.theme.Tile2048
import com.hitrocker.game2048.ui.theme.Tile256
import com.hitrocker.game2048.ui.theme.Tile32
import com.hitrocker.game2048.ui.theme.Tile4
import com.hitrocker.game2048.ui.theme.Tile512
import com.hitrocker.game2048.ui.theme.Tile64
import com.hitrocker.game2048.ui.theme.Tile8
import com.hitrocker.game2048.ui.theme.TileNumberDark
import com.hitrocker.game2048.ui.theme.TileSuper
import com.hitrocker.game2048.ui.theme.TileTextLight

/**
 * Background color for a tile of [value] in the active palette: the classic 2048 colors, or the
 * high-contrast set (deeper reds and golds so every number can be read) when the player turns it on.
 */
@Composable
@ReadOnlyComposable
fun tileBackgroundColor(value: Int): Color =
    tileBackgroundColor(value, LocalGameColors.current.highContrastTiles)

/** Non-Compose form of [tileBackgroundColor], also used to draw the share image. */
fun tileBackgroundColor(value: Int, highContrast: Boolean): Color = when (value) {
    2 -> Tile2
    4 -> Tile4
    8 -> Tile8
    16 -> Tile16
    32 -> if (highContrast) ContrastTile32 else Tile32
    64 -> if (highContrast) ContrastTile64 else Tile64
    128 -> Tile128
    256 -> Tile256
    512 -> if (highContrast) ContrastTile512 else Tile512
    1024 -> if (highContrast) ContrastTile1024 else Tile1024
    2048 -> if (highContrast) ContrastTile2048 else Tile2048
    else -> TileSuper // Any value beyond 2048, reached by continuing to play after winning.
}

/**
 * Number color for a tile of [value]. Classic: dark on 2 and 4, light on everything else. High
 * contrast: dark on every light tile (including the yellows), white only on the deep ones.
 */
@Composable
@ReadOnlyComposable
fun tileTextColor(value: Int): Color =
    tileTextColor(value, LocalGameColors.current.highContrastTiles)

/** Non-Compose form of [tileTextColor], also used to draw the share image. */
fun tileTextColor(value: Int, highContrast: Boolean): Color {
    if (!highContrast) {
        return if (value <= 4) TileNumberDark else TileTextLight
    }
    return when (value) {
        2, 4 -> ContrastTextBrown
        8, 16 -> ContrastTextOrange
        128, 256, 512, 1024 -> ContrastTextGold
        else -> Color.White // 32, 64, 2048 and beyond
    }
}

/**
 * Font size for a tile's number, scaled to the actual [cellSize] so the text fits on small cells
 * (6x6 / 5x7 boards) and stays proportional on large ones. Longer numbers get a smaller fraction
 * of the cell so values like 8192 still fit.
 */
fun tileFontSize(value: Int, cellSize: Dp): TextUnit {
    val fraction = when (value.toString().length) {
        1, 2 -> 0.42f
        3 -> 0.34f
        4 -> 0.28f
        else -> 0.22f
    }
    return (cellSize.value * fraction).sp
}
