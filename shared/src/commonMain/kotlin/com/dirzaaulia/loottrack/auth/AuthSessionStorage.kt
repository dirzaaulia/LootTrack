package com.dirzaaulia.loottrack.auth

import kotlinx.coroutines.CoroutineDispatcher

interface AuthSessionStorage {
    suspend fun read(): String?
    suspend fun write(value: String)
    suspend fun clear()
}

internal class MemoryAuthSessionStorage : AuthSessionStorage {
    private var value: String? = null
    override suspend fun read(): String? = value
    override suspend fun write(value: String) {
        this.value = value
    }
    override suspend fun clear() {
        value = null
    }
}

expect fun createAuthSessionStorage(dispatcher: CoroutineDispatcher): AuthSessionStorage
