package com.dirzaaulia.loottrack.ui.account

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.push_alert_hint
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun AlertNotificationControls() {
    val model = koinViewModel<AccountViewModel>(key = "alert-notifications")
    val state by model.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(model) { model.onAction(AccountAction.Initialize) }
    if (state.pushAvailable) {
        Column {
            Text(stringResource(Res.string.push_alert_hint))
            AccountPushControls(state, model::onAction)
            AccountStatus(state)
        }
    }
}
