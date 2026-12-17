package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.model.PriceObservation
import com.dirzaaulia.loottrack.network.LootTrackApi
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val MAX_OBSERVATIONS = 120
private val historyRetention = 90.days
private val observationInterval = 1.hours

class PriceHistoryRepository(
    private val preferences: PreferenceStorage,
    private val api: LootTrackApi? = null,
    private val clock: Clock = Clock.System,
) {
    private val mutex = Mutex()

    fun observe(gameId: String) = flow {
        val local = decode(preferences.getString(key(gameId), "[]"))
        emit(local)

        if (api != null && gameId.isNotBlank()) {
            val remote = runCatching { api.getGamePriceHistory(gameId) }.getOrNull()
            if (!remote.isNullOrEmpty()) {
                val combined = (local + remote).distinctBy { it.observedAt }.sortedBy { it.observedAt }
                mutex.withLock {
                    preferences.saveString(
                        key(gameId),
                        Json.encodeToString(combined.takeLast(MAX_OBSERVATIONS).map {
                            CachedObservation(it.observedAt, it.priceUsd)
                        }),
                    )
                }
                emit(combined)
            }
        }
    }

    suspend fun record(gameId: String, deals: List<GameDealInfo>): Result<Unit> = boundaryResult {
        val price = deals.mapNotNull { it.price.toDoubleOrNull() }
            .filter { it.isFinite() && it >= 0 }.minOrNull() ?: return@boundaryResult
        require(gameId.isNotBlank())
        mutex.withLock {
            val now = clock.now().toEpochMilliseconds()
            val hour = now / observationInterval.inWholeMilliseconds
            val previous = decode(preferences.getString(key(gameId), "[]"))
            val points = previous.filter {
                it.observedAt in (now - historyRetention.inWholeMilliseconds)..now &&
                    it.observedAt / observationInterval.inWholeMilliseconds != hour
            } + PriceObservation(now, price)
            preferences.saveString(
                key(gameId),
                Json.encodeToString(
                    points.takeLast(MAX_OBSERVATIONS).map {
                        CachedObservation(it.observedAt, it.priceUsd)
                    },
                ),
            )
        }
    }

    private fun key(gameId: String) = "price_history_$gameId"

    private fun decode(value: String): List<PriceObservation> {
        val now = clock.now().toEpochMilliseconds()
        return runCatching { Json.decodeFromString<List<CachedObservation>>(value) }.getOrDefault(emptyList())
            .filter {
                it.priceUsd.isFinite() && it.priceUsd >= 0 &&
                    it.observedAt in (now - historyRetention.inWholeMilliseconds).coerceAtLeast(0)..now
            }
            .distinctBy { it.observedAt }
            .sortedBy { it.observedAt }
            .takeLast(MAX_OBSERVATIONS)
            .map { PriceObservation(it.observedAt, it.priceUsd) }
    }
}

@Serializable
private data class CachedObservation(val observedAt: Long, val priceUsd: Double)
