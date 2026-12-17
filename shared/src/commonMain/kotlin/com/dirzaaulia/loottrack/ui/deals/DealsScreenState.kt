package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.viewmodel.DealsUiAction
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

internal class DealsOverlays(val backStack: NavBackStack<NavKey>) {
    var navIndex: Int
        get() = (backStack.last() as DealsDestination).tabIndex
        set(value) {
            val destination = destinationForTab(value)
            if (backStack.last() == destination) return
            while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
            if (destination != DealsDestination.Catalog) backStack.add(destination)
        }
    var currencyOpen by mutableStateOf(false)
    var filtersOpen by mutableStateOf(false)
    var detail by mutableStateOf<CheapSharkDeal?>(null)
    var alert by mutableStateOf<CheapSharkDeal?>(null)
    var returnToDetail by mutableStateOf<CheapSharkDeal?>(null)
}

internal data class DealsCallbacks(val onAction: (DealsUiAction) -> Unit, val formatPrice: (String) -> String)

internal fun DealsUiState.savedAlert(deal: CheapSharkDeal) =
    savedAlerts.firstOrNull { it.gameId == deal.gameId || it.dealId == deal.dealId }
