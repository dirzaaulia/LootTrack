package com.dirzaaulia.loottrack.ui.deals.components

import com.dirzaaulia.loottrack.model.CheapSharkDeal
import io.ktor.http.encodeURLParameter

private const val MAX_SAVINGS_PERCENT = 100.0

internal fun CheapSharkDeal.savingsPercent(): Int = savings.toDoubleOrNull()?.takeIf { it.isFinite() }
    ?.coerceIn(0.0, MAX_SAVINGS_PERCENT)?.toInt() ?: 0

internal fun dealClaimUrl(dealId: String): String =
    "https://lt.dirzaaulia.com/go/${dealId.encodeURLParameter()}"
