package com.dirzaaulia.loottrack.ui.account

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.Flow
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.account_signed_in
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AccountMessages(effects: Flow<AccountEffect>, snackbar: SnackbarHostState) {
    val signedIn = stringResource(Res.string.account_signed_in)
    LaunchedEffect(effects, snackbar, signedIn) {
        effects.collect { effect ->
            when (effect) {
                AccountEffect.SignedIn -> snackbar.showSnackbar(signedIn)
            }
        }
    }
}
