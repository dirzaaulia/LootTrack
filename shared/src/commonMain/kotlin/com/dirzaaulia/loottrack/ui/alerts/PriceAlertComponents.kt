package com.dirzaaulia.loottrack.ui.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.dirzaaulia.loottrack.model.PriceAlertIssue
import com.dirzaaulia.loottrack.model.PriceAlertMode
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.price_alert_any_discount
import loottrack.shared.generated.resources.price_alert_any_explanation
import loottrack.shared.generated.resources.price_alert_close
import loottrack.shared.generated.resources.price_alert_invalid_email
import loottrack.shared.generated.resources.price_alert_invalid_target
import loottrack.shared.generated.resources.price_alert_missing_game
import loottrack.shared.generated.resources.price_alert_missing_rate
import loottrack.shared.generated.resources.price_alert_no_regular
import loottrack.shared.generated.resources.price_alert_target
import loottrack.shared.generated.resources.price_alert_target_mode
import loottrack.shared.generated.resources.price_alert_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PriceAlertHeader(onClose: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(Res.string.price_alert_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text(stringResource(Res.string.price_alert_close))
        }
    }
}

@Composable
internal fun AlertModeChoices(mode: PriceAlertMode, enabled: Boolean, onSelect: (PriceAlertMode) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(AlertTokens.spacing)) {
        PriceAlertMode.entries.forEach { value ->
            FilterChip(
                selected = mode == value,
                enabled = enabled,
                onClick = { onSelect(value) },
                modifier = Modifier.minimumInteractiveComponentSize(),
                label = {
                    Text(
                        stringResource(
                            if (value == PriceAlertMode.ANY_DISCOUNT) {
                                Res.string.price_alert_any_discount
                            } else {
                                Res.string.price_alert_target_mode
                            },
                        ),
                    )
                },
            )
        }
    }
}

@Composable
internal fun AlertInputs(state: PriceAlertUiState, onAction: (PriceAlertAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AlertTokens.spacing)) {
        if (state.request.mode == PriceAlertMode.TARGET_PRICE) {
            OutlinedTextField(
                value = state.request.target,
                onValueChange = { onAction(PriceAlertAction.Target(it)) },
                label = {
                    Text(stringResource(Res.string.price_alert_target, state.request.currency.code.uppercase()))
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                enabled = !state.isSubmitting,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(stringResource(Res.string.price_alert_any_explanation))
        }
    }
}

@Composable
internal fun alertIssueLabel(issue: PriceAlertIssue): String = stringResource(
    when (issue) {
        PriceAlertIssue.EMAIL -> Res.string.price_alert_invalid_email
        PriceAlertIssue.TARGET -> Res.string.price_alert_invalid_target
        PriceAlertIssue.EXCHANGE_RATE -> Res.string.price_alert_missing_rate
        PriceAlertIssue.REGULAR_PRICE -> Res.string.price_alert_no_regular
        PriceAlertIssue.GAME -> Res.string.price_alert_missing_game
    },
)
