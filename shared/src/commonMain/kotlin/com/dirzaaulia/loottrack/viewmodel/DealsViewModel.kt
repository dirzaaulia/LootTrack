package com.dirzaaulia.loottrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dirzaaulia.loottrack.data.AlertsRepository
import com.dirzaaulia.loottrack.data.DealsRepository
import com.dirzaaulia.loottrack.data.SteamDeckRepository
import com.dirzaaulia.loottrack.data.SteamLibraryRepository
import com.dirzaaulia.loottrack.domain.ConvertCurrencyUseCase
import com.dirzaaulia.loottrack.domain.FilterCompliantContentUseCase
import com.dirzaaulia.loottrack.model.FilterOptions
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class DealsViewModel(
    private val repository: DealsRepository,
    private val alerts: AlertsRepository,
    private val convert: ConvertCurrencyUseCase,
    private val compliant: FilterCompliantContentUseCase,
    private val deck: SteamDeckRepository,
    private val library: SteamLibraryRepository,
) : ViewModel() {
    private val state = MutableStateFlow(DealsUiState())
    private val query = MutableStateFlow("")
    private val request = MutableStateFlow(DealsRequest())
    private val events = Channel<DealsUiEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    private val cached = request.cachedDeals(repository, deck) {
        state.update { current -> current.failed(reset = true) }
    }
    val uiState = combine(
        state,
        cached.onStart { emit(emptyList()) },
        alerts.savedAlerts.onStart { emit(emptyList()) }.catch { emit(emptyList()) },
        deck.statuses.onStart { emit(emptyMap()) }.catch { emit(emptyMap()) },
    ) { current, rows, saved, statuses ->
        current.withCache(compliant(rows).withDeckStatuses(statuses), saved)
    }.withSteamLibrary(library).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DealsUiState())
    private var loadJob: Job? = null
    private var activeFilters = FilterOptions()
    private var revision = 0
    private var currentPage = 0
    private var isLastPage = false

    init {
        viewModelScope.launch { query.debounce(400.milliseconds).collect { load(reset = true) } }
        viewModelScope.launch {
            repository.stores.catch { emit(emptyList()) }.collect { stores ->
                state.update { it.copy(stores = stores) }
            }
        }
        viewModelScope.launch {
            repository.refreshStores()
            val rates = repository.getExchangeRates().getOrDefault(emptyMap())
            state.update { it.copy(rates = rates) }
            alerts.migrateWatchlist().onFailure { events.send(DealsUiEffect.AlertFailed) }
        }
        viewModelScope.launch {
            alerts.settings.catch { events.send(DealsUiEffect.AlertFailed) }.collect { settings ->
                state.update { it.copy(currency = settings.currency) }
            }
        }
    }

    fun onAction(action: DealsUiAction) {
        when (action) {
            is DealsUiAction.Search -> {
                if (action.query == state.value.query) return
                loadJob?.cancel()
                state.update { it.copy(query = action.query, isLoadingNextPage = false) }
                query.value = action.query
            }

            is DealsUiAction.SelectCategory -> {
                state.update { it.withCategory(action.category) }
                load(reset = true)
            }

            is DealsUiAction.ApplyFilters -> {
                state.update { it.copy(filters = action.filters) }
                load(reset = true)
            }

            is DealsUiAction.SelectCurrency -> viewModelScope.launch {
                alerts.selectCurrency(action.currency).onFailure { events.send(DealsUiEffect.AlertFailed) }
            }

            is DealsUiAction.DeleteAlert -> viewModelScope.launch {
                if (!alerts.delete(action.alert)) events.send(DealsUiEffect.AlertFailed)
            }

            DealsUiAction.ResetFilters -> onAction(
                DealsUiAction.ApplyFilters(FilterOptions(sortBy = state.value.category.sortBy)),
            )

            DealsUiAction.Refresh -> load(reset = true)

            DealsUiAction.LoadMore -> load(reset = false)
        }
    }

    private fun load(reset: Boolean) {
        if (!reset && (loadJob?.isActive == true || isLastPage)) return
        loadJob?.cancel()
        if (reset) {
            currentPage = 0
            isLastPage = false
        }
        val snapshot = state.value
        state.update { it.loading(reset) }
        loadJob = viewModelScope.launch {
            try {
                activeFilters = snapshot.usdFilters(convert)
                if (reset) request.value = DealsRequest(snapshot.query, activeFilters, ++revision)
                val newDeals = snapshot.fetchPage(repository, compliant, activeFilters, currentPage)
                ensureActive()
                if (newDeals.isEmpty()) {
                    isLastPage = true
                } else {
                    currentPage++
                }
                state.update { it.loaded(emptyList(), lastPage = isLastPage) }
            } catch (_: TimeoutCancellationException) {
                ensureActive()
                state.update { it.failed(reset) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state.update { it.failed(reset) }
            }
        }
    }
}
