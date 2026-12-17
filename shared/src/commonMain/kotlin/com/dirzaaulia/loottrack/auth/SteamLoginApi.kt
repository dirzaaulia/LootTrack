package com.dirzaaulia.loottrack.auth

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Url
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class SteamLoginApi(
    engine: HttpClientEngine,
    private val configuration: suspend () -> CloudConfiguration = ::loadCloudConfiguration,
) {
    private val client = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) { requestTimeoutMillis = 15_000 }
    }

    suspend fun signIn(openBrowser: (String) -> Unit): SteamCredential = withTimeout(180.seconds) {
        val base = configuration().also { check(it.available) }.backendUrl
        val started = client.post("$base/api/steam/auth/start").body<SteamLoginStartDto>()
        val url = Url(started.url)
        check(url.protocol.name == "https" && url.host == "steamcommunity.com" && url.encodedPath == "/openid/login")
        check(Regex("[a-f0-9]{64}").matches(started.state))
        openBrowser(started.url)
        var credential: SteamCredential? = null
        while (credential == null) {
            delay(3.seconds)
            val result = client.post("$base/api/steam/auth/result") {
                contentType(ContentType.Application.Json)
                setBody(mapOf("state" to started.state))
            }.body<SteamLoginResultDto>()
            check(result.status != "failed")
            if (result.status == "ready") {
                check(Regex("[0-9]{17}").matches(result.steamId) && result.customToken.isNotBlank())
                credential = SteamCredential(result.steamId, result.customToken)
            }
        }
        credential
    }
}

@Serializable
private data class SteamLoginStartDto(val state: String = "", val url: String = "")

@Serializable
private data class SteamLoginResultDto(val status: String = "", val steamId: String = "", val customToken: String = "")
