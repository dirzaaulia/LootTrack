package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import com.dirzaaulia.loottrack.ui.detail.DetailTokens
import com.dirzaaulia.loottrack.ui.detail.StitchColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailSheetHost(
    sideSheet: Boolean,
    sheet: SheetState,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (sideSheet) {
        ModalSideSheet(onDismissRequest = onDismiss, content = content)
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheet,
            containerColor = StitchColors.Midnight,
            shape = RoundedCornerShape(
                topStart = DetailTokens.sheetCornerRadius,
                topEnd = DetailTokens.sheetCornerRadius,
            ),
            dragHandle = null,
        ) { content() }
    }
}
