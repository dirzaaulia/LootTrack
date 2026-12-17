package com.dirzaaulia.loottrack.ui.filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import com.dirzaaulia.loottrack.model.CheapSharkStore
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.filter_all_stores
import loottrack.shared.generated.resources.filter_sort
import loottrack.shared.generated.resources.filter_sort_date
import loottrack.shared.generated.resources.filter_sort_metacritic
import loottrack.shared.generated.resources.filter_sort_price
import loottrack.shared.generated.resources.filter_sort_rating
import loottrack.shared.generated.resources.filter_sort_recent
import loottrack.shared.generated.resources.filter_sort_reviews
import loottrack.shared.generated.resources.filter_sort_savings
import loottrack.shared.generated.resources.filter_sort_store
import loottrack.shared.generated.resources.filter_sort_title
import loottrack.shared.generated.resources.filter_stores
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> FilterChoices(title: String, choices: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(FilterLayoutTokens.chipSpacing)) {
            choices.forEach { (value, label) ->
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(label) },
                    shape = RectangleShape,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                )
            }
        }
    }
}

@Composable
internal fun FilterSortOptions(selected: String, onSelect: (String) -> Unit) {
    val choices = listOf(
        "Deal Rating" to stringResource(Res.string.filter_sort_rating),
        "Title" to stringResource(Res.string.filter_sort_title),
        "Savings" to stringResource(Res.string.filter_sort_savings),
        "Price" to stringResource(Res.string.filter_sort_price),
        "Metacritic" to stringResource(Res.string.filter_sort_metacritic),
        "Reviews" to stringResource(Res.string.filter_sort_reviews),
        "Release" to stringResource(Res.string.filter_sort_date),
        "Store" to stringResource(Res.string.filter_sort_store),
        "Recent" to stringResource(Res.string.filter_sort_recent),
    )
    FilterChoices(stringResource(Res.string.filter_sort), choices, selected, onSelect)
}

@Composable
internal fun FilterStores(stores: List<CheapSharkStore>, selected: String?, onSelect: (String?) -> Unit) {
    if (stores.isEmpty()) return
    val choices = listOf<String?>(null).map { it to stringResource(Res.string.filter_all_stores) } +
        stores.map { it.storeId to it.storeName }
    FilterChoices(stringResource(Res.string.filter_stores), choices, selected, onSelect)
}
