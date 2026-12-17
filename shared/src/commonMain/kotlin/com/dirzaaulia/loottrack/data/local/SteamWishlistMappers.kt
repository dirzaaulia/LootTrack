package com.dirzaaulia.loottrack.data.local

import com.dirzaaulia.loottrack.model.SteamWishlistGame

internal fun SteamWishlistEntity.toDomain() = SteamWishlistGame(
    appId, steamId, gameId, title, thumb, dealId, priceUsd, steamPriceUsd, storeId, checkedAt,
)

internal fun SteamWishlistGame.toEntity() = SteamWishlistEntity(
    appId, steamId, gameId, title, thumb, dealId, priceUsd, steamPriceUsd, storeId, checkedAt,
)
