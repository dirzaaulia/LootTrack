package com.dirzaaulia.loottrack.viewmodel

import com.dirzaaulia.loottrack.domain.ConvertCurrencyUseCase
import com.dirzaaulia.loottrack.model.AppCurrency

private const val DIGITS_PER_GROUP = 3
private const val MINOR_UNITS = 100

internal fun formatDealPrice(price: String, state: DealsUiState, freeLabel: String): String {
    val amount = price.toDoubleOrNull() ?: return "$$price"
    if (amount == 0.0) return freeLabel
    val converted = ConvertCurrencyUseCase()(amount, state.currency, state.rates) ?: return "$$price"
    return when (state.currency) {
        AppCurrency.USD -> "$$price"

        AppCurrency.IDR -> {
            val grouped = converted.toLong().toString().reversed().chunked(
                DIGITS_PER_GROUP,
            ).joinToString(".").reversed()
            "Rp $grouped"
        }

        AppCurrency.JPY -> "JPY ${converted.toLong()}"

        else -> "${state.currency.symbol}${kotlin.math.round(converted * MINOR_UNITS) / MINOR_UNITS}"
    }
}
