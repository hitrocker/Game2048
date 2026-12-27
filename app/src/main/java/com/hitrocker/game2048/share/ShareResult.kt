package com.hitrocker.game2048.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.hitrocker.game2048.R
import com.hitrocker.game2048.game.Tile
import com.hitrocker.game2048.ui.components.tileBackgroundColor
import com.hitrocker.game2048.ui.components.tileTextColor
import com.hitrocker.game2048.ui.theme.Beige90
import com.hitrocker.game2048.ui.theme.LightBoard
import com.hitrocker.game2048.ui.theme.LightCard
import com.hitrocker.game2048.ui.theme.LightEmptyCell
import com.hitrocker.game2048.ui.theme.LightTextStrong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.NumberFormat

/** What a share card shows: the final board plus the numbers that matter. */
data class ShareResult(
    val tiles: List<Tile>,
    val rows: Int,
    val cols: Int,
    val score: Int,
    val moves: Int,
    val won: Boolean
) {
    val bestTile: Int get() = tiles.maxOfOrNull { it.value } ?: 0
    val sizeLabel: String get() = "$cols×$rows"
}

private const val PLAY_STORE_URL =
    "https://play.google.com/store/apps/details?id=com.hitrocker.game2048"

/**
 * Opens the system share sheet with an image of the board and a one-line brag with the Play Store
 * link. If the image can't be made, it still shares the text, so the button never does nothing.
 */
suspend fun shareResult(context: Context, result: ShareResult, highContrastTiles: Boolean) {
    val score = NumberFormat.getIntegerInstance().format(result.score)
    val text = context.getString(
        R.string.share_text, score, result.sizeLabel, result.bestTile, PLAY_STORE_URL
    )

    val imageUri: Uri? = try {
        withContext(Dispatchers.IO) {
            val bitmap = drawShareCard(context, result, highContrastTiles)
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            // Always the same file, so old cards never pile up in the cache.
            val file = File(dir, "2048-result.png")
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        null
    }

    val send = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, text)
        if (imageUri != null) {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            // ClipData lets the share sheet show the image preview and passes the read grant on.
            clipData = ClipData.newRawUri(null, imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            type = "text/plain"
        }
    }
    val chooser = Intent.createChooser(send, context.getString(R.string.share_chooser_title))
    if (context !is android.app.Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(chooser)
}

/**
 * Draws the share card: title and score at the top, the final board in the middle, and a short
 * "can you beat it" line at the bottom. Always the light palette, so the card looks the same
 * wherever it's posted, with the player's high-contrast choice kept for the tiles.
 */
private fun drawShareCard(context: Context, result: ShareResult, highContrast: Boolean): Bitmap {
    val width = 1080
    val pad = 72f
    val boardWidth = width - 2 * pad
    val gap = boardWidth * 0.025f
    val cell = (boardWidth - gap * (result.cols + 1)) / result.cols
    val boardHeight = cell * result.rows + gap * (result.rows + 1)
    val headerHeight = 300f
    val footerHeight = 170f
    val height = (pad + headerHeight + boardHeight + footerHeight).toInt()

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Beige90.toArgb())

    val bold = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold }

    // Title.
    text.color = LightTextStrong.toArgb()
    text.textSize = 150f
    text.textAlign = Paint.Align.LEFT
    canvas.drawText(context.getString(R.string.app_name), pad - 6f, pad + 130f, text)

    // Score box, right-aligned with the board.
    val scoreValue = NumberFormat.getIntegerInstance().format(result.score)
    text.textSize = 68f
    val boxWidth = maxOf(300f, text.measureText(scoreValue) + 80f)
    val box = RectF(width - pad - boxWidth, pad, width - pad, pad + 160f)
    fill.color = LightBoard.toArgb()
    canvas.drawRoundRect(box, 18f, 18f, fill)
    text.textAlign = Paint.Align.CENTER
    text.textSize = 34f
    text.color = LightCard.toArgb()
    canvas.drawText(context.getString(R.string.share_card_score), box.centerX(), box.top + 56f, text)
    text.textSize = 68f
    text.color = Color.White.toArgb()
    canvas.drawText(scoreValue, box.centerX(), box.top + 132f, text)

    // Summary line under the title.
    text.textAlign = Paint.Align.LEFT
    text.textSize = 42f
    text.typeface = Typeface.DEFAULT
    text.color = LightTextStrong.copy(alpha = 0.85f).toArgb()
    val headline = context.getString(
        if (result.won) R.string.share_card_won else R.string.share_card_final
    )
    val summary = context.getString(
        R.string.share_card_summary, headline, result.sizeLabel, result.bestTile, result.moves
    )
    fitTextSize(text, summary, boardWidth)
    canvas.drawText(summary, pad, pad + headerHeight - 60f, text)

    // Board.
    val boardTop = pad + headerHeight
    fill.color = LightBoard.toArgb()
    canvas.drawRoundRect(RectF(pad, boardTop, pad + boardWidth, boardTop + boardHeight), 20f, 20f, fill)
    val radius = cell * 0.08f
    fun cellRect(row: Int, col: Int): RectF {
        val left = pad + gap + col * (cell + gap)
        val top = boardTop + gap + row * (cell + gap)
        return RectF(left, top, left + cell, top + cell)
    }
    fill.color = LightEmptyCell.toArgb()
    for (r in 0 until result.rows) for (c in 0 until result.cols) {
        canvas.drawRoundRect(cellRect(r, c), radius, radius, fill)
    }
    text.typeface = bold
    text.textAlign = Paint.Align.CENTER
    for (tile in result.tiles) {
        val rect = cellRect(tile.row, tile.col)
        fill.color = tileBackgroundColor(tile.value, highContrast).toArgb()
        canvas.drawRoundRect(rect, radius, radius, fill)
        text.color = tileTextColor(tile.value, highContrast).toArgb()
        text.textSize = cell * when (tile.value.toString().length) {
            1, 2 -> 0.42f
            3 -> 0.34f
            4 -> 0.28f
            else -> 0.22f
        }
        val baseline = rect.centerY() - (text.descent() + text.ascent()) / 2
        canvas.drawText(tile.value.toString(), rect.centerX(), baseline, text)
    }

    // Footer.
    text.textSize = 44f
    text.color = LightTextStrong.toArgb()
    val footer = context.getString(R.string.share_card_footer)
    fitTextSize(text, footer, boardWidth)
    canvas.drawText(
        footer,
        width / 2f,
        boardTop + boardHeight + footerHeight / 2 + 16f,
        text
    )
    return bitmap
}

/** Shrinks [paint]'s text size until [text] fits in [maxWidth] (long scores, translations). */
private fun fitTextSize(paint: Paint, text: String, maxWidth: Float) {
    val width = paint.measureText(text)
    if (width > maxWidth) paint.textSize *= maxWidth / width
}
