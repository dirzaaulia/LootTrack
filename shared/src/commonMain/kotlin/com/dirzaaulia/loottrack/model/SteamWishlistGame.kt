package com.dirzaaulia.loottrack.model

data class SteamWishlistGame(
    val appId: Int,
    val steamId: String,
    val gameId: String? = null,
    val title: String = "",
    val thumb: String = "",
    val dealId: String? = null,
    val priceUsd: String? = null,
    val steamPriceUsd: String? = null,
    val storeId: String? = null,
    val checkedAt: Long = 0,
) {
    val beatsSteam: Boolean get() {
        val price = priceUsd?.toDoubleOrNull() ?: return false
        val steam = steamPriceUsd?.toDoubleOrNull() ?: return false
        return storeId != "1" && price.isFinite() && steam.isFinite() && price >= 0 && price < steam
    }
}

data class SteamGameMatch(val appId: Int, val gameId: String, val title: String, val thumb: String)
