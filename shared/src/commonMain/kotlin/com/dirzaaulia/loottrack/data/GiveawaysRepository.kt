package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.domain.FilterCompliantContentUseCase
import com.dirzaaulia.loottrack.model.Giveaway
import com.dirzaaulia.loottrack.network.LootTrackApi
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class CachedGiveaway(
    val id: Int,
    val title: String,
    val imageUrl: String,
    val description: String,
    val platforms: String,
    val endsAt: String?,
    val worthUsd: Double?,
    val claimUrl: String,
)

class GiveawaysRepository(
    private val api: LootTrackApi,
    private val preferences: PreferenceStorage,
    private val compliant: FilterCompliantContentUseCase,
) {
    private val mutex = Mutex()
    val giveaways = preferences.observeString("giveaways_cache", "[]").map { encoded ->
        runCatching {
            Json.decodeFromString<List<CachedGiveaway>>(encoded).map {
                Giveaway(
                    id = it.id,
                    title = it.title,
                    imageUrl = it.imageUrl,
                    description = it.description,
                    platforms = it.platforms,
                    endsAt = it.endsAt,
                    worthUsd = it.worthUsd,
                    claimUrl = it.claimUrl,
                )
            }
        }.getOrDefault(emptyList())
            .filterNot { compliant.isBlocked(it.title) }
            .distinctBy { it.id }
    }

    suspend fun refresh(): Result<Unit> = boundaryResult {
        val freebies = api.getFreebies()
        mutex.withLock {
            val cached = freebies.map {
                CachedGiveaway(
                    id = it.id,
                    title = it.title,
                    imageUrl = it.imageUrl,
                    description = it.description,
                    platforms = it.platforms,
                    endsAt = it.endsAt,
                    worthUsd = it.worthUsd,
                    claimUrl = it.claimUrl,
                )
            }
            preferences.saveString("giveaways_cache", Json.encodeToString(cached))
        }
    }
}

