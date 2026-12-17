package com.dirzaaulia.loottrack.ui.giveaways

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dirzaaulia.loottrack.theme.EmeraldAccent
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.giveaways_active_count
import loottrack.shared.generated.resources.giveaways_empty
import loottrack.shared.generated.resources.giveaways_error
import loottrack.shared.generated.resources.giveaways_title
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GiveawaysHeader(
    state: GiveawaysUiState,
    onAction: (GiveawaysUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.itemSpacing)) {
        GiveawaysTitleRow(activeCount = state.giveaways.size)
        GiveawaysValueCard(state = state, onAction = onAction)
        GiveawayFilterBar(
            selected = state.selectedFilter,
            onSelect = { onAction(GiveawaysUiAction.SelectFilter(it)) },
        )
        if (state.isLoading && state.giveaways.isNotEmpty()) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        if (state.refreshFailed) {
            GiveawaysErrorCard(onRetry = { onAction(GiveawaysUiAction.Refresh) })
        } else if (!state.isLoading && state.filteredGiveaways.isEmpty()) {
            Text(stringResource(Res.string.giveaways_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun GiveawaysErrorCard(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(GiveawaysTokens.cardCorner),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
        border = BorderStroke(GiveawaysTokens.borderWidth, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(GiveawaysTokens.contentPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = GiveawaysTokens.itemSpacing)) {
                Text(
                    text = stringResource(Res.string.giveaways_error),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            FilledTonalButton(
                onClick = onRetry,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text(
                    text = "Retry",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun GiveawaysTitleRow(activeCount: Int) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(GiveawaysTokens.dotSize).background(GiveawaysTokens.neonPink, CircleShape))
            Text(
                text = stringResource(Res.string.giveaways_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        ActiveGiveawaysBadge(activeCount = activeCount)
    }
}

@Composable
private fun ActiveGiveawaysBadge(activeCount: Int) {
    Surface(
        shape = CircleShape,
        color = GiveawaysTokens.emeraldBadgeBg,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.emeraldBadgeBorder),
    ) {
        val pad = Modifier.padding(
            horizontal = GiveawaysTokens.badgeHorizontal,
            vertical = GiveawaysTokens.badgeVertical,
        )
        Row(pad, Arrangement.spacedBy(GiveawaysTokens.tightSpacing), Alignment.CenterVertically) {
            Box(Modifier.size(GiveawaysTokens.smallDotSize).background(EmeraldAccent, CircleShape))
            val label = pluralStringResource(Res.plurals.giveaways_active_count, activeCount, activeCount)
            Text(
                text = label,
                color = EmeraldAccent,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun GiveawaysValueCard(state: GiveawaysUiState, onAction: (GiveawaysUiAction) -> Unit) {
    Surface(
        shape = RoundedCornerShape(GiveawaysTokens.cardCorner),
        color = GiveawaysTokens.obsidian800,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian700),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(GiveawaysTokens.contentPadding),
            verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.itemSpacing),
        ) {
            GiveawaysValueSummary(worth = formatUsdAmount(state.availableWorthUsd))
            HorizontalDivider(color = GiveawaysTokens.obsidian700)
            GiveawaysValueFooter(isLoading = state.isLoading, onAction = onAction)
        }
    }
}
