package com.dirzaaulia.loottrack.model

enum class PriceAlertMode { ANY_DISCOUNT, TARGET_PRICE }

enum class PriceAlertIssue { EMAIL, TARGET, EXCHANGE_RATE, REGULAR_PRICE, GAME }

class InvalidPriceAlert(val issue: PriceAlertIssue) : IllegalArgumentException()

data class PriceAlertRequest(
    val deal: CheapSharkDeal? = null,
    val email: String = "",
    val target: String = "",
    val mode: PriceAlertMode = PriceAlertMode.TARGET_PRICE,
    val currency: AppCurrency = AppCurrency.USD,
    val rates: Map<String, Double> = emptyMap(),
)
