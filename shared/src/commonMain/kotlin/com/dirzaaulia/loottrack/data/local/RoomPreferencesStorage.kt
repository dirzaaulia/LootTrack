package com.dirzaaulia.loottrack.data.local

import androidx.datastore.core.ReadScope
import androidx.datastore.core.Storage
import androidx.datastore.core.StorageConnection
import androidx.datastore.core.WriteScope
import androidx.datastore.core.okio.createSingleProcessCoordinator
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath

/** DataStore storage backed by SQLite, including persistent OPFS storage on the web. */
internal class RoomPreferencesStorage(private val dao: LootTrackDao) : Storage<Preferences> {
    override fun createConnection(): StorageConnection<Preferences> = Connection(dao)
}

private class Connection(private val dao: LootTrackDao) : StorageConnection<Preferences> {
    override val coordinator = createSingleProcessCoordinator("loottrack-preferences".toPath())
    private val mutex = Mutex()
    private var closed = false
    private val access = object : WriteScope<Preferences> {
        override suspend fun readData(): Preferences {
            val values = dao.readPreferences()?.valuesJson ?: "{}"
            val decoded = Json.decodeFromString<Map<String, String>>(values)
            return mutablePreferencesOf().apply {
                decoded.forEach { (key, value) -> this[stringPreferencesKey(key)] = value }
            }.toPreferences()
        }

        override suspend fun writeData(value: Preferences) {
            val encoded = value.asMap().entries.associate { it.key.name to (it.value as String) }
            dao.writePreferences(PreferencesEntity(valuesJson = Json.encodeToString(encoded)))
        }

        override fun close() = Unit
    }

    override suspend fun <R> readScope(block: suspend ReadScope<Preferences>.(Boolean) -> R): R = mutex.withLock {
        check(!closed)
        block(access, true)
    }

    override suspend fun writeScope(block: suspend WriteScope<Preferences>.() -> Unit) {
        mutex.withLock {
            check(!closed)
            block(access)
        }
    }

    override fun close() {
        closed = true
    }
}
