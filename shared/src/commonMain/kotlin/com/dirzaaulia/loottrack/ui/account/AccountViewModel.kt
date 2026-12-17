package com.dirzaaulia.loottrack.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dirzaaulia.loottrack.auth.AuthRepository
import com.dirzaaulia.loottrack.auth.CloudConfiguration
import com.dirzaaulia.loottrack.auth.loadCloudConfiguration
import com.dirzaaulia.loottrack.data.boundaryResult
import com.dirzaaulia.loottrack.push.PushRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AccountViewModel(
    private val auth: AuthRepository,
    private val push: PushRepository,
    private val configuration: suspend () -> CloudConfiguration = ::loadCloudConfiguration,
) : ViewModel() {
    private val form = MutableStateFlow(AccountUiState())
    private val events = Channel<AccountEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    val uiState = combine(form, auth.user, push.enabled) { state, user, enabled ->
        state.copy(user = user, pushEnabled = enabled, pushAvailable = push.supported)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState())
    private var operation: Job? = null
    private var generation = 0

    fun onAction(action: AccountAction) {
        when (action) {
            AccountAction.ClearForm -> clearForm()

            AccountAction.Initialize -> initialize()

            is AccountAction.SteamSignIn -> {
                if (operation?.isActive == true) return
                val credential = action.start()
                run(AccountEffect.SignedIn) { auth.signInSteam(credential()) }
            }

            else -> onDeviceCommand(action)
        }
    }

    private fun onDeviceCommand(action: AccountAction) {
        when (action) {
            AccountAction.SignOut -> run {
                try {
                    push.disable()
                } finally {
                    auth.signOut().getOrThrow()
                }
                Result.success(Unit)
            }

            AccountAction.EnablePush -> run { push.enable() }

            AccountAction.DisablePush -> run { push.disable() }

            AccountAction.PermissionDenied -> form.update { it.copy(permissionDenied = true) }

            else -> Unit
        }
    }

    private fun clearForm() {
        generation++
        operation?.cancel()
        form.update { AccountUiState(available = it.available) }
        while (events.tryReceive().isSuccess) { /* Drop notices from the dismissed form. */ }
    }

    private fun initialize() = run {
        boundaryResult {
            auth.initialize().getOrThrow()
            push.initialize().getOrThrow()
            val available = configuration().available
            form.update { it.copy(available = available) }
        }
    }

    private fun run(effect: AccountEffect? = null, block: suspend () -> Result<Unit>) {
        if (operation?.isActive == true) return
        val started = generation
        form.update { it.copy(isBusy = true, hasError = false, permissionDenied = false) }
        operation = viewModelScope.launch {
            try {
                val result = boundaryResult { block().getOrThrow() }
                if (started != generation) return@launch
                form.update { it.copy(hasError = result.isFailure) }
                if (result.isSuccess && effect != null) events.send(effect)
            } finally {
                if (started == generation) form.update { it.copy(isBusy = false) }
            }
        }
    }
}
