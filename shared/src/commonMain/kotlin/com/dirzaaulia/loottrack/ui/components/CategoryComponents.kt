package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.dirzaaulia.loottrack.ui.filters.FilterChoices
import com.dirzaaulia.loottrack.viewmodel.DealCategoryFilter
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.category_best_savings
import loottrack.shared.generated.resources.category_recent
import loottrack.shared.generated.resources.category_top_rated
import loottrack.shared.generated.resources.category_under_price
import loottrack.shared.generated.resources.sidebar_categories
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun categoryLabel(category: DealCategoryFilter, formatPrice: (String) -> String): String = when (category) {
    DealCategoryFilter.TOP_RATED -> stringResource(Res.string.category_top_rated)

    DealCategoryFilter.BEST_SAVINGS -> stringResource(Res.string.category_best_savings)

    DealCategoryFilter.UNDER_10 -> stringResource(
        Res.string.category_under_price,
        formatPrice(requireNotNull(category.maxPriceUsd).toString()),
    )

    DealCategoryFilter.RECENT -> stringResource(Res.string.category_recent)
}

@Composable
internal fun CategoryChip(
    category: DealCategoryFilter,
    selected: Boolean,
    formatPrice: (String) -> String,
    onSelect: (DealCategoryFilter) -> Unit,
) {
    val label = categoryLabel(category, formatPrice)
    if (selected) {
        SelectedCategoryChip(label = label, onClick = { onSelect(category) })
    } else {
        Surface(
            onClick = { onSelect(category) },
            shape = RoundedCornerShape(ToolbarTokens.chipCorner),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(ToolbarTokens.borderWidth, MaterialTheme.colorScheme.outline),
            modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    horizontal = ToolbarTokens.chipHorizontal,
                    vertical = ToolbarTokens.chipVertical,
                ),
            )
        }
    }
}

@Composable
private fun SelectedCategoryChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(ToolbarTokens.chipCorner))
            .background(
                Brush.horizontalGradient(
                    listOf(ToolbarTokens.chipGradientStart, ToolbarTokens.chipGradientEnd),
                ),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = ToolbarTokens.chipHorizontal, vertical = ToolbarTokens.chipVertical),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
internal fun CategoryPresets(
    activeCategory: DealCategoryFilter,
    formatPrice: (String) -> String,
    onSelect: (DealCategoryFilter) -> Unit,
) {
    FilterChoices(
        title = stringResource(Res.string.sidebar_categories),
        choices = DealCategoryFilter.entries.map { it to categoryLabel(it, formatPrice) },
        selected = activeCategory,
        onSelect = onSelect,
    )
}
