package com.dirzaaulia.loottrack.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SteamDeckResponseDto(val success: Int, val results: SteamDeckResultDto? = null)

@Serializable
internal data class SteamDeckResultDto(val appid: Int, @SerialName("resolved_category") val category: Int = 0)

@Serializable
internal data class SteamWishlistResponseDto(val response: SteamWishlistDto)

@Serializable
internal data class SteamWishlistDto(val items: List<SteamWishlistItemDto> = emptyList())

@Serializable
internal data class SteamWishlistItemDto(val appid: Int)
