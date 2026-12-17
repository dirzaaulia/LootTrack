package com.dirzaaulia.loottrack.ui.filters

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.dirzaaulia.loottrack.model.FilterOptions
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.steam_deck_filter
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FilterDeckToggle(selected: Boolean, onSelect: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = onSelect),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(Res.string.steam_deck_filter), modifier = Modifier.weight(1f))
        Checkbox(checked = selected, onCheckedChange = null)
    }
}

@Composable
internal fun FilterAvailabilityOptions(filter: FilterOptions, onChange: (FilterOptions) -> Unit) {
    Column {
        FilterSaleToggle(filter.onSaleOnly) { onChange(filter.copy(onSaleOnly = it)) }
        FilterDeckToggle(filter.deckCompatibleOnly) { onChange(filter.copy(deckCompatibleOnly = it)) }
    }
}
