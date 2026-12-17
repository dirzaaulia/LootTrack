package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.model.AppCurrency

internal fun currencyForRegion(region: String): AppCurrency = when (region.uppercase()) {
    "ID" -> AppCurrency.IDR
    "US" -> AppCurrency.USD
    "GB" -> AppCurrency.GBP
    "JP" -> AppCurrency.JPY
    "DE", "FR", "IT", "ES", "NL", "BE", "AT", "IE", "FI" -> AppCurrency.EUR
    "SG" -> AppCurrency.SGD
    "MY" -> AppCurrency.MYR
    "AU" -> AppCurrency.AUD
    "CA" -> AppCurrency.CAD
    else -> AppCurrency.IDR
}

internal fun currencyForLanguageTag(tag: String): AppCurrency =
    currencyForRegion(tag.substringAfterLast('-').substringAfterLast('_'))
