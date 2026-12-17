package com.dirzaaulia.loottrack.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SteamDao {
    @Query("SELECT * FROM steam_deck WHERE appId = :appId")
    suspend fun readDeckStatus(appId: Int): SteamDeckEntity?

    @Query("SELECT * FROM steam_deck")
    fun observeDeckStatuses(): Flow<List<SteamDeckEntity>>

    @Upsert
    suspend fun saveDeckStatus(status: SteamDeckEntity)

    @Query("SELECT * FROM steam_wishlist ORDER BY title, appId")
    fun observeWishlist(): Flow<List<SteamWishlistEntity>>

    @Query("SELECT * FROM steam_owned_games")
    fun observeOwnedGames(): Flow<List<SteamOwnedGameEntity>>

    @Query("DELETE FROM steam_owned_games")
    suspend fun clearOwnedGames()

    @Upsert
    suspend fun upsertOwnedGames(games: List<SteamOwnedGameEntity>)

    @Transaction
    suspend fun replaceOwnedGames(games: List<SteamOwnedGameEntity>) {
        clearOwnedGames()
        upsertOwnedGames(games)
    }

    @Query("DELETE FROM steam_wishlist")
    suspend fun clearWishlist()

    @Upsert
    suspend fun upsertWishlist(games: List<SteamWishlistEntity>)

    @Transaction
    suspend fun replaceWishlist(games: List<SteamWishlistEntity>) {
        clearWishlist()
        upsertWishlist(games)
    }
}
