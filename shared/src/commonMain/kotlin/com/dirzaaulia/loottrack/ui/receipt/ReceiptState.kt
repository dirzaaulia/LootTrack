package com.dirzaaulia.loottrack.ui.receipt

internal data class ReceiptUiState(
    val isExporting: Boolean = false,
    val hasError: Boolean = false,
    val exported: Boolean = false,
)

internal sealed interface ReceiptAction {
    data object Export : ReceiptAction
    data object Clear : ReceiptAction
}

internal sealed interface ReceiptEffect {
    data object Capture : ReceiptEffect
}
