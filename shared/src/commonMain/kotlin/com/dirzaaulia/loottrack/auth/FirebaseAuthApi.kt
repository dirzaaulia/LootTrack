package com.dirzaaulia.loottrack.auth

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Parameters
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class FirebaseAuthApi(engine: HttpClientEngine) {
    private val client = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) { requestTimeoutMillis = 15_000 }
    }

    internal suspend fun signInSteam(config: CloudConfiguration, customToken: String) =
        client.post(endpoint("signInWithCustomToken")) {
            parameter("key", config.apiKey)
            contentType(ContentType.Application.Json)
            setBody(
                buildJsonObject {
                    put("token", customToken)
                    put("returnSecureToken", true)
                },
            )
        }.body<SignInResponseDto>()

    internal suspend fun refresh(config: CloudConfiguration, refreshToken: String) = client.submitForm(
        url = "https://securetoken.googleapis.com/v1/token?key=${config.apiKey}",
        formParameters = Parameters.build {
            append("grant_type", "refresh_token")
            append("refresh_token", refreshToken)
        },
    ).body<RefreshTokenDto>()

    internal suspend fun account(config: CloudConfiguration, token: String) = client.post(endpoint("lookup")) {
        parameter("key", config.apiKey)
        contentType(ContentType.Application.Json)
        setBody(buildJsonObject { put("idToken", token) })
    }.body<AccountLookupDto>().users.single()

    private fun endpoint(action: String) = "https://identitytoolkit.googleapis.com/v1/accounts:$action"
}
