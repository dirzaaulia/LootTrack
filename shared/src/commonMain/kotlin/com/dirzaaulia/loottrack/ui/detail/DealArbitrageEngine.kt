package com.dirzaaulia.loottrack.ui.detail

import com.dirzaaulia.loottrack.model.CheapSharkGameDetail
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.DealArbitrage
import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.ui.prices.asPrice
import com.dirzaaulia.loottrack.ui.prices.priceCents

internal const val STEAM_STORE_ID = "1"

internal fun computeDealArbitrage(
    detail: CheapSharkGameDetail,
    selectedOffer: GameDealInfo?,
    stores: List<CheapSharkStore>,
): DealArbitrage {
    val validDeals = detail.validatedOffers().deals
    val currentPrice = selectedOffer?.price ?: validDeals.firstOrNull()?.price
    val currCents = currentPrice?.let(::priceCents)
    val lowCents = detail.cheapestPriceEver?.price?.let(::priceCents)
    val isAtLow = lowCents != null && currCents != null && currCents <= lowCents

    val bestDeal = validDeals.minByOrNull { it.price.toDoubleOrNull() ?: Double.MAX_VALUE }
    val bestStoreName = stores.firstOrNull { it.storeId == bestDeal?.storeId }?.storeName

    val steamDeal = validDeals.firstOrNull { it.storeId == STEAM_STORE_ID }
    val steamCents = steamDeal?.price?.let(::priceCents)
    val isCheaper = isCheaperThanSteam(currCents, steamCents)
    val steamDiff = if (isCheaper && steamCents != null && currCents != null) {
        (steamCents - currCents).asPrice()
    } else {
        null
    }

    return DealArbitrage(
        isAllTimeLow = isAtLow,
        bestStoreId = bestDeal?.storeId,
        bestStoreName = bestStoreName,
        bestPrice = bestDeal?.price,
        isCheaperThanSteam = isCheaper,
        savingsVsSteam = steamDiff,
        totalOffersCount = validDeals.size,
    )
}

internal fun isCheaperThanSteam(currCents: Long?, steamCents: Long?): Boolean =
    steamCents != null && currCents != null && currCents < steamCents
