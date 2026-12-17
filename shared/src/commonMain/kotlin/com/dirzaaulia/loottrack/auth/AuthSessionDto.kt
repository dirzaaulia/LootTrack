package com.dirzaaulia.loottrack.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AuthSessionDto(
    val localId: String = "",
    val idToken: String = "",
    val refreshToken: String = "",
    val expiresIn: String = "0",
    val expiresAt: Long = 0,
    val steamId: String? = null,
    val anonymous: Boolean = false,
)

@Serializable
internal data class SignInResponseDto(
    val localId: String = "",
    val idToken: String = "",
    val refreshToken: String = "",
    val expiresIn: String = "0",
)

@Serializable
internal data class RefreshTokenDto(
    @SerialName("id_token") val idToken: String = "",
    @SerialName("refresh_token") val refreshToken: String = "",
    @SerialName("expires_in") val expiresIn: String = "0",
    @SerialName("user_id") val userId: String = "",
)

@Serializable
internal data class AccountLookupDto(val users: List<AccountUserDto> = emptyList())

@Serializable
internal data class AccountUserDto(val localId: String = "")
