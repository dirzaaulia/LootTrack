package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.data.local.LootTrackDao
import com.dirzaaulia.loottrack.data.local.OwnedAlertsDao
import com.dirzaaulia.loottrack.data.local.toDomain
import com.dirzaaulia.loottrack.data.local.toEntity
import com.dirzaaulia.loottrack.data.local.toOwnedEntity
import com.dirzaaulia.loottrack.model.AppCurrency
import com.dirzaaulia.loottrack.model.SavedAlert
import com.dirzaaulia.loottrack.network.AlertRemote
import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@OptIn(ExperimentalCoroutinesApi::class)
class AlertsRepository(
    private val api: AlertRemote,
    private val preferences: PreferenceStorage,
    private val dao: LootTrackDao,
    private val owned: OwnedAlertsDao,
) {
    private val mutex = Mutex()
    private val ownedAlerts = api.user.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else owned.observe(user.uid)
    }
    val savedAlerts = combine(dao.observeWatchlist(), ownedAlerts) { legacy, authenticated ->
        (authenticated.map { it.toDomain() } + legacy.map { it.toDomain() }).distinctBy { it.gameId }
    }
    val settings = preferences.settings

    suspend fun selectCurrency(currency: AppCurrency): Result<Unit> = boundaryResult {
        preferences.saveString("selected_currency", currency.code)
    }

    suspend fun migrateWatchlist(): Result<Unit> = boundaryResult {
        mutex.withLock {
            if (preferences.getString("watchlist_migrated", "") == "1") return@withLock
            val legacy = preferences.getString("saved_alerts_json", "[]")
            dao.upsertWatchlist(decodeLegacyAlerts(legacy).map { it.toEntity() })
            preferences.saveString("watchlist_migrated", "1")
            preferences.saveString("saved_alerts_json", "[]")
        }
    }

    suspend fun register(alert: SavedAlert): Boolean = boundaryResult {
        mutex.withLock {
            val owner = api.register(alert) ?: return@withLock false
            val saved = alert.copy(
                userEmail = "",
                ownerUid = owner.uid,
                createdAtTimestamp = Clock.System.now().toEpochMilliseconds(),
            )
            owned.save(saved.toOwnedEntity())
            true
        }
    }.getOrDefault(false)

    suspend fun delete(alert: SavedAlert): Boolean = boundaryResult {
        mutex.withLock {
            val uid = alert.ownerUid
            if (uid == null) {
                dao.deleteAlert(alert.gameId)
            } else {
                if (!api.delete(alert)) return@withLock false
                owned.delete(uid, alert.gameId)
            }
            true
        }
    }.getOrDefault(false)
}
