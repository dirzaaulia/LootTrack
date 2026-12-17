package com.dirzaaulia.loottrack.data.local

import androidx.room3.Entity
import com.dirzaaulia.loottrack.model.SavedAlert

@Entity(tableName = "owned_alerts", primaryKeys = ["ownerUid", "gameId"])
data class OwnedAlertEntity(
    val ownerUid: String,
    val gameId: String,
    val dealId: String,
    val gameTitle: String,
    val thumb: String,
    val targetPriceUsd: String,
    val initialSalePriceUsd: String,
    val userEmail: String,
    val createdAtTimestamp: Long,
)

internal fun OwnedAlertEntity.toDomain() = SavedAlert(
    gameId, dealId, gameTitle, thumb, targetPriceUsd, initialSalePriceUsd, userEmail, createdAtTimestamp, ownerUid,
)

internal fun SavedAlert.toOwnedEntity() = OwnedAlertEntity(
    requireNotNull(ownerUid), gameId, dealId, gameTitle, thumb,
    targetPriceUsd, initialSalePriceUsd, userEmail, createdAtTimestamp,
)
