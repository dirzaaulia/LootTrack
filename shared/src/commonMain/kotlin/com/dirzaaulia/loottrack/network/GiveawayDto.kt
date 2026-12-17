package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.model.Giveaway
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GiveawayDto(
    val id: Int,
    val title: String,
    val worth: String = "N/A",
    val image: String = "",
    val description: String = "",
    val platforms: String = "",
    @SerialName("end_date") val endDate: String = "N/A",
    @SerialName("open_giveaway_url") val claimUrl: String = "",
    val status: String = "Active",
    val type: String = "Game",
)

internal fun GiveawayDto.toDomain(): Giveaway? {
    val url = runCatching { Url(claimUrl) }.getOrNull() ?: return null
    if (url.protocol != URLProtocol.HTTPS) return null
    if (!status.equals("Active", true) || !type.equals("Game", true) || title.isBlank()) return null
    val value = worth.removePrefix("$").replace(",", "").toDoubleOrNull()
        ?.takeIf { it.isFinite() && it >= 0 }
    return Giveaway(
        id,
        title,
        image,
        description,
        platforms,
        endDate.takeUnless { it == "N/A" },
        value,
        claimUrl,
    )
}
