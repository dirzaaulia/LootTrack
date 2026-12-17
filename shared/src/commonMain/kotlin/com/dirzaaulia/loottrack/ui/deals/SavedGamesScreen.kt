package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.dirzaaulia.loottrack.ui.account.AccountRoute
import com.dirzaaulia.loottrack.ui.deals.components.SavedAlertsWatchlist
import com.dirzaaulia.loottrack.ui.wishlist.WishlistRoute
import com.dirzaaulia.loottrack.viewmodel.DealsUiAction
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

@Composable
internal fun SavedGamesScreen(state: DealsUiState, callbacks: DealsCallbacks) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        SavedGameTabs(
            selected = selected,
            alertsCount = state.savedAlerts.size,
            onSelect = { selected = it },
        )
        Box(Modifier.weight(1f)) {
            when (selected) {
                1 -> WishlistRoute(callbacks.formatPrice)

                2 -> AccountRoute()

                else -> SavedAlertsWatchlist(
                    alerts = state.savedAlerts,
                    steamBacklog = state.steamBacklog,
                    formatPrice = callbacks.formatPrice,
                    onDeleteAlert = { callbacks.onAction(DealsUiAction.DeleteAlert(it)) },
                    onConnectSteam = { selected = 1 },
                )
            }
        }
    }
}
