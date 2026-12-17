package com.dirzaaulia.loottrack.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.web.WebWorkerSQLiteDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.w3c.dom.Worker

actual fun createLootTrackDatabase(dispatcher: CoroutineDispatcher): LootTrackDatabase =
    Room.databaseBuilder<LootTrackDatabase>("loottrack.db")
        .setDriver(WebWorkerSQLiteDriver(createSqliteWorker()))
        .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
        .setQueryCoroutineContext(dispatcher)
        .build()

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun createSqliteWorker(): Worker =
    js("""new Worker(new URL("loottrack-sqlite-worker/worker.js", import.meta.url), {type: "module"})""")

actual fun storageDispatcher(): CoroutineDispatcher = Dispatchers.Default
