package com.dirzaaulia.loottrack.ui.giveaways

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dirzaaulia.loottrack.ui.adaptive.ScreenMatrix
import com.dirzaaulia.loottrack.ui.deals.DealsLayoutTokens
import com.dirzaaulia.loottrack.utils.isWasmPlatform
import com.dirzaaulia.loottrack.utils.openUrl
import org.koin.compose.viewmodel.koinViewModel

private const val GIVEAWAY_AD_CHUNK_SIZE = 4

@Composable
fun GiveawaysRoute(viewModel: GiveawaysViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is GiveawaysUiEffect.OpenUrl -> openUrl(effect.url)
            }
        }
    }
    GiveawaysScreen(state, viewModel::onAction)
}

@Composable
internal fun GiveawaysScreen(state: GiveawaysUiState, onAction: (GiveawaysUiAction) -> Unit) {
    val filtered = state.filteredGiveaways
    val spotlight = filtered.firstOrNull()
    val feed = remember(filtered) { if (filtered.size > 1) filtered.drop(1) else emptyList() }
    val chunks = remember(feed) { feed.chunked(GIVEAWAY_AD_CHUNK_SIZE) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = ScreenMatrix.listColumns(maxWidth, maxHeight, isWasmPlatform)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(
                start = GiveawaysTokens.contentPadding,
                top = GiveawaysTokens.contentPadding,
                end = GiveawaysTokens.contentPadding,
                bottom = DealsLayoutTokens.bottomClearance,
            ),
            horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.itemSpacing),
            verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.itemSpacing),
            modifier = Modifier.fillMaxSize(),
        ) {
            giveawaysGridContent(state, spotlight, feed, chunks, columns, onAction)
        }
    }
}
