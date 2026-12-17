package com.dirzaaulia.loottrack.viewmodel

import com.dirzaaulia.loottrack.data.SteamLibraryRepository
import com.dirzaaulia.loottrack.data.SteamOwnership
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart

internal fun Flow<DealsUiState>.withSteamLibrary(library: SteamLibraryRepository): Flow<DealsUiState> = combine(
    this,
    library.ownership.onStart { emit(SteamOwnership()) },
    library.backlogStats.onStart { emit(com.dirzaaulia.loottrack.model.SteamBacklogStats()) },
) { state, libraryState, backlog ->
    val deals = state.deals.map { deal ->
        deal.copy(isOwned = deal.steamAppId?.toIntOrNull() in libraryState.appIds)
    }.filter { !libraryState.hideOwned || !it.isOwned }
    state.copy(
        deals = deals,
        featuredDeal = deals.maxByOrNull { it.savings.toDoubleOrNull() ?: 0.0 },
        steamBacklog = backlog,
    )
}
