package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.data.local.LootTrackDao
import com.dirzaaulia.loottrack.data.local.dealQueryKey
import com.dirzaaulia.loottrack.data.local.toDomain
import com.dirzaaulia.loottrack.data.local.toEntity
import com.dirzaaulia.loottrack.model.FilterOptions
import com.dirzaaulia.loottrack.network.CurrencyApi
import com.dirzaaulia.loottrack.network.LootTrackApi
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class DealsRepository(
    private val api: LootTrackApi,
    private val currencyApi: CurrencyApi,
    private val dao: LootTrackDao,
    private val preferences: PreferenceStorage,
) {
    val stores = dao.observeStores().map { stores -> stores.map { it.toDomain() } }

    fun observeDeals(query: String, filter: FilterOptions) = dao.observeDeals(dealQueryKey(query, filter)).map { rows ->
        rows.map { it.toDomain() }.withinPriceRange(filter)
    }

    suspend fun getDeals(query: String, filter: FilterOptions, page: Int) = api.searchDeals(
        query = query.ifBlank { filter.queryTitle }.ifBlank { null },
        sortBy = filter.sortBy,
        lowerPrice = filter.lowerPriceStr.toDoubleOrNull()?.let { floor(it).toInt() },
        upperPrice = filter.upperPriceStr.toDoubleOrNull()?.let { ceil(it).toInt() },
        steamRating = filter.minSteamRating,
        metacritic = filter.minMetacritic,
        storeId = filter.selectedStoreId,
        onSale = true.takeIf { filter.onSaleOnly },
        pageNumber = page,
    ).also { deals ->
        val key = dealQueryKey(query, filter)
        val now = Clock.System.now().toEpochMilliseconds()
        dao.replacePage(key, page, deals.mapIndexed { index, deal -> deal.toEntity(key, page, index, now) })
        dao.expireDeals(now - 7.days.inWholeMilliseconds)
    }

    suspend fun refreshStores(): Result<Unit> = boundaryResult {
        dao.replaceStores(api.getStores().filter { it.isActive == 1 }.map { it.toEntity() })
    }

    suspend fun getExchangeRates(): Result<Map<String, Double>> = boundaryResult {
        val fresh = currencyApi.getUsdExchangeRates()
        val now = Clock.System.now().toEpochMilliseconds()
        if (fresh.isNotEmpty()) {
            preferences.saveString("exchange_rates", Json.encodeToString(fresh))
            preferences.saveString("exchange_rates_at", now.toString())
            return@boundaryResult fresh
        }
        val cachedAt = preferences.getString("exchange_rates_at", "0").toLongOrNull() ?: 0
        if (now - cachedAt > 1.days.inWholeMilliseconds) return@boundaryResult emptyMap()
        Json.decodeFromString(preferences.getString("exchange_rates", "{}"))
    }

    suspend fun getGameDetails(gameId: String) = boundaryResult { api.getGameDetails(gameId) }
}

internal const val DEALS_PAGE_SIZE = 20
