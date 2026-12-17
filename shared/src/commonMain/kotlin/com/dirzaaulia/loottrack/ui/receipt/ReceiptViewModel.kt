package com.dirzaaulia.loottrack.ui.receipt

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import com.dirzaaulia.loottrack.data.boundaryResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

internal class ReceiptViewModel(private val exporter: ReceiptExporter) : ViewModel() {
    private val state = MutableStateFlow(ReceiptUiState())
    val uiState = state.asStateFlow()
    private val events = Channel<ReceiptEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()

    fun onAction(action: ReceiptAction) {
        when (action) {
            ReceiptAction.Export -> {
                if (state.value.isExporting) return
                state.value = ReceiptUiState(isExporting = true)
                if (events.trySend(ReceiptEffect.Capture).isFailure) captureFailed()
            }

            ReceiptAction.Clear -> {
                while (events.tryReceive().isSuccess) {
                    // Discard capture requests belonging to the dismissed route.
                }
                state.value = ReceiptUiState()
            }
        }
    }

    // The route owns capture/export cancellation because its GraphicsLayer owns the bitmap.
    suspend fun export(bitmap: ImageBitmap, title: String, link: String) {
        val result = boundaryResult { exporter.export(bitmap, title, link) }
        currentCoroutineContext().ensureActive()
        state.value = result.fold(
            onSuccess = { ReceiptUiState(exported = it) },
            onFailure = { ReceiptUiState(hasError = true) },
        )
    }

    fun captureFailed() {
        state.value = ReceiptUiState(hasError = true)
    }
}
