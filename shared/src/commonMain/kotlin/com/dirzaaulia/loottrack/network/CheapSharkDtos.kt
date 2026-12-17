package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.CheapSharkGameDetail
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.CheapestPriceEver
import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.model.GameInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CheapSharkDealDto(
    @SerialName("dealID") val dealId: String,
    @SerialName("gameID") val gameId: String? = null,
    val title: String,
    val salePrice: String,
    val normalPrice: String,
    val savings: String,
    val dealRating: String,
    val thumb: String,
    val metacriticScore: String? = null,
    val steamRatingPercent: String? = null,
    @SerialName("steamAppID") val steamAppId: String? = null,
)

@Serializable
internal data class CheapSharkStoreDto(
    @SerialName("storeID") val storeId: String,
    val storeName: String,
    val isActive: Int = 1,
)

@Serializable
internal data class CheapSharkGameDetailDto(
    val info: GameInfoDto? = null,
    val cheapestPriceEver: CheapestPriceEverDto? = null,
    val deals: List<GameDealInfoDto> = emptyList(),
)

@Serializable
internal data class GameInfoDto(
    val title: String = "",
    @SerialName("steamAppID") val steamAppId: String? = null,
    val thumb: String = "",
)

@Serializable
internal data class CheapestPriceEverDto(val price: String = "", val date: Long = 0)

@Serializable
internal data class GameDealInfoDto(
    @SerialName("dealID") val dealId: String,
    @SerialName("storeID") val storeId: String,
    val price: String,
    val retailPrice: String,
    val savings: String,
)

internal fun CheapSharkDealDto.toDomain() = CheapSharkDeal(
    dealId = dealId,
    gameId = gameId,
    title = title,
    salePrice = salePrice,
    normalPrice = normalPrice,
    savings = savings,
    dealRating = dealRating,
    thumb = thumb,
    metacriticScore = metacriticScore,
    steamRatingPercent = steamRatingPercent,
    steamAppId = steamAppId,
)

internal fun CheapSharkStoreDto.toDomain() = CheapSharkStore(storeId, storeName, isActive)

internal fun CheapSharkGameDetailDto.toDomain() = CheapSharkGameDetail(
    info = info?.let { GameInfo(it.title, it.steamAppId, it.thumb) },
    cheapestPriceEver = cheapestPriceEver?.let { CheapestPriceEver(it.price, it.date) },
    deals = deals.map { GameDealInfo(it.dealId, it.storeId, it.price, it.retailPrice, it.savings) },
)
