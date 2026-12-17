package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.auth.AuthRepository
import com.dirzaaulia.loottrack.auth.AuthUser
import com.dirzaaulia.loottrack.auth.CloudConfiguration
import com.dirzaaulia.loottrack.auth.loadCloudConfiguration
import com.dirzaaulia.loottrack.data.boundaryResult
import com.dirzaaulia.loottrack.model.SavedAlert
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class AuthenticatedAlertsApi(
    engine: HttpClientEngine,
    private val auth: AuthRepository,
    private val configuration: suspend () -> CloudConfiguration = ::loadCloudConfiguration,
) : AlertRemote {
    override val user = auth.user
    private val client = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) { requestTimeoutMillis = 15_000 }
    }

    override suspend fun register(alert: SavedAlert): AuthUser? = boundaryResult {
        val (owner, token) = auth.identityToken()
        val ok = post(
            path = "alerts/register",
            idToken = token,
            payload = mapOf(
                "gameId" to alert.gameId,
                "targetPriceUsd" to alert.targetPriceUsd,
            ),
        )
        if (ok) owner else null
    }.getOrNull()

    override suspend fun delete(alert: SavedAlert): Boolean = boundaryResult {
        val (_, token) = auth.identityToken()
        post("alerts/delete", token, mapOf("gameId" to alert.gameId))
    }.getOrDefault(false)

    suspend fun registerDevice(token: String): Boolean =
        post("devices/register", auth.identityToken().second, mapOf("token" to token))

    suspend fun deleteDevice(token: String): Boolean =
        post("devices/delete", auth.identityToken().second, mapOf("token" to token))

    private suspend fun post(path: String, idToken: String, payload: Map<String, String>): Boolean {
        val config = configuration().also { check(it.available) }
        return client.post("${config.backendUrl}/api/$path") {
            bearerAuth(idToken)
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body<BackendResponseDto>().success
    }
}

@Serializable
private data class BackendResponseDto(val success: Boolean = false)
