package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.dirzaaulia.loottrack.model.SteamBacklogStats
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.steam_backlog_badge
import loottrack.shared.generated.resources.steam_backlog_hours
import loottrack.shared.generated.resources.steam_backlog_next_pick
import loottrack.shared.generated.resources.steam_backlog_title
import loottrack.shared.generated.resources.steam_backlog_total
import loottrack.shared.generated.resources.steam_backlog_unplayed
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SteamBacklogCard(stats: SteamBacklogStats, modifier: Modifier = Modifier) {
    val grad = Brush.horizontalGradient(
        listOf(SavedTokens.steamGradStart, SavedTokens.obsidian850, SavedTokens.steamGradEnd),
    )
    Surface(
        shape = RoundedCornerShape(SavedTokens.cardCorner),
        color = Color.Transparent,
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.neonPinkBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.background(grad).padding(SavedTokens.padding),
            verticalArrangement = Arrangement.spacedBy(SavedTokens.spacing),
        ) {
            BacklogCardHeader()
            BacklogMetricsRow(stats)
            BacklogProgressBar(stats.backlogPercentage)
            stats.randomUnplayedTitle?.let { title ->
                BacklogNextPickBox(title)
            }
        }
    }
}

@Composable
private fun BacklogCardHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing)) {
        Text(
            text = stringResource(Res.string.steam_backlog_badge),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = SavedTokens.neonPinkLight,
        )
        Text(
            text = stringResource(Res.string.steam_backlog_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
private fun BacklogMetricsRow(stats: SteamBacklogStats) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.steam_backlog_total, stats.totalOwned),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(Res.string.steam_backlog_unplayed, stats.unplayedCount, stats.backlogPercentage),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = SavedTokens.neonPink,
        )
        Text(
            text = stringResource(Res.string.steam_backlog_hours, stats.totalHoursPlayed),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BacklogProgressBar(backlogPercentage: Int) {
    val progress = (backlogPercentage.coerceIn(0, MAX_PERCENT)) / MAX_PERCENT_FLOAT
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .height(SavedTokens.progressHeight)
            .clip(RoundedCornerShape(SavedTokens.badgeCorner)),
        color = SavedTokens.neonPink,
        trackColor = SavedTokens.obsidian700,
    )
}

@Composable
private fun BacklogNextPickBox(title: String) {
    Surface(
        shape = RoundedCornerShape(SavedTokens.innerCorner),
        color = SavedTokens.obsidian900,
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.obsidian700),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(SavedTokens.compactSpacing),
            verticalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing),
        ) {
            Text(
                text = stringResource(Res.string.steam_backlog_next_pick),
                style = MaterialTheme.typography.labelSmall,
                color = SavedTokens.cyan,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private const val MAX_PERCENT = 100
private const val MAX_PERCENT_FLOAT = 100f
