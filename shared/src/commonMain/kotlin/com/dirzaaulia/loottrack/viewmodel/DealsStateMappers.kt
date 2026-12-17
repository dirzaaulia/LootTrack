package com.dirzaaulia.loottrack.viewmodel

import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.SteamDeckStatus

internal fun DealsUiState.withCategory(category: DealCategoryFilter) = copy(
    category = category,
    filters = filters.copy(sortBy = category.sortBy, upperPriceStr = ""),
)

internal fun DealsUiState.loading(reset: Boolean) = copy(
    isLoading = reset,
    isLoadingNextPage = !reset,
    hasError = false,
    pageLoadError = false,
)

internal fun DealsUiState.loaded(deals: List<CheapSharkDeal>, lastPage: Boolean) = copy(
    deals = deals,
    featuredDeal = deals.maxByOrNull { it.savings.toDoubleOrNull() ?: 0.0 },
    isLoading = false,
    isLoadingNextPage = false,
    isLastPage = lastPage,
)

internal fun DealsUiState.failed(reset: Boolean) = copy(
    isLoading = false,
    isLoadingNextPage = false,
    hasError = reset,
    pageLoadError = !reset,
)

internal fun DealsUiState.withCache(
    cached: List<CheapSharkDeal>,
    alerts: List<com.dirzaaulia.loottrack.model.SavedAlert>,
) = cached.filter { deal ->
    !filters.deckCompatibleOnly || deal.deckStatus == SteamDeckStatus.Verified ||
        deal.deckStatus == SteamDeckStatus.Playable
}.let { visible ->
    copy(
        deals = visible,
        featuredDeal = visible.maxByOrNull { it.savings.toDoubleOrNull() ?: 0.0 },
        savedAlerts = alerts,
        isLoading = isLoading && cached.isEmpty(),
        hasError = hasError && cached.isEmpty(),
        refreshFailed = hasError && cached.isNotEmpty(),
    )
}
