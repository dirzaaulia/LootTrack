package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.model.AppCurrency
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.FilterOptions
import com.dirzaaulia.loottrack.ui.filters.FilterAvailabilityOptions
import com.dirzaaulia.loottrack.ui.filters.FilterPriceInputs
import com.dirzaaulia.loottrack.ui.filters.FilterRatings
import com.dirzaaulia.loottrack.ui.filters.FilterSortOptions
import com.dirzaaulia.loottrack.ui.filters.FilterStores
import com.dirzaaulia.loottrack.ui.filters.validPriceRange
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.filter_reset
import loottrack.shared.generated.resources.filter_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SidebarHeader(isFiltered: Boolean, onReset: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(Res.string.filter_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        if (isFiltered) {
            TextButton(onClick = onReset, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text(stringResource(Res.string.filter_reset))
            }
        }
    }
}

internal fun LazyListScope.sidebarFilterItems(
    filter: FilterOptions,
    stores: List<CheapSharkStore>,
    currency: AppCurrency,
    onApply: (FilterOptions) -> Unit,
) {
    item("sort") { FilterSortOptions(filter.sortBy) { onApply(filter.copy(sortBy = it)) } }
    item("stores") { FilterStores(stores, filter.selectedStoreId) { onApply(filter.copy(selectedStoreId = it)) } }
    item("prices") { SidebarPrices(filter, currency, onApply) }
    item("ratings") { FilterRatings(filter, onApply) }
    item("availability") { FilterAvailabilityOptions(filter, onApply) }
}

@Composable
private fun SidebarPrices(filter: FilterOptions, currency: AppCurrency, onApply: (FilterOptions) -> Unit) {
    var draft by remember(filter.lowerPriceStr, filter.upperPriceStr, currency) { mutableStateOf(filter) }
    FilterPriceInputs(draft, currency) { updated ->
        draft = updated
        if (validPriceRange(updated)) {
            onApply(
                filter.copy(
                    lowerPriceStr = updated.lowerPriceStr,
                    upperPriceStr = updated.upperPriceStr,
                ),
            )
        }
    }
}
