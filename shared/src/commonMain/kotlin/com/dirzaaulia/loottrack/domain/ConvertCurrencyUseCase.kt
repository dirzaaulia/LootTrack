package com.dirzaaulia.loottrack.domain

import com.dirzaaulia.loottrack.model.AppCurrency

class ConvertCurrencyUseCase {
    operator fun invoke(
        amount: Double,
        currency: AppCurrency,
        rates: Map<String, Double>,
        toUsd: Boolean = false,
    ): Double? {
        if (!amount.isFinite() || amount < 0) return null
        if (currency == AppCurrency.USD) return amount
        val rate = rates[currency.code.lowercase()] ?: rates[currency.code.uppercase()] ?: return null
        if (!rate.isFinite() || rate <= 0) return null
        return (if (toUsd) amount / rate else amount * rate).takeIf { it.isFinite() }
    }
}
