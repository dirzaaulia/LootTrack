package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.model.SteamOwnedGame
import com.dirzaaulia.loottrack.model.SteamProfile
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SteamProfileDto(val steamId: String = "", val name: String = "", val avatarUrl: String = "")

@Serializable
internal data class SteamLibraryDto(val steamId: String = "", val games: List<SteamOwnedGameDto> = emptyList())

@Serializable
internal data class SteamOwnedGameDto(
    val appid: Int,
    val name: String = "",
    @SerialName("playtime_forever") val playtimeMinutes: Int = 0,
)

@Serializable
internal data class SteamErrorDto(val code: String = "STEAM_UNAVAILABLE")

internal fun SteamProfileDto.toDomain() = SteamProfile(steamId, name, avatarUrl)
internal fun SteamOwnedGameDto.toDomain() = SteamOwnedGame(appid, name, playtimeMinutes)

class SteamAccessException(val code: String) : Exception(code)
