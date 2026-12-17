package com.dirzaaulia.loottrack.ui.receipt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.receipt_brand
import loottrack.shared.generated.resources.receipt_close
import loottrack.shared.generated.resources.receipt_current
import loottrack.shared.generated.resources.receipt_disclaimer
import loottrack.shared.generated.resources.receipt_error
import loottrack.shared.generated.resources.receipt_exported
import loottrack.shared.generated.resources.receipt_exporting
import loottrack.shared.generated.resources.receipt_game
import loottrack.shared.generated.resources.receipt_regular
import loottrack.shared.generated.resources.receipt_savings
import loottrack.shared.generated.resources.receipt_share
import loottrack.shared.generated.resources.receipt_source
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReceiptHeader(title: String, onDismiss: () -> Unit) {
    Row(Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.receipt_game, title), modifier = Modifier.weight(1f))
        TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text(stringResource(Res.string.receipt_close))
        }
    }
}

@Composable
internal fun ReceiptCard(receipt: DealReceipt, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(ReceiptTokens.border, Brush.linearGradient(listOf(colors.primary, colors.secondary))),
    ) {
        Column(
            Modifier.padding(ReceiptTokens.padding),
            verticalArrangement = Arrangement.spacedBy(ReceiptTokens.spacing),
        ) {
            Text(stringResource(Res.string.receipt_brand), color = colors.primary)
            Text(stringResource(Res.string.receipt_game, receipt.title), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(Res.string.receipt_regular, receipt.regularCents.receiptAmount()))
            Text(stringResource(Res.string.receipt_current, receipt.currentCents.receiptAmount()))
            Text(
                stringResource(Res.string.receipt_savings, receipt.savingsCents.receiptAmount()),
                style = MaterialTheme.typography.titleLarge,
                color = colors.secondary,
            )
            Text(stringResource(Res.string.receipt_disclaimer), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(Res.string.receipt_source), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun ReceiptExportControls(state: ReceiptUiState, onExport: () -> Unit) {
    Column {
        Button(
            onClick = onExport,
            enabled = !state.isExporting,
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
            Text(stringResource(if (state.isExporting) Res.string.receipt_exporting else Res.string.receipt_share))
        }
        if (state.hasError) {
            Text(stringResource(Res.string.receipt_error), color = MaterialTheme.colorScheme.error)
        }
        if (state.exported) Text(stringResource(Res.string.receipt_exported))
    }
}
