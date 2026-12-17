package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.data.local.SteamDao
import com.dirzaaulia.loottrack.data.local.SteamDeckEntity
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.SteamDeckStatus
import com.dirzaaulia.loottrack.network.SteamApi
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SteamDeckRepository(
    private val api: SteamApi,
    private val dao: SteamDao,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    private val refreshLock = Mutex()
    val statuses = dao.observeDeckStatuses().map { rows ->
        rows.associate { it.appId to it.category.toDeckStatus() }
    }

    suspend fun refresh(deals: List<CheapSharkDeal>) {
        val appIds = deals.mapNotNull { it.steamAppId?.toIntOrNull()?.takeIf { id -> id > 0 } }.distinct()
        for (appId in appIds) {
            if (refresh(appId).isFailure) break
            delay(REQUEST_INTERVAL)
        }
    }

    suspend fun refresh(appId: Int): Result<SteamDeckStatus> = boundaryResult {
        refreshLock.withLock {
            val cached = dao.readDeckStatus(appId)
            if (cached != null && now() - cached.checkedAt in 0 until CACHE_TTL) {
                return@withLock cached.category.toDeckStatus()
            }
            val status = api.getDeckStatus(appId)
            dao.saveDeckStatus(SteamDeckEntity(appId, status.category, now()))
            status
        }
    }
}

private val CACHE_TTL = 7.days.inWholeMilliseconds
private val REQUEST_INTERVAL = 500.milliseconds

private fun Int.toDeckStatus(): SteamDeckStatus =
    SteamDeckStatus.entries.firstOrNull { it.category == this } ?: SteamDeckStatus.Unknown
