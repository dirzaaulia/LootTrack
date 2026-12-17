package com.dirzaaulia.loottrack.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dirzaaulia.loottrack.data.DealsRepository
import com.dirzaaulia.loottrack.data.PriceHistoryRepository
import com.dirzaaulia.loottrack.data.SteamDeckRepository
import com.dirzaaulia.loottrack.domain.FilterCompliantContentUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class GameDetailViewModel(
    private val repository: DealsRepository,
    private val history: PriceHistoryRepository,
    private val compliant: FilterCompliantContentUseCase,
    private val deck: SteamDeckRepository,
) : ViewModel() {
    private val request = MutableStateFlow(DetailRequest())
    private var isClosing = false
    private val events = Channel<GameDetailEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    val uiState = request.flatMapLatest { selected ->
        val id = selected.gameId.orEmpty()
        combine(
            load(id),
            history.observe(id).catch { emit(emptyList()) },
            deck.statuses.catch { emit(emptyMap()) },
        ) { state, points, statuses ->
            state.copy(history = points, deckStatus = statuses[state.detail?.info?.steamAppId?.toIntOrNull()])
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameDetailUiState())

    fun onAction(action: GameDetailAction) {
        when (action) {
            is GameDetailAction.Load -> {
                isClosing = false
                request.value = DetailRequest(action.gameId)
            }

            is GameDetailAction.Claim -> emitEffect(GameDetailEffect.Claim(action.dealId))

            GameDetailAction.Retry -> request.update { it.copy(revision = it.revision + 1) }

            GameDetailAction.Share -> emitEffect(GameDetailEffect.Share)

            GameDetailAction.SetAlert -> close(GameDetailEffect.SetAlert)

            GameDetailAction.Dismiss -> close(GameDetailEffect.Dismiss)

            GameDetailAction.Clear -> request.value = DetailRequest()
        }
    }

    private fun load(id: String) = flow {
        if (id.isBlank()) {
            emit(GameDetailUiState(isLoading = false, hasError = true))
            return@flow
        }
        emit(GameDetailUiState())
        val detail = repository.getGameDetails(id).getOrNull()?.validatedOffers()
            ?.takeUnless { compliant.isBlocked(it.info?.title.orEmpty()) }
        if (detail == null) {
            emit(GameDetailUiState(isLoading = false, hasError = true))
        } else {
            val loaded = GameDetailUiState(detail = detail, isLoading = false)
            emit(loaded)
            val recorded = loaded.copy(historyUnavailable = history.record(id, detail.deals).isFailure)
            emit(recorded)
            detail.info?.steamAppId?.toIntOrNull()?.takeIf { it > 0 }?.let { appId ->
                if (deck.refresh(appId).isFailure) emit(recorded.copy(deckUnavailable = true))
            }
        }
    }

    private fun close(effect: GameDetailEffect) {
        if (isClosing) return
        isClosing = true
        emitEffect(effect)
    }

    private fun emitEffect(effect: GameDetailEffect) {
        viewModelScope.launch { events.send(effect) }
    }
}
