package com.dirzaaulia.loottrack.push

import com.dirzaaulia.loottrack.auth.AuthRepository
import com.dirzaaulia.loottrack.data.PreferenceStorage
import com.dirzaaulia.loottrack.data.boundaryResult
import com.dirzaaulia.loottrack.network.AuthenticatedAlertsApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class PushRepository(
    private val auth: AuthRepository,
    private val api: AuthenticatedAlertsApi,
    private val preferences: PreferenceStorage,
    private val client: PushClient,
) {
    private val mutex = Mutex()
    private val state = MutableStateFlow(false)
    val enabled = state.asStateFlow()
    val supported: Boolean get() = client.supported
    private var lastToken: String? = null

    suspend fun initialize(): Result<Unit> = boundaryResult {
        auth.initialize().getOrThrow()
        state.value = preferences.getString(PUSH_ENABLED, "0") == "1"
    }

    suspend fun enable(): Result<Unit> = boundaryResult {
        mutex.withLock {
            check(client.supported)
            auth.initialize().getOrThrow()
            val token = requireNotNull(client.token())
            check(api.registerDevice(token))
            lastToken = token
            withContext(NonCancellable) {
                preferences.saveString(PUSH_ENABLED, "1")
                state.value = true
            }
        }
    }

    suspend fun syncToken(token: String? = null): Result<Unit> = boundaryResult {
        mutex.withLock {
            auth.initialize().getOrThrow()
            if (!state.value) return@withLock
            val current = token ?: client.token() ?: return@withLock
            check(api.registerDevice(current))
            lastToken = current
        }
    }

    suspend fun disable(): Result<Unit> = boundaryResult {
        mutex.withLock {
            withContext(NonCancellable) {
                preferences.saveString(PUSH_ENABLED, "0")
                state.value = false
            }
            try {
                if (client.supported) {
                    auth.initialize()
                    (lastToken ?: client.token())?.let { api.deleteDevice(it) }
                }
            } finally {
                withContext(NonCancellable) {
                    client.clear()
                    lastToken = null
                }
            }
        }
    }

    suspend fun deliverIfAllowed(uid: String, display: () -> Unit): Result<Boolean> = boundaryResult {
        mutex.withLock {
            auth.initialize().getOrThrow()
            val matches = auth.user.value?.uid == uid || uid.startsWith("device:")
            if (!matches || preferences.getString(PUSH_ENABLED, "0") != "1") return@withLock false
            display()
            true
        }
    }

    val freebiesAlertsEnabled: kotlinx.coroutines.flow.Flow<Boolean> =
        preferences.observeBoolean(FREEBIES_PUSH_ENABLED, false)

    suspend fun setFreebiesAlerts(enabled: Boolean): Result<Unit> = boundaryResult {
        if (client.supported) {
            if (enabled) {
                enable().getOrThrow()
                client.subscribeToTopic("freebies_global")
            } else {
                client.unsubscribeFromTopic("freebies_global")
            }
        }
        preferences.saveBoolean(FREEBIES_PUSH_ENABLED, enabled)
    }
}

private const val PUSH_ENABLED = "push_enabled"
private const val FREEBIES_PUSH_ENABLED = "freebies_push_enabled"
