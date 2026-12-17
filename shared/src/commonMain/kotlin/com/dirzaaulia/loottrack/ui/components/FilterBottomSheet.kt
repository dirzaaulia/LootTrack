package com.dirzaaulia.loottrack.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.RectangleShape
import com.dirzaaulia.loottrack.model.AppCurrency
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.FilterOptions
import com.dirzaaulia.loottrack.ui.filters.FilterSheetContent
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    currentFilter: FilterOptions,
    stores: List<CheapSharkStore>,
    selectedCurrency: AppCurrency,
    onApplyFilter: (FilterOptions) -> Unit,
    onResetFilter: () -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    isSideSheet: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch {
            if (!isSideSheet) sheetState.hide()
            onDismiss()
        }
    }
    val content: @Composable () -> Unit = {
        FilterSheetContent(
            currentFilter,
            stores,
            selectedCurrency,
            onApply = {
                onApplyFilter(it)
                close()
            },
            onReset = {
                onResetFilter()
                close()
            },
            onClose = close,
        )
    }
    if (isSideSheet) {
        ModalSideSheet(onDismissRequest = onDismiss, content = content)
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            shape = RectangleShape,
        ) { content() }
    }
}
