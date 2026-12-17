package com.dirzaaulia.loottrack.auth

import kotlinx.coroutines.CoroutineDispatcher

// Authentication tokens are never written to browser localStorage or IndexedDB.
actual fun createAuthSessionStorage(dispatcher: CoroutineDispatcher): AuthSessionStorage = MemoryAuthSessionStorage()
