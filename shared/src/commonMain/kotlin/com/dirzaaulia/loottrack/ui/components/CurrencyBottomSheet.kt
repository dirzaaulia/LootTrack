package com.dirzaaulia.loottrack.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.dirzaaulia.loottrack.model.AppCurrency
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyBottomSheet(
    selectedCurrency: AppCurrency,
    onSelectCurrency: (AppCurrency) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(),
    isSideSheet: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val dismiss by rememberUpdatedState(onDismiss)
    var closing by remember { mutableStateOf(false) }
    val close: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                if (!isSideSheet) sheetState.hide()
                dismiss()
            }
        }
    }
    DetailSheetHost(isSideSheet, sheetState, onDismiss) {
        CurrencySheetContent(
            selected = selectedCurrency,
            onSelect = { currency ->
                if (!closing) {
                    onSelectCurrency(currency)
                    close()
                }
            },
            onClose = close,
        )
    }
}
