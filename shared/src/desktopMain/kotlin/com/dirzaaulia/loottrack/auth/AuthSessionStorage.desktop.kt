package com.dirzaaulia.loottrack.auth

import kotlinx.coroutines.CoroutineDispatcher

// Desktop sessions stay in memory until an OS credential-store integration is available.
actual fun createAuthSessionStorage(dispatcher: CoroutineDispatcher): AuthSessionStorage = MemoryAuthSessionStorage()
