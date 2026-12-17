package com.dirzaaulia.loottrack.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

// Keep the small database operations together instead of adding pass-through DAO layers.
@Suppress("TooManyFunctions")
@Dao
interface LootTrackDao {
    @Query("SELECT * FROM deals WHERE queryKey = :key ORDER BY position")
    fun observeDeals(key: String): Flow<List<DealEntity>>

    @Query("DELETE FROM deals WHERE queryKey = :key")
    suspend fun deleteDeals(key: String)

    @Query("DELETE FROM deals WHERE queryKey = :key AND page >= :page")
    suspend fun deletePagesFrom(key: String, page: Int)

    @Query("DELETE FROM deals WHERE cachedAt < :before")
    suspend fun expireDeals(before: Long)

    @Upsert
    suspend fun upsertDeals(deals: List<DealEntity>)

    @Transaction
    suspend fun replacePage(key: String, page: Int, deals: List<DealEntity>) {
        if (page == 0) deleteDeals(key) else deletePagesFrom(key, page)
        upsertDeals(deals)
    }

    @Query("SELECT * FROM stores WHERE isActive = 1 ORDER BY storeName")
    fun observeStores(): Flow<List<StoreEntity>>

    @Query("DELETE FROM stores")
    suspend fun deleteStores()

    @Upsert
    suspend fun upsertStores(stores: List<StoreEntity>)

    @Transaction
    suspend fun replaceStores(stores: List<StoreEntity>) {
        deleteStores()
        upsertStores(stores)
    }

    @Query("SELECT * FROM watchlist ORDER BY createdAtTimestamp DESC")
    fun observeWatchlist(): Flow<List<WatchlistEntity>>

    @Upsert
    suspend fun upsertWatchlist(alerts: List<WatchlistEntity>)

    @Query("DELETE FROM watchlist WHERE gameId = :gameId")
    suspend fun deleteAlert(gameId: String)

    @Query("SELECT * FROM preferences WHERE id = 0")
    suspend fun readPreferences(): PreferencesEntity?

    @Upsert
    suspend fun writePreferences(preferences: PreferencesEntity)
}
