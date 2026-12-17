package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import com.dirzaaulia.loottrack.ui.components.CurrencyBottomSheet
import com.dirzaaulia.loottrack.ui.components.FilterBottomSheet
import com.dirzaaulia.loottrack.viewmodel.DealsUiAction
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DealsFilterDrawer(
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    wide: Boolean,
) {
    if (overlays.currencyOpen) {
        CurrencyBottomSheet(
            selectedCurrency = state.currency,
            onSelectCurrency = { callbacks.onAction(DealsUiAction.SelectCurrency(it)) },
            onDismiss = { overlays.currencyOpen = false },
            isSideSheet = wide,
        )
    }
    if (overlays.filtersOpen) {
        FilterBottomSheet(
            currentFilter = state.filters,
            stores = state.stores,
            selectedCurrency = state.currency,
            onApplyFilter = { callbacks.onAction(DealsUiAction.ApplyFilters(it)) },
            onResetFilter = { callbacks.onAction(DealsUiAction.ResetFilters) },
            onDismiss = { overlays.filtersOpen = false },
            isSideSheet = wide,
        )
    }
}
