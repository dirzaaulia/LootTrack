package com.dirzaaulia.loottrack.ui.desktop

import com.dirzaaulia.loottrack.data.AlertsRepository
import com.dirzaaulia.loottrack.data.DealsRepository
import com.dirzaaulia.loottrack.model.SavedAlert
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive

internal suspend fun monitorDesktopAlerts(
    alerts: AlertsRepository,
    deals: DealsRepository,
    notify: suspend (SavedAlert, Double) -> Unit,
) {
    val notified = mutableSetOf<String>()
    alerts.savedAlerts.collectLatest { saved ->
        notified.retainAll(saved.map { it.notificationKey() }.toSet())
        while (currentCoroutineContext().isActive) {
            for (alert in saved) {
                currentCoroutineContext().ensureActive()
                if (alert.notificationKey() in notified) continue
                qualifyingDesktopPrice(alert, deals)?.let { price ->
                    notify(alert, price)
                    notified.add(alert.notificationKey())
                }
            }
            delay(15.minutes)
        }
    }
}

private suspend fun qualifyingDesktopPrice(alert: SavedAlert, repository: DealsRepository): Double? {
    val target = alert.targetPriceUsd.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 } ?: return null
    val detail = repository.getGameDetails(alert.gameId).getOrNull() ?: return null
    return detail.deals.mapNotNull { it.price.toDoubleOrNull()?.takeIf { value -> value.isFinite() && value >= 0 } }
        .minOrNull()?.takeIf { it <= target }
}

private fun SavedAlert.notificationKey(): String = "$gameId:$targetPriceUsd:$createdAtTimestamp"
