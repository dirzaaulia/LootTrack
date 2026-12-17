package com.dirzaaulia.loottrack.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dirzaaulia.loottrack.auth.rememberSteamSignIn
import com.dirzaaulia.loottrack.ui.adaptive.AdaptiveTokens
import com.dirzaaulia.loottrack.ui.deals.DealsLayoutTokens
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun AccountRoute(modifier: Modifier = Modifier, key: String = "saved-account") {
    val model = koinViewModel<AccountViewModel>(key = key)
    val state by model.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val steamSignIn = rememberSteamSignIn()
    LaunchedEffect(model) { model.onAction(AccountAction.Initialize) }
    DisposableEffect(model) { onDispose { model.onAction(AccountAction.ClearForm) } }
    AccountMessages(model.effects, snackbar)
    Box(modifier.fillMaxSize()) {
        AccountScreen(state) { action ->
            model.onAction(
                when (action) {
                    AccountAction.BeginSteamSignIn -> AccountAction.SteamSignIn(steamSignIn)
                    else -> action
                },
            )
        }
        SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
internal fun AccountScreen(state: AccountUiState, onAction: (AccountAction) -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .widthIn(max = AdaptiveTokens.formMaxWidth)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = AccountTokens.padding,
                    top = AccountTokens.padding,
                    end = AccountTokens.padding,
                    bottom = DealsLayoutTokens.bottomClearance,
                ),
            verticalArrangement = Arrangement.spacedBy(AccountTokens.spacing),
        ) {
            AccountHeader(state)
            AccountIdentity(state, onAction)
            if (state.user?.steamId == null) AccountCredentials(state, onAction)
            AccountStatus(state)
        }
    }
}

@Composable
internal expect fun AccountPushControls(state: AccountUiState, onAction: (AccountAction) -> Unit)
