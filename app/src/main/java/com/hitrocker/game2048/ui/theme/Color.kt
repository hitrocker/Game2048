package com.hitrocker.game2048.ui.theme

import androidx.compose.ui.graphics.Color

// ---- Material 3 seed colors (used for buttons, score cards, app chrome) ----
val Orange40 = Color(0xFFB36A1E)
val Orange80 = Color(0xFFFFB870)
val Beige90 = Color(0xFFFAF8EF)
val Brown40 = Color(0xFF7A6A58)
val DarkBackground = Color(0xFF1F1B17)
val DarkSurface = Color(0xFF26211C)

// ---- Board chrome, light theme (classic flat 2048: opaque tan frame and wells) ----
// The names used across the UI (BoardBackground, EmptyCell, ScoreBoxBackground, TileTextDark) are
// theme-aware getters in Theme.kt; these are their light-theme values.
val LightBoard = Color(0xFFBBADA0)      // classic tan board frame
val LightEmptyCell = Color(0xFFCDC1B4)  // lighter tan empty-cell wells
val LightCard = Color(0xFFEEE4DA)       // light cream score cards
val LightTextStrong = Color(0xFF776E65) // headings and numbers on light surfaces

// ---- Dark theme chrome ----
val DarkBoard = Color(0xFF3A322A)
val DarkEmptyCell = Color(0xFF4A4037)
val DarkCard = Color(0xFF2E2822)
val DarkTextStrong = Color(0xFFF2ECE4)
val DarkTextMuted = Color(0xFFC9BFB4)
val ClassicPillBackground = Color(0xFFBBADA0) // tan "CLASSIC" badge behind the title
val PlayAccent = Color(0xFFF66B4E) // bright orange play button on the home picker
val DangerRed = Color(0xFFD32F2F) // destructive actions (delete account, inline errors)

// ---- Classic 2048 tile palette, one color per value ----
val Tile2 = Color(0xFFEEE4DA)
val Tile4 = Color(0xFFEDE0C8)
val Tile8 = Color(0xFFF2B179)
val Tile16 = Color(0xFFF59563)
val Tile32 = Color(0xFFF67C5F)
val Tile64 = Color(0xFFF65E3B)
val Tile128 = Color(0xFFEDCF72)
val Tile256 = Color(0xFFEDCC61)
val Tile512 = Color(0xFFEDC850)
val Tile1024 = Color(0xFFEDC53F)
val Tile2048 = Color(0xFFEDC22E)
val TileSuper = Color(0xFF3C3A32) // Fallback for any value beyond 2048.

val TileNumberDark = Color(0xFF776E65) // Used on the lightest tiles (2, 4) for contrast.
val TileTextLight = Color(0xFFF9F6F2) // Used on every darker, higher-value tile.

// ---- High-contrast tile palette: dark numbers on light tiles, white only on deep ones ----
val ContrastTile32 = Color(0xFFD9482A)
val ContrastTile64 = Color(0xFFB8371A)
val ContrastTile512 = Color(0xFFE5B935)
val ContrastTile1024 = Color(0xFFD4A520)
val ContrastTile2048 = Color(0xFF8A6508)
val ContrastTextBrown = Color(0xFF3D352E)  // on 2 and 4
val ContrastTextOrange = Color(0xFF3D2A14) // on 8 and 16
val ContrastTextGold = Color(0xFF3D3313)   // on the yellow tiles
