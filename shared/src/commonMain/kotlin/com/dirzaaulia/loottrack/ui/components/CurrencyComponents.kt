package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.dirzaaulia.loottrack.model.AppCurrency
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.currency_close
import loottrack.shared.generated.resources.currency_code_symbol
import loottrack.shared.generated.resources.currency_sheet_hint
import loottrack.shared.generated.resources.currency_sheet_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CurrencySheetContent(
    selected: AppCurrency,
    onSelect: (AppCurrency) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(ToolbarTokens.padding),
        verticalArrangement = Arrangement.spacedBy(ToolbarTokens.spacing),
    ) {
        CurrencyHeader(onClose)
        Text(
            stringResource(Res.string.currency_sheet_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(Modifier.selectableGroup()) {
            items(AppCurrency.entries, key = { it.code }) { currency ->
                CurrencyChoice(currency, currency == selected, onSelect)
            }
        }
    }
}

@Composable
private fun CurrencyHeader(onClose: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.currency_sheet_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text(stringResource(Res.string.currency_close))
        }
    }
}

@Composable
private fun CurrencyChoice(
    currency: AppCurrency,
    selected: Boolean,
    onSelect: (AppCurrency) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().minimumInteractiveComponentSize()
            .selectable(selected, role = Role.RadioButton, onClick = { onSelect(currency) })
            .padding(vertical = ToolbarTokens.spacing),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ToolbarTokens.spacing),
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.weight(1f)) {
            Text(stringResource(currency.nameResource), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(Res.string.currency_code_symbol, currency.code.uppercase(), currency.symbol.trim()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
