package com.dirzaaulia.loottrack.model

data class CheapSharkGameDetail(
    val info: GameInfo? = null,
    val cheapestPriceEver: CheapestPriceEver? = null,
    val deals: List<GameDealInfo> = emptyList(),
)

data class GameInfo(val title: String = "", val steamAppId: String? = null, val thumb: String = "")

data class CheapestPriceEver(val price: String = "", val date: Long = 0)

data class GameDealInfo(
    val dealId: String,
    val storeId: String,
    val price: String,
    val retailPrice: String,
    val savings: String,
)
