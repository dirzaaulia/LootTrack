package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.model.AppCurrency
import java.util.Currency
import java.util.Locale

actual fun getSystemDefaultCurrency(): AppCurrency = try {
    AppCurrency.fromCode(Currency.getInstance(Locale.getDefault()).currencyCode)
} catch (_: IllegalArgumentException) {
    AppCurrency.USD
}

actual class LegacyPreferenceStorage actual constructor() {
    actual fun getString(key: String, defaultValue: String): String = defaultValue
}
