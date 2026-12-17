package com.dirzaaulia.loottrack.ui.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.price_alert_failed
import loottrack.shared.generated.resources.price_alert_save
import loottrack.shared.generated.resources.price_alert_saving
import loottrack.shared.generated.resources.price_alert_update
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PriceAlertScreen(
    state: PriceAlertUiState,
    onAction: (PriceAlertAction) -> Unit,
    notifications: @Composable () -> Unit = {},
) {
    LazyColumn(
        contentPadding = PaddingValues(AlertTokens.padding),
        verticalArrangement = Arrangement.spacedBy(AlertTokens.spacing),
    ) {
        item("header") { PriceAlertHeader { onAction(PriceAlertAction.Dismiss) } }
        item("game") { Text(state.request.deal?.title.orEmpty(), style = MaterialTheme.typography.titleMedium) }
        item("mode") {
            AlertModeChoices(state.request.mode, !state.isSubmitting) { onAction(PriceAlertAction.Mode(it)) }
        }
        item("inputs") { AlertInputs(state, onAction) }
        item("notifications") { notifications() }
        state.issue?.let { issue ->
            item("validation") {
                Text(alertIssueLabel(issue), style = MaterialTheme.typography.bodySmall)
            }
        }
        if (state.registrationFailed) {
            item("failure") {
                Text(stringResource(Res.string.price_alert_failed), color = MaterialTheme.colorScheme.error)
            }
        }
        item("save") { AlertSubmitButton(state) { onAction(PriceAlertAction.Submit) } }
    }
}

@Composable
private fun AlertSubmitButton(state: PriceAlertUiState, onSubmit: () -> Unit) {
    val label = when {
        state.isSubmitting -> Res.string.price_alert_saving
        state.isEditing -> Res.string.price_alert_update
        else -> Res.string.price_alert_save
    }
    Button(
        onClick = onSubmit,
        enabled = state.canSubmit,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
    ) { Text(stringResource(label)) }
}
