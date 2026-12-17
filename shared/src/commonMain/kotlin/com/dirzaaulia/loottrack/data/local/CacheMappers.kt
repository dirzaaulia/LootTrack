package com.dirzaaulia.loottrack.data.local

import com.dirzaaulia.loottrack.data.DEALS_PAGE_SIZE
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.FilterOptions
import com.dirzaaulia.loottrack.model.SavedAlert
import kotlinx.serialization.json.Json

internal fun dealQueryKey(query: String, filter: FilterOptions): String = Json.encodeToString(
    listOf(
        query.ifBlank { filter.queryTitle }.trim(),
        filter.sortBy,
        filter.lowerPriceStr,
        filter.upperPriceStr,
        filter.minSteamRating?.toString().orEmpty(),
        filter.minMetacritic?.toString().orEmpty(),
        filter.selectedStoreId.orEmpty(),
        filter.onSaleOnly.toString(),
    ),
)

internal fun DealEntity.toDomain() = CheapSharkDeal(
    dealId, gameId, title, salePrice, normalPrice, savings, dealRating,
    thumb, metacriticScore, steamRatingPercent, steamAppId,
)

internal fun CheapSharkDeal.toEntity(key: String, page: Int, index: Int, now: Long) = DealEntity(
    queryKey = key, dealId = dealId, page = page, position = page * DEALS_PAGE_SIZE + index, cachedAt = now,
    gameId = gameId, title = title, salePrice = salePrice, normalPrice = normalPrice,
    savings = savings, dealRating = dealRating, thumb = thumb,
    metacriticScore = metacriticScore, steamRatingPercent = steamRatingPercent, steamAppId = steamAppId,
)

internal fun StoreEntity.toDomain() = CheapSharkStore(storeId, storeName, isActive)

internal fun CheapSharkStore.toEntity() = StoreEntity(storeId, storeName, isActive)

internal fun WatchlistEntity.toDomain() = SavedAlert(
    gameId,
    dealId,
    gameTitle,
    thumb,
    targetPriceUsd,
    initialSalePriceUsd,
    userEmail,
    createdAtTimestamp,
)

internal fun SavedAlert.toEntity() = WatchlistEntity(
    gameId,
    dealId,
    gameTitle,
    thumb,
    targetPriceUsd,
    initialSalePriceUsd,
    userEmail,
    createdAtTimestamp,
)
