package com.dirzaaulia.loottrack.ui.receipt

import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.ui.deals.components.dealClaimUrl
import kotlin.math.roundToLong

private const val USD_MINOR_UNITS = 100
private const val MAX_RECEIPT_PRICE = 1_000_000_000.0

internal data class DealReceipt(
    val title: String,
    val currentCents: Long,
    val regularCents: Long,
    val claimUrl: String,
) {
    val savingsCents: Long get() = regularCents - currentCents
}

internal fun CheapSharkDeal.toReceipt(): DealReceipt? {
    val current = salePrice.receiptCents() ?: return null
    val regular = normalPrice.receiptCents() ?: return null
    if (regular < current || title.isBlank() || dealId.isBlank()) return null
    return DealReceipt(
        title = title,
        currentCents = current,
        regularCents = regular,
        claimUrl = dealClaimUrl(dealId),
    )
}

private fun String.receiptCents(): Long? = toDoubleOrNull()
    ?.takeIf { it.isFinite() && it in 0.0..MAX_RECEIPT_PRICE }
    ?.let { (it * USD_MINOR_UNITS).roundToLong() }

internal fun Long.receiptAmount(): String =
    "${this / USD_MINOR_UNITS}.${(this % USD_MINOR_UNITS).toString().padStart(2, '0')}"
