package com.dirzaaulia.loottrack.ui.receipt

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dirzaaulia.loottrack.data.boundaryResult
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.receipt_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ReceiptRoute(receipt: DealReceipt, onDismiss: () -> Unit) {
    val model = koinViewModel<ReceiptViewModel>()
    val state by model.uiState.collectAsStateWithLifecycle()
    val layer = rememberGraphicsLayer()
    val title = stringResource(Res.string.receipt_title)
    DisposableEffect(model) { onDispose { model.onAction(ReceiptAction.Clear) } }
    LaunchedEffect(model, layer, receipt, title) {
        model.effects.collect { effect ->
            when (effect) {
                ReceiptEffect.Capture -> boundaryResult { layer.toImageBitmap() }.fold(
                    onSuccess = { model.export(it, title, receipt.claimUrl) },
                    onFailure = { model.captureFailed() },
                )
            }
        }
    }
    ReceiptScreen(state, receipt, onExport = { model.onAction(ReceiptAction.Export) }, onDismiss = onDismiss) {
        ReceiptCard(
            receipt,
            Modifier.drawWithContent {
                layer.record { this@drawWithContent.drawContent() }
                drawLayer(layer)
            },
        )
    }
}

@Composable
private fun ReceiptScreen(
    state: ReceiptUiState,
    receipt: DealReceipt,
    onExport: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(Modifier.widthIn(max = ReceiptTokens.maxWidth).fillMaxWidth()) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(ReceiptTokens.padding)) {
                ReceiptHeader(receipt.title, onDismiss)
                content()
                ReceiptExportControls(state, onExport)
            }
        }
    }
}
