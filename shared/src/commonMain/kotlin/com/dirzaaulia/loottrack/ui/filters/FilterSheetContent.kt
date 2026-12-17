package com.dirzaaulia.loottrack.ui.filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.filter_apply
import loottrack.shared.generated.resources.filter_close
import loottrack.shared.generated.resources.filter_game_title
import loottrack.shared.generated.resources.filter_reset
import loottrack.shared.generated.resources.filter_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FilterSheetContent(
    currentFilter: FilterOptions,
    stores: List<CheapSharkStore>,
    currency: AppCurrency,
    onApply: (FilterOptions) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit,
) {
    var draft by remember(currentFilter) { mutableStateOf(currentFilter) }
    Column(
        Modifier.fillMaxWidth().heightIn(max = FilterLayoutTokens.maximumHeight)
            .padding(FilterLayoutTokens.padding),
        verticalArrangement = Arrangement.spacedBy(FilterLayoutTokens.spacing),
    ) {
        FilterHeader(onClose)
        LazyColumn(
            Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(FilterLayoutTokens.spacing),
        ) {
            item("title") {
                OutlinedTextField(
                    value = draft.queryTitle,
                    onValueChange = { draft = draft.copy(queryTitle = it) },
                    label = { Text(stringResource(Res.string.filter_game_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item("sort") { FilterSortOptions(draft.sortBy) { draft = draft.copy(sortBy = it) } }
            item("prices") { FilterPriceInputs(draft, currency) { draft = it } }
            item("stores") { FilterStores(stores, draft.selectedStoreId) { draft = draft.copy(selectedStoreId = it) } }
            item("ratings") { FilterRatings(draft) { draft = it } }
            item("availability") { FilterAvailabilityOptions(draft) { draft = it } }
        }
        FilterActions(validPriceRange(draft), onApply = { onApply(draft) }, onReset)
    }
}

@Composable
private fun FilterHeader(onClose: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(Res.string.filter_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text(stringResource(Res.string.filter_close))
        }
    }
}

@Composable
private fun FilterActions(valid: Boolean, onApply: () -> Unit, onReset: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(FilterLayoutTokens.spacing),
    ) {
        TextButton(onClick = onReset, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text(stringResource(Res.string.filter_reset))
        }
        Button(
            onClick = onApply,
            enabled = valid,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) { Text(stringResource(Res.string.filter_apply)) }
    }
}
