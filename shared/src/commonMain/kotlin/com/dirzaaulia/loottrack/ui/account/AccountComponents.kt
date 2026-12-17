package com.dirzaaulia.loottrack.ui.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.account_error
import loottrack.shared.generated.resources.account_guest_identity
import loottrack.shared.generated.resources.account_hint
import loottrack.shared.generated.resources.account_legacy_hint
import loottrack.shared.generated.resources.account_memory_hint
import loottrack.shared.generated.resources.account_sign_out
import loottrack.shared.generated.resources.account_steam_identity
import loottrack.shared.generated.resources.account_steam_sign_in
import loottrack.shared.generated.resources.account_title
import loottrack.shared.generated.resources.account_unavailable
import loottrack.shared.generated.resources.account_verified
import loottrack.shared.generated.resources.push_enabled
import loottrack.shared.generated.resources.push_permission_denied
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AccountCredentials(state: AccountUiState, onAction: (AccountAction) -> Unit) {
    Column {
        OutlinedButton(
            onClick = { onAction(AccountAction.BeginSteamSignIn) },
            enabled = state.available && !state.isBusy,
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) { Text(stringResource(Res.string.account_steam_sign_in)) }
        Text(stringResource(Res.string.account_memory_hint))
    }
}

@Composable
internal fun AccountHeader(state: AccountUiState) {
    Column {
        Text(stringResource(Res.string.account_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(Res.string.account_hint))
        Text(stringResource(Res.string.account_legacy_hint), style = MaterialTheme.typography.bodySmall)
        if (!state.available && !state.isBusy) Text(stringResource(Res.string.account_unavailable))
    }
}

@Composable
internal fun AccountIdentity(state: AccountUiState, onAction: (AccountAction) -> Unit) {
    val user = state.user
    Column {
        Text(
            if (user?.steamId != null) {
                stringResource(Res.string.account_steam_identity, user.steamId)
            } else {
                stringResource(Res.string.account_guest_identity)
            },
        )
        Text(stringResource(Res.string.account_verified), color = MaterialTheme.colorScheme.primary)
        if (state.pushAvailable) AccountPushControls(state, onAction)
        if (state.pushEnabled) Text(stringResource(Res.string.push_enabled))
        if (user != null && !user.anonymous) {
            TextButton(
                onClick = { onAction(AccountAction.SignOut) },
                enabled = !state.isBusy,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) { Text(stringResource(Res.string.account_sign_out)) }
        }
    }
}

@Composable
internal fun AccountStatus(state: AccountUiState) {
    Column {
        if (state.isBusy) CircularProgressIndicator()
        if (state.hasError) Text(stringResource(Res.string.account_error), color = MaterialTheme.colorScheme.error)
        if (state.permissionDenied) Text(stringResource(Res.string.push_permission_denied))
    }
}
