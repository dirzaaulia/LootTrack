package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.model.SteamGameMatch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CheapSharkSteamGameDto(
    @SerialName("steamAppID") val steamAppId: String? = null,
    @SerialName("gameID") val gameId: String,
    val external: String,
    val thumb: String = "",
)

internal fun CheapSharkSteamGameDto.toDomain(appId: Int): SteamGameMatch? = takeIf {
    steamAppId?.toIntOrNull() == appId && gameId.isNotBlank() &&
        gameId.all(Char::isDigit) && external.isNotBlank()
}?.let { SteamGameMatch(appId, gameId, external, thumb) }
