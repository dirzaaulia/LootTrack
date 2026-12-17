package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.model.SavedAlert
import kotlin.time.Clock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class LegacyAlertDto(
    val gameId: String,
    val dealId: String,
    val gameTitle: String,
    val thumb: String,
    val targetPriceUsd: String,
    val initialSalePriceUsd: String,
    val userEmail: String,
    val createdAtTimestamp: Long = 0,
)

private val legacyAlertJson = Json { ignoreUnknownKeys = true }

internal fun decodeLegacyAlerts(value: String): List<SavedAlert> {
    val now = Clock.System.now().toEpochMilliseconds()
    return legacyAlertJson.decodeFromString<List<LegacyAlertDto>>(value)
        .mapIndexed { index, alert ->
            SavedAlert(
                gameId = alert.gameId,
                dealId = alert.dealId,
                gameTitle = alert.gameTitle,
                thumb = alert.thumb,
                targetPriceUsd = alert.targetPriceUsd,
                initialSalePriceUsd = alert.initialSalePriceUsd,
                userEmail = alert.userEmail,
                createdAtTimestamp = alert.createdAtTimestamp.takeIf { it > 0 } ?: (now - index),
            )
        }
}
