package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.dirzaaulia.loottrack.ui.deals.components.FlashDealsCarousel
import com.dirzaaulia.loottrack.ui.deals.components.HeroCarousel
import com.dirzaaulia.loottrack.viewmodel.DealsUiAction
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

private const val GRID_CHUNK_SIZE = 4

@Composable
internal fun DealsCatalog(state: DealsUiState, callbacks: DealsCallbacks, overlays: DealsOverlays, columns: Int) {
    when {
        state.isLoading -> DealsLoading()
        state.hasError -> DealsError(onRetry = { callbacks.onAction(DealsUiAction.Refresh) })
        state.deals.isEmpty() -> DealsEmpty()
        else -> DealsGrid(state, callbacks, overlays, columns)
    }
}

@Composable
private fun DealsGrid(state: DealsUiState, callbacks: DealsCallbacks, overlays: DealsOverlays, columns: Int) {
    val grid = rememberLazyGridState()
    val chunks = remember(state.deals) { state.deals.chunked(GRID_CHUNK_SIZE) }
    DealsPagination(grid, state) { callbacks.onAction(DealsUiAction.LoadMore) }
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        state = grid,
        contentPadding = PaddingValues(
            start = DealsLayoutTokens.medium,
            end = DealsLayoutTokens.medium,
            bottom = DealsLayoutTokens.bottomClearance,
        ),
        horizontalArrangement = Arrangement.spacedBy(DealsLayoutTokens.medium),
        verticalArrangement = Arrangement.spacedBy(DealsLayoutTokens.small),
    ) {
        dealsHighlights(state, callbacks, overlays, columns)
        dealsCards(chunks, state, callbacks, overlays, columns)
        item(key = "footer", span = { GridItemSpan(columns) }) {
            DealsGridFooter(state, callbacks)
        }
    }
}

private fun LazyGridScope.dealsHighlights(
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    columns: Int,
) {
    state.featuredDeal?.let { featured ->
        item(key = "hero", span = { GridItemSpan(columns) }) {
            HeroCarousel(
                featuredDeal = featured,
                formattedSalePrice = callbacks.formatPrice(featured.salePrice),
                formattedNormalPrice = callbacks.formatPrice(featured.normalPrice),
                isAlertSet = state.savedAlert(featured) != null,
                onOpenAlertModal = { overlays.alert = it },
            )
        }
    }
    item(key = "flash", span = { GridItemSpan(columns) }) {
        FlashDealsCarousel(
            deals = state.deals,
            formatPrice = callbacks.formatPrice,
            isAlertSet = { state.savedAlert(it) != null },
            onDealClick = { overlays.detail = it },
        )
    }
    item(key = "catalog", span = { GridItemSpan(columns) }) {
        DealsCatalogHeading(state.currency.code, state.deals.size)
    }
}
