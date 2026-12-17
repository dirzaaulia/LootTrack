package com.dirzaaulia.loottrack.ui.filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.dirzaaulia.loottrack.model.AppCurrency
import com.dirzaaulia.loottrack.model.FilterOptions
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.filter_maximum
import loottrack.shared.generated.resources.filter_minimum
import loottrack.shared.generated.resources.filter_price_error
import loottrack.shared.generated.resources.filter_price_range
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FilterPriceInputs(filter: FilterOptions, currency: AppCurrency, onChange: (FilterOptions) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(FilterLayoutTokens.spacing)) {
        Text(
            stringResource(Res.string.filter_price_range, currency.code.uppercase()),
            style = MaterialTheme.typography.titleSmall,
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FilterLayoutTokens.spacing),
        ) {
            PriceField(
                filter.lowerPriceStr,
                stringResource(Res.string.filter_minimum),
                onChange = { onChange(filter.copy(lowerPriceStr = it)) },
                Modifier.weight(1f),
            )
            PriceField(
                filter.upperPriceStr,
                stringResource(Res.string.filter_maximum),
                onChange = { onChange(filter.copy(upperPriceStr = it)) },
                Modifier.weight(1f),
            )
        }
        if (!validPriceRange(filter)) {
            Text(stringResource(Res.string.filter_price_error), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun PriceField(value: String, label: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier,
    )
}

internal fun validPriceRange(filter: FilterOptions): Boolean {
    val lower = filter.lowerPriceStr.takeIf { it.isNotBlank() }?.toDoubleOrNull()
    val upper = filter.upperPriceStr.takeIf { it.isNotBlank() }?.toDoubleOrNull()
    if (!validPriceBound(filter.lowerPriceStr, lower)) return false
    if (!validPriceBound(filter.upperPriceStr, upper)) return false
    return lower == null || upper == null || lower <= upper
}

private fun validPriceBound(input: String, value: Double?): Boolean {
    if (input.isBlank()) return true
    return value != null && value.isFinite() && value >= 0
}
