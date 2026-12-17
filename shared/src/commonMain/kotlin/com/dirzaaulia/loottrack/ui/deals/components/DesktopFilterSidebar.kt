package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.model.AppCurrency
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.FilterOptions
import com.dirzaaulia.loottrack.model.SavedAlert
import com.dirzaaulia.loottrack.ui.components.CategoryPresets
import com.dirzaaulia.loottrack.viewmodel.DealCategoryFilter

@Composable
fun DesktopFilterSidebar(
    filterOptions: FilterOptions,
    activeCategory: DealCategoryFilter,
    stores: List<CheapSharkStore>,
    selectedCurrency: AppCurrency,
    savedAlerts: List<SavedAlert>,
    formatPrice: (String) -> String,
    onSelectCategory: (DealCategoryFilter) -> Unit,
    onApplyFilter: (FilterOptions) -> Unit,
    onResetFilter: () -> Unit,
    onDeleteAlert: (SavedAlert) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxHeight()) {
        Column(
            Modifier.padding(DealPanelTokens.padding),
            verticalArrangement = Arrangement.spacedBy(DealPanelTokens.spacing),
        ) {
            SidebarHeader(filterOptions.isFiltered(), onResetFilter)
            SidebarContent(
                filterOptions, activeCategory, stores, selectedCurrency, savedAlerts,
                formatPrice, onSelectCategory, onApplyFilter, onDeleteAlert,
            )
        }
    }
}

@Composable
private fun SidebarContent(
    filter: FilterOptions,
    category: DealCategoryFilter,
    stores: List<CheapSharkStore>,
    currency: AppCurrency,
    alerts: List<SavedAlert>,
    formatPrice: (String) -> String,
    onSelectCategory: (DealCategoryFilter) -> Unit,
    onApply: (FilterOptions) -> Unit,
    onDeleteAlert: (SavedAlert) -> Unit,
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(DealPanelTokens.spacing)) {
        item("categories") { CategoryPresets(category, formatPrice, onSelectCategory) }
        if (alerts.isNotEmpty()) {
            item("watchlist") { SidebarWatchlist(alerts, formatPrice, onDeleteAlert) }
        }
        sidebarFilterItems(filter, stores, currency, onApply)
    }
}
