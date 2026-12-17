package com.dirzaaulia.loottrack.ui.giveaways

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dirzaaulia.loottrack.data.GiveawaysRepository
import com.dirzaaulia.loottrack.push.PushRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GiveawaysViewModel(private val repository: GiveawaysRepository, private val pushRepository: PushRepository) :
    ViewModel() {
    private var refreshStarted = false
    private val status = MutableStateFlow(GiveawaysUiState(isPushSupported = pushRepository.supported))
    private val events = Channel<GiveawaysUiEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    val uiState = combine(
        status,
        repository.giveaways.catch {
            status.update { it.copy(isLoading = false, refreshFailed = true) }
            emit(emptyList())
        },
        pushRepository.freebiesAlertsEnabled.catch { emit(false) },
    ) { state, games, pushEnabled ->
        state.copy(
            giveaways = games,
            isPushEnabled = pushEnabled,
            isPushSupported = pushRepository.supported,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GiveawaysUiState())

    init {
        refresh()
    }

    fun onAction(action: GiveawaysUiAction) {
        when (action) {
            GiveawaysUiAction.Refresh -> refresh()
            GiveawaysUiAction.Attribution -> open("https://lt.dirzaaulia.com")
            is GiveawaysUiAction.Claim -> open(action.giveaway.claimUrl)
            is GiveawaysUiAction.SelectFilter -> status.update { it.copy(selectedFilter = action.filter) }
            is GiveawaysUiAction.TogglePushAlerts -> togglePushAlerts(action.enabled)
        }
    }

    private fun togglePushAlerts(enabled: Boolean) {
        viewModelScope.launch {
            pushRepository.setFreebiesAlerts(enabled)
        }
    }

    private fun open(url: String) {
        viewModelScope.launch { events.send(GiveawaysUiEffect.OpenUrl(url)) }
    }

    private fun refresh() {
        if (status.value.isLoading && refreshStarted) return
        refreshStarted = true
        status.update { it.copy(isLoading = true, refreshFailed = false) }
        viewModelScope.launch {
            val result = repository.refresh()
            status.update { it.copy(isLoading = false, refreshFailed = result.isFailure) }
        }
    }
}
