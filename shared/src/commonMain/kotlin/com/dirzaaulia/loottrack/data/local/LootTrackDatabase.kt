package com.dirzaaulia.loottrack.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import kotlinx.coroutines.CoroutineDispatcher

@Database(
    entities = [
        DealEntity::class,
        StoreEntity::class,
        WatchlistEntity::class,
        PreferencesEntity::class,
        SteamDeckEntity::class,
        SteamWishlistEntity::class,
        OwnedAlertEntity::class,
        SteamOwnedGameEntity::class,
    ],
    version = 6,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
    ],
    exportSchema = true,
)
@ConstructedBy(LootTrackDatabaseConstructor::class)
abstract class LootTrackDatabase : RoomDatabase() {
    abstract fun dao(): LootTrackDao
    abstract fun steamDao(): SteamDao
    abstract fun ownedAlertsDao(): OwnedAlertsDao
}

@Suppress("KotlinNoActualForExpect")
expect object LootTrackDatabaseConstructor : RoomDatabaseConstructor<LootTrackDatabase> {
    override fun initialize(): LootTrackDatabase
}

expect fun createLootTrackDatabase(dispatcher: CoroutineDispatcher): LootTrackDatabase

expect fun storageDispatcher(): CoroutineDispatcher
