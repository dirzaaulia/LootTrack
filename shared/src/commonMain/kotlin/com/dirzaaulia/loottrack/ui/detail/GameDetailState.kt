package com.dirzaaulia.loottrack.ui.detail

import com.dirzaaulia.loottrack.model.CheapSharkGameDetail
import com.dirzaaulia.loottrack.model.PriceObservation
import com.dirzaaulia.loottrack.model.SteamDeckStatus

data class GameDetailUiState(
    val detail: CheapSharkGameDetail? = null,
    val history: List<PriceObservation> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val historyUnavailable: Boolean = false,
    val deckStatus: SteamDeckStatus? = null,
    val deckUnavailable: Boolean = false,
)

sealed interface GameDetailAction {
    data class Load(val gameId: String?) : GameDetailAction
    data class Claim(val dealId: String) : GameDetailAction
    data object Retry : GameDetailAction
    data object Share : GameDetailAction
    data object SetAlert : GameDetailAction
    data object Dismiss : GameDetailAction
    data object Clear : GameDetailAction
}

sealed interface GameDetailEffect {
    data class Claim(val dealId: String) : GameDetailEffect
    data object Share : GameDetailEffect
    data object SetAlert : GameDetailEffect
    data object Dismiss : GameDetailEffect
}

internal data class DetailRequest(val gameId: String? = null, val revision: Int = 0)
