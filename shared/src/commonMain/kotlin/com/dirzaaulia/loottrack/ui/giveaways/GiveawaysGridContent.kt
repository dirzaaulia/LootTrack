package com.dirzaaulia.loottrack.ui.giveaways

import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import com.dirzaaulia.loottrack.model.Giveaway
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.ui.deals.components.GridDealAdCard

internal fun LazyGridScope.giveawaysGridContent(
    state: GiveawaysUiState,
    spotlight: Giveaway?,
    feed: List<Giveaway>,
    chunks: List<List<Giveaway>>,
    columns: Int,
    onAction: (GiveawaysUiAction) -> Unit,
) {
    item(key = "header", span = { GridItemSpan(columns) }) {
        GiveawaysHeader(state, onAction)
    }
    if (state.isPushSupported) {
        item(key = "freebie_alert_card", span = { GridItemSpan(columns) }) {
            FreebieAlertToggleCard(
                isPushEnabled = state.isPushEnabled,
                isPushSupported = state.isPushSupported,
                onToggle = { onAction(GiveawaysUiAction.TogglePushAlerts(it)) },
            )
        }
    }
    if (state.isLoading && state.giveaways.isEmpty()) {
        item(key = "spotlight_skeleton", span = { GridItemSpan(columns) }) {
            GiveawaySpotlightSkeleton()
        }
        items(count = 4, key = { "feed_skeleton_$it" }) {
            GiveawayRowSkeleton()
        }
        return
    }
    if (spotlight != null) {
        item(key = "spotlight_${spotlight.id}", span = { GridItemSpan(columns) }) {
            GiveawaySpotlightSection(
                giveaway = spotlight,
                onClaim = { onAction(GiveawaysUiAction.Claim(spotlight)) },
            )
        }
    }
    if (feed.isNotEmpty()) {
        item(key = "feed_header", span = { GridItemSpan(columns) }) {
            GiveawaysFeedHeader(
                count = feed.size,
                onViewAll = { onAction(GiveawaysUiAction.SelectFilter(GiveawayPlatformFilter.ALL)) },
            )
        }
    }
    giveawayChunkItems(chunks, columns, spotlight != null, onAction)
}

private fun LazyGridScope.giveawayChunkItems(
    chunks: List<List<Giveaway>>,
    columns: Int,
    hasSpotlight: Boolean,
    onAction: (GiveawaysUiAction) -> Unit,
) {
    chunks.forEachIndexed { index, giveaways ->
        items(giveaways, key = { it.id }) { giveaway ->
            GiveawayCard(giveaway, onClaim = { onAction(GiveawaysUiAction.Claim(giveaway)) })
        }
        if (!isAdsDisabledGlobal && (index < chunks.lastIndex || chunks.size == 1)) {
            item(key = "giveaway_ad_$index", span = { GridItemSpan(columns) }) { GridDealAdCard() }
        }
    }
    if (!isAdsDisabledGlobal && chunks.isEmpty() && hasSpotlight) {
        item(key = "giveaway_ad_single", span = { GridItemSpan(columns) }) { GridDealAdCard() }
    }
}
