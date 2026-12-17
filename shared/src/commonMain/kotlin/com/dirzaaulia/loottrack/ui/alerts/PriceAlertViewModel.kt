package com.dirzaaulia.loottrack.ui.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dirzaaulia.loottrack.data.AlertsRepository
import com.dirzaaulia.loottrack.domain.ConvertCurrencyUseCase
import com.dirzaaulia.loottrack.domain.CreatePriceAlertUseCase
import com.dirzaaulia.loottrack.model.InvalidPriceAlert
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PriceAlertViewModel(
    private val repository: AlertsRepository,
    private val createAlert: CreatePriceAlertUseCase,
    private val convert: ConvertCurrencyUseCase,
) : ViewModel() {
    private val form = MutableStateFlow(PriceAlertUiState())
    private val events = Channel<PriceAlertEffect>(Channel.BUFFERED)
    private var generation = 0
    private var closing = false
    val effects = events.receiveAsFlow()
    val uiState = form.map { state ->
        val prepared = createAlert(state.request)
        state.copy(
            canSubmit = prepared.isSuccess && !state.isSubmitting,
            issue = (prepared.exceptionOrNull() as? InvalidPriceAlert)?.issue,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PriceAlertUiState())

    fun onAction(action: PriceAlertAction) {
        when (action) {
            is PriceAlertAction.Initialize -> initialize(action)

            is PriceAlertAction.Email -> form.update {
                it.copy(request = it.request.copy(email = action.value), registrationFailed = false)
            }

            is PriceAlertAction.Target -> form.update {
                it.copy(request = it.request.copy(target = action.value), registrationFailed = false)
            }

            is PriceAlertAction.Mode -> form.update {
                it.copy(request = it.request.copy(mode = action.value), registrationFailed = false)
            }

            PriceAlertAction.Submit -> submit()

            PriceAlertAction.Dismiss -> if (!closing) {
                closing = true
                viewModelScope.launch { events.send(PriceAlertEffect.Dismiss) }
            }

            PriceAlertAction.Clear -> {
                generation++
                form.value = PriceAlertUiState()
            }
        }
    }

    private fun initialize(action: PriceAlertAction.Initialize) {
        val current = form.value.request
        if (current.deal?.dealId == action.deal.dealId && current.currency == action.currency) {
            val target = current.target.ifBlank { action.toRequest(convert).target }
            form.update {
                it.copy(request = it.request.copy(rates = action.rates, target = target, email = action.email))
            }
            return
        }
        generation++
        closing = false
        while (events.tryReceive().isSuccess) {
            // Discard effects from a previously closed form.
        }
        form.value = PriceAlertUiState(request = action.toRequest(convert), isEditing = action.existing != null)
    }

    private fun submit() {
        if (form.value.isSubmitting || closing) return
        val alert = createAlert(form.value.request).getOrNull() ?: return
        val submittedGeneration = generation
        form.update { it.copy(isSubmitting = true, registrationFailed = false) }
        viewModelScope.launch {
            val success = repository.register(alert)
            if (generation != submittedGeneration || closing) return@launch
            form.update { it.copy(isSubmitting = false, registrationFailed = !success) }
            if (success) {
                closing = true
                events.send(PriceAlertEffect.Saved)
            }
        }
    }
}
