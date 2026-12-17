package com.dirzaaulia.loottrack.viewmodel

import com.dirzaaulia.loottrack.data.DealsRepository
import com.dirzaaulia.loottrack.data.SteamDeckRepository
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.SteamDeckStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.transformLatest

@OptIn(ExperimentalCoroutinesApi::class)
internal fun Flow<DealsRequest>.cachedDeals(
    repository: DealsRepository,
    deck: SteamDeckRepository,
    onFailure: () -> Unit,
): Flow<List<CheapSharkDeal>> = flatMapLatest { request ->
    repository.observeDeals(request.query, request.filters).catch {
        onFailure()
        emit(emptyList())
    }.transformLatest { rows ->
        emit(rows)
        deck.refresh(rows)
    }
}

internal fun List<CheapSharkDeal>.withDeckStatuses(statuses: Map<Int, SteamDeckStatus>) =
    map { it.copy(deckStatus = statuses[it.steamAppId?.toIntOrNull()]) }
