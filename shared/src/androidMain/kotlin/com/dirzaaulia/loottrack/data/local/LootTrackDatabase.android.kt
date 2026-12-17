package com.dirzaaulia.loottrack.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dirzaaulia.loottrack.data.getAndroidContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual fun createLootTrackDatabase(dispatcher: CoroutineDispatcher): LootTrackDatabase {
    val context = requireNotNull(getAndroidContext()) { "Android context must be initialized" }
    return Room.databaseBuilder<LootTrackDatabase>(
        context = context,
        name = context.getDatabasePath("loottrack.db").absolutePath,
    ).setDriver(BundledSQLiteDriver()).setQueryCoroutineContext(dispatcher).build()
}

actual fun storageDispatcher(): CoroutineDispatcher = Dispatchers.IO
