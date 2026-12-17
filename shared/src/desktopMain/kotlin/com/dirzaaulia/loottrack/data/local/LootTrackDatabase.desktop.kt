package com.dirzaaulia.loottrack.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.nio.file.Files
import java.nio.file.Path
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual fun createLootTrackDatabase(dispatcher: CoroutineDispatcher): LootTrackDatabase {
    val directory = desktopDataDirectory()
    Files.createDirectories(directory)
    return Room.databaseBuilder<LootTrackDatabase>(directory.resolve("loottrack.db").toString())
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(dispatcher)
        .build()
}

private fun desktopDataDirectory(): Path {
    val home = System.getProperty("user.home")
    return when {
        System.getProperty("os.name").startsWith("Windows") ->
            Path.of(System.getenv("APPDATA") ?: home, "LootTrack")

        System.getProperty("os.name").startsWith("Mac") ->
            Path.of(home, "Library", "Application Support", "LootTrack")

        else -> Path.of(System.getenv("XDG_DATA_HOME") ?: "$home/.local/share", "loottrack")
    }
}

actual fun storageDispatcher(): CoroutineDispatcher = Dispatchers.IO
