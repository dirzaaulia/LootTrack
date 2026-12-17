package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.auth.CloudConfiguration
import com.dirzaaulia.loottrack.auth.loadCloudConfiguration
import com.dirzaaulia.loottrack.data.DEALS_PAGE_SIZE
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.CheapSharkGameDetail
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.Giveaway
import com.dirzaaulia.loottrack.model.PriceObservation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class LootTrackApi(
    engine: HttpClientEngine,
    private val configuration: suspend () -> CloudConfiguration = ::loadCloudConfiguration,
) {
    private val client = HttpClient(engine) {
        expectSuccess = true
        if (supportsCustomUserAgent) {
            install(UserAgent) { agent = LOOTTRACK_USER_AGENT }
        }
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }
    }

    suspend fun getStores(): List<CheapSharkStore> {
        val config = configuration().also { check(it.available) }
        val response = client.get("${config.backendUrl}/api/v1/stores")
            .body<LootTrackStoresResponse>()
        return response.stores.map { it.toDomain() }
    }

    suspend fun searchDeals(
        query: String? = null,
        sortBy: String = "Deal Rating",
        lowerPrice: Int? = null,
        upperPrice: Int? = null,
        steamRating: Int? = null,
        metacritic: Int? = null,
        storeId: String? = null,
        onSale: Boolean? = null,
        pageNumber: Int = 0,
        pageSize: Int = DEALS_PAGE_SIZE,
    ): List<CheapSharkDeal> {
        val config = configuration().also { check(it.available) }
        val backendSort = when (sortBy.lowercase()) {
            "savings", "discount" -> "discount"
            "price", "price_asc" -> "price_asc"
            "metacritic" -> "metacritic"
            else -> "score"
        }

        val response = client.get("${config.backendUrl}/api/v1/deals") {
            query?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
            storeId?.takeIf { it.isNotBlank() }?.let { parameter("store", it) }
            upperPrice?.let { parameter("maxPrice", it * 100) }
            parameter("sortBy", backendSort)
            parameter("limit", pageSize)
            parameter("offset", pageNumber * pageSize)
            if (onSale == true) parameter("minDiscount", 10)
        }.body<LootTrackDealsResponse>()

        return response.deals.map { it.toDomain() }
    }

    suspend fun getGameDetails(gameId: String): CheapSharkGameDetail? {
        val config = configuration().also { check(it.available) }
        val response = client.get("${config.backendUrl}/api/v1/games/$gameId/deals")
            .body<LootTrackGameDealsResponse>()
        return if (response.deals.isNotEmpty()) response.toDomain() else null
    }

    suspend fun getSteamGame(appId: Int): com.dirzaaulia.loottrack.model.SteamGameMatch? {
        val config = configuration().also { check(it.available) }
        val response = runCatching {
            client.get("${config.backendUrl}/api/v1/deals") {
                parameter("search", appId.toString())
                parameter("limit", 1)
            }.body<LootTrackDealsResponse>()
        }.getOrNull() ?: return null

        val deal = response.deals.firstOrNull() ?: return null
        return com.dirzaaulia.loottrack.model.SteamGameMatch(
            appId = appId,
            gameId = deal.gameId,
            title = deal.gameTitle,
            thumb = deal.bannerImage ?: "",
        )
    }

    suspend fun getGamePriceHistory(gameId: String): List<PriceObservation> {
        val config = configuration().also { check(it.available) }
        val response = client.get("${config.backendUrl}/api/v1/games/$gameId/history")
            .body<LootTrackHistoryResponse>()
        return response.history.map { it.toDomain() }
    }

    suspend fun getFreebies(): List<Giveaway> {
        val config = configuration().also { check(it.available) }
        val response = client.get("${config.backendUrl}/api/v1/freebies")
            .body<LootTrackFreebiesResponse>()
        return response.freebies.mapNotNull { it.toDomain() }
    }
}
