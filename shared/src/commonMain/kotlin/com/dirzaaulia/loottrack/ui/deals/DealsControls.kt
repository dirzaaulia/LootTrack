package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.ui.components.AbstractCategoryBar
import com.dirzaaulia.loottrack.ui.components.AbstractEditorialHeader
import com.dirzaaulia.loottrack.ui.components.AbstractSearchBox
import com.dirzaaulia.loottrack.ui.components.DesktopTopNavBar
import com.dirzaaulia.loottrack.ui.deals.components.DesktopFilterSidebar
import com.dirzaaulia.loottrack.viewmodel.DealsUiAction
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

@Composable
internal fun DealsHeader(
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    dark: Boolean,
    toggleTheme: () -> Unit,
    wide: Boolean,
) {
    if (wide) {
        DesktopTopNavBar(
            selectedNavIndex = overlays.navIndex,
            searchQuery = state.query,
            selectedCurrency = state.currency,
            onSearchQueryChange = { callbacks.onAction(DealsUiAction.Search(it)) },
            onSelectNavIndex = { overlays.navIndex = it },
            onOpenCurrencySheet = { overlays.currencyOpen = true },
        )
    } else {
        AbstractEditorialHeader(
            isDarkTheme = dark,
            selectedCurrency = state.currency,
            onToggleTheme = toggleTheme,
            onOpenCurrencySheet = { overlays.currencyOpen = true },
        )
    }
}

@Composable
internal fun DealsControls(
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    wide: Boolean,
    sidebar: Boolean,
) {
    Column(
        modifier = Modifier.padding(vertical = DealsLayoutTokens.small),
        verticalArrangement = Arrangement.spacedBy(DealsLayoutTokens.small),
    ) {
        if (!wide) {
            AbstractSearchBox(
                query = state.query,
                isFiltered = state.filters.isFiltered(),
                onQueryChange = { callbacks.onAction(DealsUiAction.Search(it)) },
                onOpenFilterSheet = { overlays.filtersOpen = true },
            )
        }
        if (!sidebar) {
            AbstractCategoryBar(
                activeCategory = state.category,
                isFiltered = state.filters.isFiltered(),
                formatPrice = callbacks.formatPrice,
                onSelectCategory = { callbacks.onAction(DealsUiAction.SelectCategory(it)) },
            )
        }
    }
}

@Composable
internal fun DealsSidebar(state: DealsUiState, callbacks: DealsCallbacks) {
    DesktopFilterSidebar(
        filterOptions = state.filters,
        activeCategory = state.category,
        stores = state.stores,
        selectedCurrency = state.currency,
        savedAlerts = state.savedAlerts,
        formatPrice = callbacks.formatPrice,
        onSelectCategory = { callbacks.onAction(DealsUiAction.SelectCategory(it)) },
        onApplyFilter = { callbacks.onAction(DealsUiAction.ApplyFilters(it)) },
        onResetFilter = { callbacks.onAction(DealsUiAction.ResetFilters) },
        onDeleteAlert = { callbacks.onAction(DealsUiAction.DeleteAlert(it)) },
        modifier = Modifier.width(DealsLayoutTokens.sidebarWidth).padding(DealsLayoutTokens.small),
    )
}
