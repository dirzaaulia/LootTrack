package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.model.SavedAlert
import com.dirzaaulia.loottrack.ui.prices.asPrice
import com.dirzaaulia.loottrack.ui.prices.priceCents
import com.dirzaaulia.loottrack.utils.openUrl

@Composable
internal fun DetailLoadedBody(
    state: GameDetailUiState,
    deal: CheapSharkDeal,
    stores: List<CheapSharkStore>,
    formatPrice: (String) -> String,
    modifier: Modifier = Modifier,
    offers: List<GameDealInfo> = emptyList(),
    selectedOffer: GameDealInfo? = null,
    selectedStoreName: String = "",
    existingAlert: SavedAlert? = null,
    isAlertSet: Boolean = false,
    onSelectOffer: (String) -> Unit = {},
    onAction: (GameDetailAction) -> Unit = {},
) {
    val pad = PaddingValues(bottom = DetailTokens.contentVerticalPadding)
    LazyColumn(
        modifier = modifier,
        contentPadding = pad,
        verticalArrangement = Arrangement.spacedBy(DetailTokens.contentSpacing),
    ) {
        detailBodyContent(
            state, deal, stores, formatPrice, offers, selectedOffer,
            selectedStoreName, existingAlert, isAlertSet, onSelectOffer, onAction,
        )
    }
}

private fun LazyListScope.detailBodyContent(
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
    val arbitrage = state.detail?.let { computeDealArbitrage(it, selectedOffer, stores) }
    val steamDeal = offers.firstOrNull { it.storeId == STEAM_STORE_ID }
    val steamCents = steamDeal?.price?.let(::priceCents)
    val itemMod = Modifier.padding(horizontal = DetailTokens.contentHorizontalPadding)
    item("hero") {
        HeroOfferCard(
            deal = deal,
            selectedOffer = selectedOffer,
            selectedStoreName = selectedStoreName,
            formatPrice = formatPrice,
            deckStatus = state.deckStatus,
            isAllTimeLow = arbitrage?.isAllTimeLow == true,
        )
    }
    if (state.hasError) item("error") { Box(itemMod) { DetailError { onAction(GameDetailAction.Retry) } } }
    item("metrics") {
        Box(itemMod) {
            DetailMetricsGrid(state.detail?.cheapestPriceEver?.price, currentPrice, formatPrice, state.history)
        }
    }
    item("price_history") {
        Box(itemMod) {
            PriceHistoryCard(history = state.history, formatPrice = formatPrice)
        }
    }
    if (existingAlert != null || isAlertSet) {
        item("alert") { Box(itemMod) { DetailAlertStatus(existingAlert, formatPrice) } }
    }
    item("store_header") { Box(itemMod) { StoreComparisonsHeader(totalOffers = offers.size) } }
    detailOfferItems(offers, selectedOffer, stores, steamCents, formatPrice, itemMod, onSelectOffer)
    item("utility_buttons") {
        Box(itemMod) {
            UtilityActionButtons(deal = deal, onShare = { onAction(GameDetailAction.Share) }, onOpenUrl = ::openUrl)
        }
    }
}

private fun LazyListScope.detailOfferItems(
    offers: List<GameDealInfo>,
    selectedOffer: GameDealInfo?,
    stores: List<CheapSharkStore>,
    steamCents: Long?,
    formatPrice: (String) -> String,
    itemMod: Modifier,
    onSelectOffer: (String) -> Unit,
) {
    val lowestOfferPrice = offers.firstOrNull()?.price.orEmpty()
    items(offers, key = { it.dealId }) { offer ->
        val isSelected = offer.dealId == selectedOffer?.dealId.orEmpty()
        val offerCents = priceCents(offer.price)
        val diff = steamSavings(offer.storeId, offerCents, steamCents, formatPrice)
        Box(itemMod) {
            StoreOfferCard(
                offer = offer,
                stores = stores,
                formatPrice = formatPrice,
                isSelected = isSelected,
                isLowest = offer.price == lowestOfferPrice,
                savingsVsSteam = diff,
                onClick = { onSelectOffer(offer.dealId) },
            )
        }
    }
}

private fun steamSavings(
    storeId: String,
    offerCents: Long?,
    steamCents: Long?,
    formatPrice: (String) -> String,
): String? {
    if (storeId == STEAM_STORE_ID) return null
    if (!isCheaperThanSteam(offerCents, steamCents)) return null
    val diff = steamCents?.minus(offerCents ?: 0L) ?: return null
    return formatPrice(diff.asPrice())
}
