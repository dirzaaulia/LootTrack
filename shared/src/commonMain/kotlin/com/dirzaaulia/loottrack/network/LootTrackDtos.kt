package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.CheapSharkGameDetail
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.CheapestPriceEver
import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.model.GameInfo
import com.dirzaaulia.loottrack.model.Giveaway
import com.dirzaaulia.loottrack.model.PriceObservation
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import kotlin.time.Instant
import kotlinx.serialization.Serializable

@Serializable
internal data class LootTrackDealsResponse(
    val success: Boolean = false,
    val count: Int = 0,
    val deals: List<LootTrackDealItemDto> = emptyList(),
)

@Serializable
internal data class LootTrackDealItemDto(
    val id: String? = null,
    val gameId: String,
    val storeId: String,
    val storeName: String,
    val dealId: String,
    val regularCents: Long = 0,
    val saleCents: Long = 0,
    val discountPercent: Int = 0,
    val dealScore: Double = 0.0,
    val dealUrl: String = "",
    val voucherCode: String? = null,
    val steamRatingPercent: Int? = null,
    val steamRatingText: String? = null,
    val isAllTimeLow: Boolean = false,
    val isCheaperThanSteam: Boolean = false,
    val steamSavingsCents: Long = 0,
    val expiresAt: String? = null,
    val drmNotice: String? = null,
    val platforms: String? = null,
    val gameTitle: String = "",
    val bannerImage: String? = null,
    val genres: List<String> = emptyList(),
    val publisher: String? = null,
    val developer: String? = null,
    val metacriticScore: Int? = null,
)

internal fun LootTrackDealItemDto.toDomain() = CheapSharkDeal(
    dealId = dealId,
    gameId = gameId,
    title = gameTitle,
    salePrice = (saleCents / 100.0).toString(),
    normalPrice = (regularCents / 100.0).toString(),
    savings = discountPercent.toString(),
    dealRating = (dealScore / 10.0).coerceIn(0.0, 10.0).toString(),
    thumb = bannerImage ?: "",
    metacriticScore = metacriticScore?.toString(),
    steamRatingPercent = steamRatingPercent?.toString(),
    steamAppId = gameId,
)

@Serializable
internal data class LootTrackStoresResponse(
    val success: Boolean = false,
    val count: Int = 0,
    val stores: List<LootTrackStoreItemDto> = emptyList(),
)

@Serializable
internal data class LootTrackStoreItemDto(
    val storeId: String,
    val storeName: String,
    val dealCount: Int = 0,
    val freebieCount: Int = 0,
)

internal fun LootTrackStoreItemDto.toDomain() = CheapSharkStore(
    storeId = storeId,
    storeName = storeName,
    isActive = 1,
)

@Serializable
internal data class LootTrackGameDealsResponse(
    val success: Boolean = false,
    val gameId: String = "",
    val count: Int = 0,
    val deals: List<LootTrackGameDealItemDto> = emptyList(),
)

@Serializable
internal data class LootTrackGameDealItemDto(
    val id: String? = null,
    val gameId: String,
    val storeId: String,
    val storeName: String,
    val dealId: String,
    val regularCents: Long = 0,
    val saleCents: Long = 0,
    val discountPercent: Int = 0,
    val dealScore: Double = 0.0,
    val dealUrl: String = "",
    val voucherCode: String? = null,
    val steamRatingPercent: Int? = null,
    val steamRatingText: String? = null,
    val isAllTimeLow: Boolean = false,
    val isCheaperThanSteam: Boolean = false,
    val steamSavingsCents: Long = 0,
    val expiresAt: String? = null,
    val drmNotice: String? = null,
    val platforms: String? = null,
)

internal fun LootTrackGameDealsResponse.toDomain(title: String = "", bannerImage: String = ""): CheapSharkGameDetail {
    val domainDeals = deals.map {
        GameDealInfo(
            dealId = it.dealId,
            storeId = it.storeId,
            price = (it.saleCents / 100.0).toString(),
            retailPrice = (it.regularCents / 100.0).toString(),
            savings = it.discountPercent.toString(),
        )
    }
    val lowest = domainDeals.minByOrNull { it.price.toDoubleOrNull() ?: Double.MAX_VALUE }
    val cheapestPriceEver = lowest?.let {
        CheapestPriceEver(price = it.price, date = 0)
    }
    return CheapSharkGameDetail(
        info = GameInfo(title = title, steamAppId = gameId, thumb = bannerImage),
        cheapestPriceEver = cheapestPriceEver,
        deals = domainDeals,
    )
}

@Serializable
internal data class LootTrackHistoryResponse(
    val success: Boolean = false,
    val gameId: String = "",
    val count: Int = 0,
    val history: List<LootTrackHistoryPointDto> = emptyList(),
)

@Serializable
internal data class LootTrackHistoryPointDto(
    val recordedAt: String,
    val storeId: String,
    val storeName: String? = null,
    val priceCents: Long = 0,
)

internal fun LootTrackHistoryPointDto.toDomain(): PriceObservation {
    val epochMs = runCatching { Instant.parse(recordedAt).toEpochMilliseconds() }.getOrDefault(0L)
    return PriceObservation(
        observedAt = epochMs,
        priceUsd = priceCents / 100.0,
    )
}

@Serializable
internal data class LootTrackFreebiesResponse(
    val success: Boolean = false,
    val count: Int = 0,
    val freebies: List<LootTrackFreebieItemDto> = emptyList(),
)

@Serializable
internal data class LootTrackFreebieItemDto(
    val id: String? = null,
    val gameId: String? = null,
    val title: String,
    val storeId: String,
    val storeName: String,
    val giveawayUrl: String,
    val bannerImage: String? = null,
    val worthCents: Long = 0,
    val freebieType: String = "keep_forever",
    val platforms: String = "PC",
    val instructions: String? = null,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val isActive: Boolean = true,
)

internal fun LootTrackFreebieItemDto.toDomain(): Giveaway? {
    val url = runCatching { Url(giveawayUrl) }.getOrNull() ?: return null
    if (url.protocol != URLProtocol.HTTPS) return null
    val value = if (worthCents > 0) worthCents / 100.0 else null
    val numericId = (id ?: title).hashCode().let { if (it < 0) -it else it }
    return Giveaway(
        id = numericId,
        title = title,
        imageUrl = bannerImage ?: "",
        description = instructions ?: "Free on $storeName",
        platforms = platforms,
        endsAt = endsAt,
        worthUsd = value,
        claimUrl = giveawayUrl,
    )
}
