package com.dirzaaulia.loottrack.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "deals", primaryKeys = ["queryKey", "dealId"])
data class DealEntity(
    val queryKey: String,
    val dealId: String,
    val page: Int,
    val position: Int,
    val cachedAt: Long,
    val gameId: String?,
    val title: String,
    val salePrice: String,
    val normalPrice: String,
    val savings: String,
    val dealRating: String,
    val thumb: String,
    val metacriticScore: String?,
    val steamRatingPercent: String?,
    val steamAppId: String? = null,
)

@Entity(tableName = "stores")
data class StoreEntity(@PrimaryKey val storeId: String, val storeName: String, val isActive: Int)

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val gameId: String,
    val dealId: String,
    val gameTitle: String,
    val thumb: String,
    val targetPriceUsd: String,
    val initialSalePriceUsd: String,
    val userEmail: String,
    val createdAtTimestamp: Long,
)

@Entity(tableName = "preferences")
data class PreferencesEntity(@PrimaryKey val id: Int = 0, val valuesJson: String)
