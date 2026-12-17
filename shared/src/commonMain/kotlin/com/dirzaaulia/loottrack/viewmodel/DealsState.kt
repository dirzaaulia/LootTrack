package com.dirzaaulia.loottrack.viewmodel

import com.dirzaaulia.loottrack.data.getSystemDefaultCurrency
import com.dirzaaulia.loottrack.model.AppCurrency
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.FilterOptions
import com.dirzaaulia.loottrack.model.SavedAlert

enum class DealCategoryFilter(val sortBy: String, val maxPriceUsd: Int? = null) {
    TOP_RATED("Deal Rating"),
    BEST_SAVINGS("Savings"),
    UNDER_10("Price", maxPriceUsd = 10),
    RECENT("Recent"),
}

data class DealsUiState(
    val deals: List<CheapSharkDeal> = emptyList(),
    val featuredDeal: CheapSharkDeal? = null,
    val isLoading: Boolean = true,
    val isLastPage: Boolean = false,
    val isLoadingNextPage: Boolean = false,
    val hasError: Boolean = false,
    val pageLoadError: Boolean = false,
    val refreshFailed: Boolean = false,
    val query: String = "",
    val category: DealCategoryFilter = DealCategoryFilter.TOP_RATED,
    val filters: FilterOptions = FilterOptions(),
    val currency: AppCurrency = getSystemDefaultCurrency(),
    val rates: Map<String, Double> = emptyMap(),
    val stores: List<CheapSharkStore> = emptyList(),
    val savedAlerts: List<SavedAlert> = emptyList(),
    val steamBacklog: com.dirzaaulia.loottrack.model.SteamBacklogStats =
        com.dirzaaulia.loottrack.model.SteamBacklogStats(),
)

internal const val INITIAL_LOAD_TIMEOUT_MILLIS = 25_000L

internal data class DealsRequest(
    val query: String = "",
    val filters: FilterOptions = FilterOptions(),
    val revision: Int = 0,
)

sealed interface DealsUiAction {
    data class Search(val query: String) : DealsUiAction
    data class SelectCategory(val category: DealCategoryFilter) : DealsUiAction
    data class ApplyFilters(val filters: FilterOptions) : DealsUiAction
    data class SelectCurrency(val currency: AppCurrency) : DealsUiAction
    data class DeleteAlert(val alert: SavedAlert) : DealsUiAction
    data object ResetFilters : DealsUiAction
    data object Refresh : DealsUiAction
    data object LoadMore : DealsUiAction
}

sealed interface DealsUiEffect {
    data object AlertSaved : DealsUiEffect
    data object AlertFailed : DealsUiEffect
}
