package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.auth.CloudConfiguration
import com.dirzaaulia.loottrack.auth.loadCloudConfiguration
import com.dirzaaulia.loottrack.model.SteamDeckStatus
import com.dirzaaulia.loottrack.model.SteamOwnedGame
import com.dirzaaulia.loottrack.model.SteamProfile
import com.dirzaaulia.loottrack.model.SteamProfileReference
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

private const val HTTP_SUCCESS_MIN = 200
private const val HTTP_SUCCESS_MAX = 299

class SteamApi(
    engine: HttpClientEngine,
    private val configuration: suspend () -> CloudConfiguration = ::loadCloudConfiguration,
) {
    private val client = HttpClient(engine) {
        expectSuccess = true
        if (supportsCustomUserAgent) {
            install(UserAgent) { agent = LOOTTRACK_USER_AGENT }
        }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) { requestTimeoutMillis = 15_000 }
    }

    suspend fun getDeckStatus(appId: Int): SteamDeckStatus {
        require(appId > 0)
        val result = get(
            "https://store.steampowered.com/saleaction/ajaxgetdeckappcompatibilityreport",
            "deck",
            "nAppID",
            appId.toString(),
        ).body<SteamDeckResponseDto>()
        check(result.success == 1 && result.results?.appid == appId) { "Steam Deck report unavailable" }
        return SteamDeckStatus.entries.firstOrNull { it.category == result.results.category }
            ?: SteamDeckStatus.Unknown
    }

    suspend fun getWishlist(steamId: String): List<Int> {
        require(Regex("[0-9]{17}").matches(steamId))
        val result = get(
            "https://api.steampowered.com/IWishlistService/GetWishlist/v1/",
            "wishlist",
            "steamid",
            steamId,
        ).body<SteamWishlistResponseDto>()
        check(result.response.items.all { it.appid > 0 }) { "Invalid Steam wishlist response" }
        return result.response.items.map { it.appid }.distinct()
    }

    suspend fun resolveProfile(reference: SteamProfileReference): SteamProfile {
        val result = directory("profile", mapOf("steamId" to reference.steamId, "vanity" to reference.vanity))
            .body<SteamProfileDto>()
        require(Regex("[0-9]{17}").matches(result.steamId))
        require(reference.steamId.isBlank() || reference.steamId == result.steamId)
        return result.toDomain()
    }

    suspend fun getOwnedGames(steamId: String): List<SteamOwnedGame> {
        require(Regex("[0-9]{17}").matches(steamId))
        val result = directory("library", mapOf("steamId" to steamId)).body<SteamLibraryDto>()
        require(result.steamId == steamId && result.games.all { it.appid > 0 && it.playtimeMinutes >= 0 })
        return result.games.distinctBy { it.appid }.map { it.toDomain() }
    }

    private suspend fun directory(path: String, payload: Map<String, String>) =
        client.post("${configuration().backendUrl}/api/steam/$path") {
            expectSuccess = false
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.also { response ->
            if (response.status.value !in HTTP_SUCCESS_MIN..HTTP_SUCCESS_MAX) {
                throw SteamAccessException(response.body<SteamErrorDto>().code)
            }
        }

    private suspend fun get(url: String, route: String, key: String, value: String) = try {
        client.get(url) { parameter(key, value) }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        client.get("${configuration().backendUrl}/api/steam/$route") {
            parameter(key, value)
        }
    }
}
