package com.dirzaaulia.loottrack.model

data class CheapSharkDeal(
    val dealId: String,
    val gameId: String? = null,
    val title: String,
    val salePrice: String,
    val normalPrice: String,
    val savings: String,
    val dealRating: String,
    val thumb: String,
    val metacriticScore: String? = null,
    val steamRatingPercent: String? = null,
    val steamAppId: String? = null,
    val deckStatus: SteamDeckStatus? = null,
    val isOwned: Boolean = false,
)
