package com.dirzaaulia.loottrack.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class CurrencyApi(engine: HttpClientEngine) {
    private val client = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }
    }

    /** An empty map means rates are unavailable; callers must not invent a conversion. */
    suspend fun getUsdExchangeRates(): Map<String, Double> = try {
        rates("https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json")
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        try {
            rates("https://latest.currency-api.pages.dev/v1/currencies/usd.json")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private suspend fun rates(url: String): Map<String, Double> =
        client.get(url).body<CurrencyResponseDto>().usd.filterValues { it.isFinite() && it > 0 }
}

@Serializable
private data class CurrencyResponseDto(val usd: Map<String, Double> = emptyMap())
