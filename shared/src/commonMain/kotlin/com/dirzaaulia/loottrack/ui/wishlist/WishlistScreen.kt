package com.dirzaaulia.loottrack.ui.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dirzaaulia.loottrack.model.SteamWishlistGame
import com.dirzaaulia.loottrack.ui.adaptive.AdaptiveTokens
import com.dirzaaulia.loottrack.ui.adaptive.ScreenMatrix
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.ui.deals.DealsLayoutTokens
import com.dirzaaulia.loottrack.ui.deals.components.GridDealAdCard
import com.dirzaaulia.loottrack.utils.isWasmPlatform
import com.dirzaaulia.loottrack.utils.openUrl
import org.koin.compose.viewmodel.koinViewModel

private const val WISHLIST_AD_CHUNK_SIZE = 4

@Composable
internal fun WishlistRoute(formatPrice: (String) -> String) {
    val model = koinViewModel<WishlistViewModel>()
    val state by model.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(model) {
        model.effects.collect { effect ->
            when (effect) {
                is WishlistEffect.OpenUrl -> openUrl(effect.url)
            }
        }
    }
    WishlistScreen(state, formatPrice, model::onAction)
}

@Composable
internal fun WishlistScreen(
    state: WishlistUiState,
    formatPrice: (String) -> String,
    onAction: (WishlistAction) -> Unit,
) {
    WishlistProfileConfirmation(state, onAction)
    val chunks = remember(state.games) { state.games.chunked(WISHLIST_AD_CHUNK_SIZE) }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = ScreenMatrix.listColumns(maxWidth, maxHeight, isWasmPlatform)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = WishlistTokens.padding,
                top = WishlistTokens.padding,
                end = WishlistTokens.padding,
                bottom = DealsLayoutTokens.bottomClearance,
            ),
            horizontalArrangement = Arrangement.spacedBy(WishlistTokens.spacing),
            verticalArrangement = Arrangement.spacedBy(WishlistTokens.spacing),
        ) {
            wishlistGridContent(state, chunks, columns, formatPrice, onAction)
        }
    }
}

private fun androidx.compose.foundation.lazy.grid.LazyGridScope.wishlistGridContent(
    state: WishlistUiState,
    chunks: List<List<SteamWishlistGame>>,
    columns: Int,
    formatPrice: (String) -> String,
    onAction: (WishlistAction) -> Unit,
) {
    item(key = "form", span = { GridItemSpan(columns) }) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.widthIn(max = AdaptiveTokens.formMaxWidth)) {
                WishlistForm(state, onAction)
            }
        }
    }
    item(key = "status", span = { GridItemSpan(columns) }) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.widthIn(max = AdaptiveTokens.formMaxWidth)) {
                WishlistStatus(state)
            }
        }
    }
    chunks.forEachIndexed { index, games ->
        items(games, key = { it.appId }) { game ->
            WishlistGameCard(game, formatPrice, onAction, isOwned = game.appId in state.ownedIds)
        }
        if (!isAdsDisabledGlobal && (index < chunks.lastIndex || chunks.size == 1)) {
            item(key = "wishlist_ad_$index", span = { GridItemSpan(columns) }) { GridDealAdCard() }
        }
    }
}
