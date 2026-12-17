package com.dirzaaulia.loottrack.model

enum class AppCurrency(val code: String, val symbol: String) {
    USD("usd", "$"),
    IDR("idr", "Rp "),
    EUR("eur", "EUR "),
    GBP("gbp", "GBP "),
    JPY("jpy", "JPY "),
    SGD("sgd", "S$"),
    MYR("myr", "RM "),
    AUD("aud", "A$"),
    CAD("cad", "CA$"),
    ;

    companion object {
        fun fromCode(code: String): AppCurrency = entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD
    }
}
