package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.ui.giveaways.GiveawaysRoute
import com.dirzaaulia.loottrack.ui.info.InfoScreen
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

@Composable
internal fun DealsDestinationContent(
    destination: DealsDestination,
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    wide: Boolean,
    sidebar: Boolean,
    columns: Int,
) {
    when (destination) {
        DealsDestination.Watchlist -> SavedGamesScreen(state, callbacks)

        DealsDestination.Info -> InfoScreen()

        DealsDestination.Giveaways -> GiveawaysRoute()

        DealsDestination.Catalog -> Column(Modifier.fillMaxSize()) {
            DealsControls(state, callbacks, overlays, wide, sidebar)
            DealsCatalog(state, callbacks, overlays, columns)
        }
    }
}
