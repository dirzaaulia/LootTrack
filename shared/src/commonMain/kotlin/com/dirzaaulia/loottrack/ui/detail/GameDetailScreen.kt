package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.model.SavedAlert
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_store_fallback
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GameDetailScreen(
    state: GameDetailUiState,
    deal: CheapSharkDeal,
    stores: List<CheapSharkStore>,
    formatPrice: (String) -> String,
    existingAlert: SavedAlert? = null,
    isAlertSet: Boolean = false,
    onAction: (GameDetailAction) -> Unit,
) {
    val offers = state.detail?.deals.orEmpty().distinctBy { it.dealId }
    var selectedOfferId by remember(state.detail) { mutableStateOf<String?>(null) }
    val selectedOffer = offers.firstOrNull { it.dealId == selectedOfferId } ?: offers.firstOrNull()
    val selectedStoreName = stores.firstOrNull { it.storeId == selectedOffer?.storeId }?.storeName
        ?: stringResource(Res.string.detail_store_fallback, selectedOffer?.storeId.orEmpty())
    Box(Modifier.fillMaxSize().background(StitchColors.Midnight)) {
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                DetailLoadingState()
            }
        } else {
            DetailBodyColumn(
                state, deal, stores, formatPrice, offers, selectedOffer,
                selectedStoreName, existingAlert, isAlertSet,
                onSelectOffer = { selectedOfferId = it },
                onAction = onAction,
            )
        }
        DetailTopHeader(
            onClose = { onAction(GameDetailAction.Dismiss) },
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@Composable
private fun DetailBodyColumn(
    state: GameDetailUiState,
    deal: CheapSharkDeal,
    stores: List<CheapSharkStore>,
    formatPrice: (String) -> String,
    offers: List<GameDealInfo>,
    selectedOffer: GameDealInfo?,
    selectedStoreName: String,
    existingAlert: SavedAlert?,
    isAlertSet: Boolean,
    onSelectOffer: (String) -> Unit,
    onAction: (GameDetailAction) -> Unit,
) {
    val currentPrice = selectedOffer?.price ?: deal.salePrice
    Column(Modifier.fillMaxSize()) {
        DetailLoadedBody(
            state = state,
            deal = deal,
            stores = stores,
            formatPrice = formatPrice,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            offers = offers,
            selectedOffer = selectedOffer,
            selectedStoreName = selectedStoreName,
            existingAlert = existingAlert,
            isAlertSet = isAlertSet,
            onSelectOffer = onSelectOffer,
            onAction = onAction,
        )
        StickyDetailActionBar(
            storeName = selectedStoreName,
            isFree = currentPrice.isZeroPrice(),
            isAlertSet = isAlertSet,
            onToggleAlert = { onAction(GameDetailAction.SetAlert) },
            onClaim = { onAction(GameDetailAction.Claim(selectedOffer?.dealId ?: deal.dealId)) },
        )
    }
}
