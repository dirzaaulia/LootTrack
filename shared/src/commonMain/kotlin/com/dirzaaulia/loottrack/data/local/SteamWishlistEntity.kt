package com.dirzaaulia.loottrack.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "steam_wishlist")
data class SteamWishlistEntity(
    @PrimaryKey val appId: Int,
    val steamId: String,
    val gameId: String?,
    val title: String,
    val thumb: String,
    val dealId: String?,
    val priceUsd: String?,
    val steamPriceUsd: String?,
    val storeId: String?,
    val checkedAt: Long,
)

@Entity(tableName = "steam_deck")
data class SteamDeckEntity(@PrimaryKey val appId: Int, val category: Int, val checkedAt: Long)

@Entity(tableName = "steam_owned_games")
data class SteamOwnedGameEntity(
    @PrimaryKey val appId: Int,
    val steamId: String,
    val title: String,
    val playtimeMinutes: Int,
)
