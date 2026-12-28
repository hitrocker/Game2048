package com.hitrocker.game2048.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hitrocker.game2048.R
import com.hitrocker.game2048.data.SizeStats
import com.hitrocker.game2048.ui.components.tileBackgroundColor
import com.hitrocker.game2048.ui.components.tileTextColor
import com.hitrocker.game2048.ui.theme.GameTheme
import com.hitrocker.game2048.viewmodel.HomeViewModel
import java.text.NumberFormat
import kotlin.math.roundToInt

/**
 * Lifetime statistics: a summary across every size, then one card per size the player has
 * finished at least one game on. Numbers come from [HomeViewModel.stats].
 */
@Composable
fun StatsScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.stats.collectAsState()
    val played = stats.filter { it.gamesPlayed > 0 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_label),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.stats_label),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.stats_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (played.isEmpty()) {
            EmptyStats()
            return@Column
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            // With a single size the totals would just repeat its card.
            if (played.size > 1) item { SummaryCard(played) }
            items(played, key = { it.size.label }) { SizeCard(it) }
        }
    }
}

/** Totals across every size: games, wins, win rate and the best tile ever made. */
@Composable
private fun SummaryCard(stats: List<SizeStats>) {
    val games = stats.sumOf { it.gamesPlayed }
    val wins = stats.sumOf { it.gamesWon }
    val bestTile = stats.maxOf { it.bestTile }
    StatsCard(title = stringResource(R.string.stats_all_sizes)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            StatValue(stringResource(R.string.stats_games), formatNumber(games), Modifier.weight(1f))
            StatValue(stringResource(R.string.stats_wins), formatNumber(wins), Modifier.weight(1f))
            StatValue(
                stringResource(R.string.stats_win_rate),
                formatPercent(if (games == 0) 0f else wins.toFloat() / games),
                Modifier.weight(1f)
            )
            BestTile(bestTile, Modifier.weight(1f))
        }
    }
}

/** One board size: games, wins, win rate, then average and best score with the best tile. */
@Composable
private fun SizeCard(stats: SizeStats) {
    StatsCard(title = stats.size.label) {
        Row(modifier = Modifier.fillMaxWidth()) {
            StatValue(stringResource(R.string.stats_games), formatNumber(stats.gamesPlayed), Modifier.weight(1f))
            StatValue(stringResource(R.string.stats_wins), formatNumber(stats.gamesWon), Modifier.weight(1f))
            StatValue(stringResource(R.string.stats_win_rate), formatPercent(stats.winRate), Modifier.weight(1f))
            BestTile(stats.bestTile, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            StatValue(stringResource(R.string.stats_average), formatNumber(stats.averageScore), Modifier.weight(1f))
            StatValue(stringResource(R.string.stats_best_score), formatNumber(stats.bestScore), Modifier.weight(1f))
            Spacer(Modifier.weight(2f))
        }
    }
}

@Composable
private fun StatsCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GameTheme.colors.card)
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = GameTheme.colors.textStrong
        )
        Spacer(Modifier.height(12.dp))
        content()
    }
}

/** A label over a number, read by screen readers as one item ("Games, 12"). */
@Composable
private fun StatValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = GameTheme.colors.textMuted
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = GameTheme.colors.textStrong
        )
    }
}

/** The best tile, drawn as a small tile in its own colors so it reads at a glance. */
@Composable
private fun BestTile(value: Int, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.stats_best_tile)
    Column(modifier = modifier.clearAndSetSemantics { contentDescription = "$label, $value" }) {
        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = GameTheme.colors.textMuted
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(tileBackgroundColor(value)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value.toString(),
                fontSize = if (value >= 1000) 13.sp else 16.sp,
                fontWeight = FontWeight.Black,
                color = tileTextColor(value),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EmptyStats() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.BarChart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f),
            modifier = Modifier
                .size(56.dp)
                .padding(bottom = 12.dp)
        )
        Text(
            text = stringResource(R.string.stats_empty),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun formatNumber(value: Int): String = NumberFormat.getIntegerInstance().format(value)

private fun formatPercent(fraction: Float): String = "${(fraction * 100).roundToInt()}%"
