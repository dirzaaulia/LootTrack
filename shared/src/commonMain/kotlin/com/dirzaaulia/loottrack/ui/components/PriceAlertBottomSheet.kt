package com.dirzaaulia.loottrack.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dirzaaulia.loottrack.model.AppCurrency
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.SavedAlert
import com.dirzaaulia.loottrack.ui.account.AlertNotificationControls
import com.dirzaaulia.loottrack.ui.alerts.PriceAlertAction
import com.dirzaaulia.loottrack.ui.alerts.PriceAlertEffect
import com.dirzaaulia.loottrack.ui.alerts.PriceAlertScreen
import com.dirzaaulia.loottrack.ui.alerts.PriceAlertViewModel
import kotlinx.coroutines.flow.Flow
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceAlertBottomSheet(
    deal: CheapSharkDeal,
    selectedCurrency: AppCurrency,
    rates: Map<String, Double>,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit = onDismiss,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    existingAlert: SavedAlert? = null,
    isSideSheet: Boolean = false,
) {
    val model = koinViewModel<PriceAlertViewModel>()
    val state by model.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(model, deal, existingAlert, selectedCurrency, rates) {
        model.onAction(PriceAlertAction.Initialize(deal, "", selectedCurrency, rates, existingAlert))
    }
    DisposableEffect(model) { onDispose { model.onAction(PriceAlertAction.Clear) } }
    AlertEffects(model.effects, sheetState, isSideSheet, onDismiss, onSuccess)
    DetailSheetHost(isSideSheet, sheetState, onDismiss) {
        PriceAlertScreen(state, model::onAction) { AlertNotificationControls() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlertEffects(
    effects: Flow<PriceAlertEffect>,
    sheet: SheetState,
    sideSheet: Boolean,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
) {
    val dismiss by rememberUpdatedState(onDismiss)
    val success by rememberUpdatedState(onSuccess)
    LaunchedEffect(effects, sheet, sideSheet) {
        effects.collect { effect ->
            if (!sideSheet) sheet.hide()
            if (effect == PriceAlertEffect.Saved) success() else dismiss()
        }
    }
}
