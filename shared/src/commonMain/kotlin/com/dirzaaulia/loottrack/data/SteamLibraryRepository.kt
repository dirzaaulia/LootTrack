package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.data.local.SteamDao
import com.dirzaaulia.loottrack.data.local.SteamOwnedGameEntity
import com.dirzaaulia.loottrack.model.SteamBacklogStats
import com.dirzaaulia.loottrack.network.SteamApi
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SteamOwnership(val appIds: Set<Int> = emptySet(), val steamId: String = "", val hideOwned: Boolean = false)

class SteamLibraryRepository(
    private val api: SteamApi,
    private val dao: SteamDao,
    private val preferences: PreferenceStorage,
) {
    private val mutex = Mutex()
    val ownership = combine(
        dao.observeOwnedGames(),
        preferences.observeString(HIDE_OWNED, "0"),
        preferences.observeString(LIBRARY_PROFILE, ""),
    ) { games, hide, profile ->
        SteamOwnership(games.map { it.appId }.toSet(), profile, hide == "1")
    }.catch { emit(SteamOwnership()) }

    val backlogStats = dao.observeOwnedGames().map { games ->
        if (games.isEmpty()) return@map SteamBacklogStats()
        val unplayed = games.filter { it.playtimeMinutes == 0 }
        val played = games.size - unplayed.size
        val totalMinutes = games.sumOf { it.playtimeMinutes.toLong() }
        val percentage = (unplayed.size.toFloat() / games.size * PERCENT_MULTIPLIER).toInt()
        SteamBacklogStats(
            totalOwned = games.size,
            unplayedCount = unplayed.size,
            playedCount = played,
            totalHoursPlayed = (totalMinutes / MINUTES_PER_HOUR).toInt(),
            backlogPercentage = percentage,
            randomUnplayedTitle = unplayed.randomOrNull()?.title,
        )
    }.catch { emit(SteamBacklogStats()) }

    suspend fun import(steamId: String): Result<Int> = boundaryResult {
        mutex.withLock {
            val games = api.getOwnedGames(steamId)
            dao.replaceOwnedGames(games.map { SteamOwnedGameEntity(it.appId, steamId, it.name, it.playtimeMinutes) })
            preferences.saveString(LIBRARY_PROFILE, steamId)
            games.size
        }
    }

    suspend fun hideOwned(hide: Boolean): Result<Unit> = boundaryResult {
        preferences.saveString(HIDE_OWNED, if (hide) "1" else "0")
    }
}

private const val PERCENT_MULTIPLIER = 100
private const val MINUTES_PER_HOUR = 60
private const val HIDE_OWNED = "steam_hide_owned"
private const val LIBRARY_PROFILE = "steam_library_profile"
