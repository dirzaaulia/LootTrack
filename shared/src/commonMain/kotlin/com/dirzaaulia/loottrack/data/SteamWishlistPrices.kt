package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.model.CheapSharkGameDetail
import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.model.SteamGameMatch
import com.dirzaaulia.loottrack.model.SteamWishlistGame

internal fun wishlistGame(
    steamId: String,
    appId: Int,
    match: SteamGameMatch?,
    detail: CheapSharkGameDetail?,
    now: Long,
): SteamWishlistGame {
    val reportedAppId = detail?.info?.steamAppId?.toIntOrNull()
    check(reportedAppId == null || reportedAppId == appId) { "Steam game identity mismatch" }
    val offers = detail?.deals.orEmpty().filter { it.validPrice() }
    val best = offers.minByOrNull { it.price.toDouble() }
    val steam = offers.filter { it.storeId == STEAM_STORE_ID }.minByOrNull { it.price.toDouble() }
    return SteamWishlistGame(
        appId = appId,
        steamId = steamId,
        gameId = match?.gameId,
        title = match?.title.orEmpty(),
        thumb = match?.thumb.orEmpty(),
        dealId = best?.dealId,
        priceUsd = best?.price,
        steamPriceUsd = steam?.price,
        storeId = best?.storeId,
        checkedAt = now,
    )
}

private fun GameDealInfo.validPrice(): Boolean = dealId.isNotBlank() && storeId.isNotBlank() &&
    price.toDoubleOrNull()?.let { it.isFinite() && it >= 0 } == true

private const val STEAM_STORE_ID = "1"
