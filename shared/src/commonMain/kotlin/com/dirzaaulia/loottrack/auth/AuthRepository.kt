package com.dirzaaulia.loottrack.auth

import com.dirzaaulia.loottrack.data.boundaryResult
import kotlin.random.Random
import kotlin.time.Clock
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class AuthRepository(
    private val api: FirebaseAuthApi,
    private val storage: AuthSessionStorage,
    private val configuration: suspend () -> CloudConfiguration = ::loadCloudConfiguration,
) {
    private val mutex = Mutex()
    private val state = MutableStateFlow<AuthUser?>(null)
    val user = state.asStateFlow()
    private var session: AuthSessionDto? = null
    private var initialized = false

    suspend fun initialize(): Result<Unit> = boundaryResult {
        mutex.withLock { initializeLocked() }
    }

    suspend fun ensureGuestSession(): Result<Unit> = boundaryResult {
        mutex.withLock { initializeLocked() }
    }

    suspend fun signInSteam(credential: SteamCredential): Result<Unit> = boundaryResult {
        require(Regex("[0-9]{17}").matches(credential.steamId))
        mutex.withLock {
            val config = configuration().also { check(it.available && it.apiKey.isNotBlank()) }
            val signed = api.signInSteam(config, credential.customToken)
            require(signed.localId == "steam:${credential.steamId}")
            accept(signed, credential.steamId)
        }
    }

    private suspend fun accept(signed: SignInResponseDto, steamId: String? = null, anonymous: Boolean = false) {
        val account = api.account(configuration(), signed.idToken)
        require(account.localId == signed.localId)
        persist(
            AuthSessionDto(
                localId = signed.localId,
                idToken = signed.idToken,
                refreshToken = signed.refreshToken,
                expiresIn = signed.expiresIn,
                steamId = steamId,
                anonymous = anonymous,
            ).expiring(),
        )
        initialized = true
    }

    internal suspend fun identityToken(): Pair<AuthUser, String> = mutex.withLock {
        initializeLocked()
        val current = requireNotNull(session)
        if (!current.anonymous && current.expiresAt <= Clock.System.now().toEpochMilliseconds() + TOKEN_MARGIN_MILLIS) {
            refreshLocked()
        }
        val active = requireNotNull(session)
        AuthUser(active.localId, active.steamId, active.anonymous) to active.idToken
    }

    suspend fun signOut(): Result<Unit> = boundaryResult {
        withContext(NonCancellable) {
            mutex.withLock {
                storage.clear()
                session = null
                initialized = false
                initializeLocked()
            }
        }
    }

    private suspend fun initializeLocked() {
        if (initialized && session != null) return
        val raw = storage.read()
        if (raw != null) {
            session = runCatching { Json.decodeFromString<AuthSessionDto>(raw) }.getOrNull()
        }
        if (session == null) {
            persist(newDeviceSession())
        } else {
            state.value = session?.let { AuthUser(it.localId, it.steamId, it.anonymous) }
        }
        initialized = true
    }

    private suspend fun refreshLocked() {
        val current = requireNotNull(session)
        val config = configuration().also { check(it.available && it.apiKey.isNotBlank()) }
        val fresh = api.refresh(config, current.refreshToken)
        require(fresh.userId == current.localId)
        val account = api.account(config, fresh.idToken)
        require(account.localId == current.localId)
        persist(
            current.copy(
                idToken = fresh.idToken,
                refreshToken = fresh.refreshToken,
                expiresIn = fresh.expiresIn,
            ).expiring(),
        )
    }

    private suspend fun persist(value: AuthSessionDto) {
        require(value.localId.isNotBlank() && value.idToken.isNotBlank() && value.refreshToken.isNotBlank())
        withContext(NonCancellable) {
            storage.write(Json.encodeToString(value))
            session = value
            state.value = AuthUser(value.localId, value.steamId, value.anonymous)
        }
    }
}

private fun newDeviceSession(): AuthSessionDto {
    val hex = Random.Default.nextBytes(DEVICE_ID_BYTES).joinToString("") { byte ->
        (byte.toInt() and BYTE_MASK).toString(HEX_RADIX).padStart(2, '0')
    }
    val deviceUid = "device:$hex"
    return AuthSessionDto(
        localId = deviceUid,
        idToken = deviceUid,
        refreshToken = "device",
        expiresIn = MAX_TOKEN_SECONDS.toString(),
        expiresAt = Long.MAX_VALUE,
        anonymous = true,
    )
}

private fun AuthSessionDto.expiring() = copy(
    expiresAt = Clock.System.now().toEpochMilliseconds() +
        requireNotNull(expiresIn.toLongOrNull()).coerceIn(1, MAX_TOKEN_SECONDS) * MILLIS_PER_SECOND,
)

private const val DEVICE_ID_BYTES = 16
private const val BYTE_MASK = 0xFF
private const val HEX_RADIX = 16
private const val TOKEN_MARGIN_MILLIS = 60_000
private const val MAX_TOKEN_SECONDS = 3_600L
private const val MILLIS_PER_SECOND = 1_000
