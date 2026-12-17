package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.ui.deals.components.GridDealAdCard
import com.dirzaaulia.loottrack.ui.deals.components.GridDealCard
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

internal fun LazyGridScope.dealsCards(
    chunks: List<List<CheapSharkDeal>>,
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    columns: Int,
) {
    chunks.forEachIndexed { index, deals ->
        items(deals, key = { it.dealId }) { deal ->
            GridDealCard(
                deal = deal,
                formattedSalePrice = callbacks.formatPrice(deal.salePrice),
                formattedNormalPrice = callbacks.formatPrice(deal.normalPrice),
                isAlertSet = state.savedAlert(deal) != null,
                onClick = { overlays.detail = deal },
            )
        }
        if (!isAdsDisabledGlobal && (index < chunks.lastIndex || chunks.size == 1)) {
            item(key = "ad_$index", span = { GridItemSpan(columns) }) { GridDealAdCard() }
        }
    }
}
