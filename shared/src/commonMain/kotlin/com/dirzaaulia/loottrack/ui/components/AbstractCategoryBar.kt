package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.ui.deals.components.DealPanelTokens
import com.dirzaaulia.loottrack.viewmodel.DealCategoryFilter

@Composable
fun AbstractCategoryBar(
    activeCategory: DealCategoryFilter,
    isFiltered: Boolean,
    formatPrice: (String) -> String,
    onSelectCategory: (DealCategoryFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = DealPanelTokens.padding),
        horizontalArrangement = Arrangement.spacedBy(DealPanelTokens.compactSpacing),
    ) {
        items(DealCategoryFilter.entries, key = { it.name }) { category ->
            CategoryChip(
                category = category,
                selected = category == activeCategory && !isFiltered,
                formatPrice = formatPrice,
                onSelect = onSelectCategory,
            )
        }
    }
}
