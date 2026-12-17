package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.data.local.SteamDao
import com.dirzaaulia.loottrack.data.local.toDomain
import com.dirzaaulia.loottrack.data.local.toEntity
import com.dirzaaulia.loottrack.domain.FilterCompliantContentUseCase
import com.dirzaaulia.loottrack.model.SteamProfileReference
import com.dirzaaulia.loottrack.model.SteamWishlistGame
import com.dirzaaulia.loottrack.network.LootTrackApi
import com.dirzaaulia.loottrack.network.SteamApi
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SteamWishlistRepository(
    private val steam: SteamApi,
    private val deals: LootTrackApi,
    private val dao: SteamDao,
    private val compliant: FilterCompliantContentUseCase,
) {
    private val syncLock = Mutex()
    val games = dao.observeWishlist().map { rows -> rows.map { it.toDomain() } }

    suspend fun resolve(reference: SteamProfileReference) = boundaryResult { steam.resolveProfile(reference) }

    suspend fun sync(steamId: String, onProgress: (Int, Int) -> Unit): Result<WishlistSyncResult> = boundaryResult {
        syncLock.withLock {
            val ids = steam.getWishlist(steamId)
            if (ids.isEmpty()) return@withLock WishlistSyncResult(emptyOrPrivate = true)
            val imported = mutableListOf<SteamWishlistGame>()
            ids.forEachIndexed { index, appId ->
                val match = deals.getSteamGame(appId)
                if (match == null || !compliant.isBlocked(match.title)) {
                    val detail = match?.let { deals.getGameDetails(it.gameId) }
                    imported += wishlistGame(steamId, appId, match, detail, Clock.System.now().toEpochMilliseconds())
                }
                onProgress(index + 1, ids.size)
                if (index < ids.lastIndex) delay(LOOKUP_INTERVAL)
            }
            currentCoroutineContext().ensureActive()
            dao.replaceWishlist(imported.map { it.toEntity() })
            WishlistSyncResult(total = ids.size, imported = imported.size)
        }
    }
}

private val LOOKUP_INTERVAL = 750.milliseconds

data class WishlistSyncResult(val total: Int = 0, val imported: Int = 0, val emptyOrPrivate: Boolean = false)
