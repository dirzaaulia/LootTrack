package com.dirzaaulia.loottrack.ui.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dirzaaulia.loottrack.auth.AuthRepository
import com.dirzaaulia.loottrack.data.SteamLibraryRepository
import com.dirzaaulia.loottrack.data.SteamOwnership
import com.dirzaaulia.loottrack.data.SteamWishlistRepository
import com.dirzaaulia.loottrack.model.SteamProfileReference
import com.dirzaaulia.loottrack.network.SteamAccessException
import com.dirzaaulia.loottrack.ui.deals.components.dealClaimUrl
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WishlistViewModel(
    private val repository: SteamWishlistRepository,
    private val library: SteamLibraryRepository,
    private val auth: AuthRepository,
) : ViewModel() {
    private val state = MutableStateFlow(WishlistUiState())
    private val events = Channel<WishlistEffect>(Channel.BUFFERED)
    private var syncJob: Job? = null
    private var revision = 0
    val effects = events.receiveAsFlow()
    val uiState = combine(
        state,
        repository.games.onStart { emit(emptyList()) }.catch { emit(emptyList()) },
        library.ownership.onStart { emit(SteamOwnership()) },
        auth.user,
    ) { current, games, owned, user ->
        current.copy(
            games = games.filter { !owned.hideOwned || it.appId !in owned.appIds },
            ownedIds = owned.appIds,
            hideOwned = owned.hideOwned,
            librarySteamId = owned.steamId,
            connectedSteamId = user?.steamId,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WishlistUiState())

    fun onAction(action: WishlistAction) {
        when (action) {
            is WishlistAction.EditSteamId -> if (syncJob?.isActive != true) {
                state.update { it.copy(steamId = action.value.trim(), imported = null, profile = null) }
            }

            is WishlistAction.Claim -> open(dealClaimUrl(action.dealId))

            is WishlistAction.OpenSteam -> if (action.appId > 0) {
                open("https://store.steampowered.com/app/${action.appId}/")
            }

            is WishlistAction.HideOwned -> viewModelScope.launch {
                library.hideOwned(action.hide).onFailure(::failed)
            }

            WishlistAction.UseConnectedProfile -> auth.user.value?.steamId?.let {
                onAction(WishlistAction.EditSteamId(it))
            }

            WishlistAction.Sync -> resolve(libraryImport = false)

            WishlistAction.ImportLibrary -> resolve(libraryImport = true)

            WishlistAction.ConfirmProfile -> importConfirmed()

            WishlistAction.DismissProfile -> state.update { it.copy(profile = null) }

            WishlistAction.Cancel -> syncJob?.cancel()
        }
    }

    private fun resolve(libraryImport: Boolean) {
        if (syncJob?.isActive == true) return
        val reference = SteamProfileReference.parse(state.value.steamId) ?: return
        val submission = ++revision
        state.update { it.copy(isSyncing = true, hasError = false, accessError = null, libraryImport = libraryImport) }
        syncJob = viewModelScope.launch {
            try {
                repository.resolve(reference).onSuccess { profile ->
                    state.update { it.copy(profile = profile) }
                }.onFailure(::failed)
            } finally {
                if (submission == revision) state.update { it.copy(isSyncing = false) }
            }
        }
    }

    private fun importConfirmed() {
        if (syncJob?.isActive == true) return
        val profile = state.value.profile ?: return
        val importLibrary = state.value.libraryImport
        val submission = ++revision
        state.update {
            it.copy(
                profile = null,
                isSyncing = true,
                hasError = false,
                accessError = null,
                emptyOrPrivate = false,
                imported = null,
                processed = 0,
                total = 0,
            )
        }
        syncJob = viewModelScope.launch {
            try {
                if (importLibrary) {
                    library.import(profile.steamId).onSuccess { count ->
                        state.update { it.copy(imported = count) }
                    }.onFailure(::failed)
                } else {
                    repository.sync(profile.steamId) { processed, total ->
                        state.update { it.copy(processed = processed, total = total) }
                    }.onSuccess { result ->
                        state.update { it.copy(imported = result.imported, emptyOrPrivate = result.emptyOrPrivate) }
                    }.onFailure(::failed)
                }
            } finally {
                if (submission == revision) state.update { it.copy(isSyncing = false) }
            }
        }
    }

    private fun failed(error: Throwable) {
        state.update { it.copy(hasError = true, accessError = (error as? SteamAccessException)?.code) }
    }

    private fun open(url: String) {
        viewModelScope.launch { events.send(WishlistEffect.OpenUrl(url)) }
    }
}
