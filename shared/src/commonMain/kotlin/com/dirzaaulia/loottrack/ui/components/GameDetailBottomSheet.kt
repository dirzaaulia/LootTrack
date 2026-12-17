package com.dirzaaulia.loottrack.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.SavedAlert
import com.dirzaaulia.loottrack.ui.detail.GameDetailAction
import com.dirzaaulia.loottrack.ui.detail.GameDetailScreen
import com.dirzaaulia.loottrack.ui.detail.GameDetailViewModel
import com.dirzaaulia.loottrack.ui.receipt.ReceiptRoute
import com.dirzaaulia.loottrack.ui.receipt.toReceipt
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailBottomSheet(
    deal: CheapSharkDeal,
    stores: List<CheapSharkStore>,
    formatPrice: (String) -> String,
    onOpenAlertModal: (CheapSharkDeal) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    isAlertSet: Boolean = false,
    existingAlert: SavedAlert? = null,
    isSideSheet: Boolean = false,
) {
    val model = koinViewModel<GameDetailViewModel>()
    val state by model.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(model, deal.gameId) { model.onAction(GameDetailAction.Load(deal.gameId)) }
    DisposableEffect(model) { onDispose { model.onAction(GameDetailAction.Clear) } }
    var sharing by remember(deal) { mutableStateOf(false) }
    GameDetailModalEffects(model.effects, deal, sheetState, isSideSheet, onDismiss, onOpenAlertModal) {
        sharing = true
    }
    if (sharing) {
        deal.toReceipt()?.let { ReceiptRoute(it) { sharing = false } }
    }
    DetailSheetHost(isSideSheet, sheetState, onDismiss) {
        GameDetailScreen(state, deal, stores, formatPrice, existingAlert, isAlertSet, model::onAction)
    }
}
