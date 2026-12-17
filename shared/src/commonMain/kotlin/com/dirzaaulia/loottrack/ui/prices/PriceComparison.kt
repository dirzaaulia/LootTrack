package com.dirzaaulia.loottrack.ui.prices

import kotlin.math.roundToLong

internal data class PriceComparison(val current: Long, val regular: Long?) {
    val saved: Long get() = regular?.minus(current)?.coerceAtLeast(0) ?: 0
    val discount: Int get() = regular?.takeIf { it > 0 }?.let { (saved * PERCENT_SCALE / it).toInt() } ?: 0
}

internal fun priceComparison(current: String, regular: String): PriceComparison? {
    val sale = priceCents(current) ?: return null
    return PriceComparison(sale, priceCents(regular)?.takeIf { it > sale })
}

internal fun priceCents(value: String): Long? = value.toDoubleOrNull()
    ?.takeIf { it.isFinite() && it >= 0 && it < Long.MAX_VALUE.toDouble() / CENTS_PER_UNIT / PERCENT_SCALE }
    ?.times(CENTS_PER_UNIT)?.roundToLong()

internal fun Long.asPrice(): String = (toDouble() / CENTS_PER_UNIT).toString()

private const val CENTS_PER_UNIT = 100.0
private const val PERCENT_SCALE = 100
