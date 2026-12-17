package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.model.SavedAlert
import com.dirzaaulia.loottrack.model.SteamBacklogStats
import com.dirzaaulia.loottrack.ui.adaptive.ScreenMatrix
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.ui.deals.DealsLayoutTokens
import com.dirzaaulia.loottrack.utils.isWasmPlatform
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.watchlist_empty
import loottrack.shared.generated.resources.watchlist_empty_hint
import org.jetbrains.compose.resources.stringResource

@Composable
fun SavedAlertsWatchlist(
    alerts: List<SavedAlert>,
    formatPrice: (String) -> String,
    onDeleteAlert: (SavedAlert) -> Unit,
    modifier: Modifier = Modifier,
    steamBacklog: SteamBacklogStats = SteamBacklogStats(),
    onConnectSteam: (() -> Unit)? = null,
    onAddAlert: (() -> Unit)? = null,
    onEditAlert: ((SavedAlert) -> Unit)? = null,
) {
    val chunks = remember(alerts) { alerts.chunked(DealCardTokens.LIST_AD_CHUNK_SIZE) }
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = ScreenMatrix.listColumns(maxWidth, maxHeight, isWasmPlatform)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SavedTokens.padding,
                top = SavedTokens.padding,
                end = SavedTokens.padding,
                bottom = DealsLayoutTokens.bottomClearance,
            ),
            horizontalArrangement = Arrangement.spacedBy(SavedTokens.spacing),
            verticalArrangement = Arrangement.spacedBy(SavedTokens.spacing),
        ) {
            item(key = "header", span = { GridItemSpan(columns) }) {
                SavedAlertsHeader(activeCount = alerts.size, onAddAlert = { onAddAlert?.invoke() })
            }
            if (alerts.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(columns) }) { EmptyWatchlist() }
            } else {
                savedAlertsItems(chunks, columns, formatPrice, onDeleteAlert, onEditAlert)
            }
            savedAlertsTrailers(alerts.size, columns, steamBacklog, onConnectSteam)
        }
    }
}

private fun LazyGridScope.savedAlertsItems(
    chunks: List<List<SavedAlert>>,
    columns: Int,
    formatPrice: (String) -> String,
    onDeleteAlert: (SavedAlert) -> Unit,
    onEditAlert: ((SavedAlert) -> Unit)?,
) {
    chunks.forEachIndexed { index, group ->
        items(group, key = { it.gameId }) { alert ->
            SavedAlertCard(
                alert = alert,
                formatPrice = formatPrice,
                onDelete = onDeleteAlert,
                onEditTarget = onEditAlert,
            )
        }
        if (!isAdsDisabledGlobal && (index < chunks.lastIndex || chunks.size == 1)) {
            item(key = "watchlist_ad_$index", span = { GridItemSpan(columns) }) { GridDealAdCard() }
        }
    }
}

private fun LazyGridScope.savedAlertsTrailers(
    alertsCount: Int,
    columns: Int,
    backlog: SteamBacklogStats,
    onConnectSteam: (() -> Unit)?,
) {
    if (backlog.totalOwned > 0) {
        item(key = "steam_backlog", span = { GridItemSpan(columns) }) {
            SteamBacklogCard(stats = backlog)
        }
    }
    item(key = "steam_suggestion", span = { GridItemSpan(columns) }) {
        SteamWishlistSuggestionCard(onConnectSteam = { onConnectSteam?.invoke() })
    }
    item(key = "slots_indicator", span = { GridItemSpan(columns) }) {
        AlertSlotsIndicatorCard(count = alertsCount, onUpgrade = { /* Upgrade to PRO */ })
    }
}

@Composable
private fun EmptyWatchlist(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(SavedTokens.padding),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing),
        ) {
            Text(
                text = stringResource(Res.string.watchlist_empty),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(Res.string.watchlist_empty_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
