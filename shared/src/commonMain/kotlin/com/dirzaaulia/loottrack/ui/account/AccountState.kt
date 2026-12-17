package com.dirzaaulia.loottrack.ui.account

import com.dirzaaulia.loottrack.auth.AuthUser
import com.dirzaaulia.loottrack.auth.SteamCredential

data class AccountUiState(
    val user: AuthUser? = null,
    val isBusy: Boolean = false,
    val available: Boolean = false,
    val hasError: Boolean = false,
    val permissionDenied: Boolean = false,
    val pushEnabled: Boolean = false,
    val pushAvailable: Boolean = false,
)

sealed interface AccountAction {
    data object Initialize : AccountAction
    data object BeginSteamSignIn : AccountAction
    class SteamSignIn(val start: () -> (suspend () -> SteamCredential)) : AccountAction
    data object SignOut : AccountAction
    data object EnablePush : AccountAction
    data object DisablePush : AccountAction
    data object PermissionDenied : AccountAction
    data object ClearForm : AccountAction
}

sealed interface AccountEffect {
    data object SignedIn : AccountEffect
}
