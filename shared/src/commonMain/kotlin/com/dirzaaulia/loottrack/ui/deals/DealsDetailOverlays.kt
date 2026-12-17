package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import com.dirzaaulia.loottrack.ui.components.GameDetailBottomSheet
import com.dirzaaulia.loottrack.ui.components.PriceAlertBottomSheet
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DealsDetailOverlays(
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    wide: Boolean,
) {
    overlays.detail?.let { deal ->
        GameDetailBottomSheet(
            deal = deal,
            stores = state.stores,
            isAlertSet = state.savedAlert(deal) != null,
            existingAlert = state.savedAlert(deal),
            formatPrice = callbacks.formatPrice,
            onOpenAlertModal = {
                overlays.returnToDetail = deal
                overlays.detail = null
                overlays.alert = it
            },
            onDismiss = { overlays.detail = null },
            isSideSheet = wide,
        )
    }
    DealsAlertOverlay(state, overlays, wide)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DealsAlertOverlay(state: DealsUiState, overlays: DealsOverlays, wide: Boolean) {
    overlays.alert?.let { deal ->
        PriceAlertBottomSheet(
            deal = deal,
            selectedCurrency = state.currency,
            existingAlert = state.savedAlert(deal),
            rates = state.rates,
            onSuccess = {
                overlays.alert = null
                overlays.detail = overlays.returnToDetail
                overlays.returnToDetail = null
            },
            onDismiss = {
                overlays.alert = null
                overlays.returnToDetail = null
            },
            isSideSheet = wide,
        )
    }
}
