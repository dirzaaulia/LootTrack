package com.dirzaaulia.loottrack.ui.alerts

import com.dirzaaulia.loottrack.domain.ConvertCurrencyUseCase
import com.dirzaaulia.loottrack.model.PriceAlertMode
import com.dirzaaulia.loottrack.model.PriceAlertRequest

internal fun PriceAlertAction.Initialize.toRequest(convert: ConvertCurrencyUseCase): PriceAlertRequest {
    val usd = (existing?.targetPriceUsd ?: deal.salePrice).toDoubleOrNull()
    val local = usd?.let { if (it == 0.0) 0.0 else convert(it, currency, rates) }
    val regular = deal.normalPrice.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val mode = if (existing == null && regular != null) {
        PriceAlertMode.ANY_DISCOUNT
    } else {
        PriceAlertMode.TARGET_PRICE
    }
    return PriceAlertRequest(
        deal = deal,
        email = existing?.userEmail?.ifBlank { email } ?: email,
        target = local?.toString().orEmpty(),
        mode = mode,
        currency = currency,
        rates = rates,
    )
}
