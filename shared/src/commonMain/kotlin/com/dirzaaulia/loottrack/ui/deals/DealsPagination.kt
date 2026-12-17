package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.dirzaaulia.loottrack.viewmodel.DealsUiState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

private const val LOAD_AHEAD_ITEMS = 4

@Composable
internal fun DealsPagination(grid: LazyGridState, state: DealsUiState, onLoadMore: () -> Unit) {
    val loadMore by rememberUpdatedState(onLoadMore)
    val hasPagingError = state.pageLoadError || state.refreshFailed
    val blocked = state.isLoadingNextPage || state.isLastPage || hasPagingError
    LaunchedEffect(grid, state.deals.size, blocked) {
        if (blocked) return@LaunchedEffect
        snapshotFlow {
            val layout = grid.layoutInfo
            (layout.visibleItemsInfo.lastOrNull()?.index ?: -1) >= layout.totalItemsCount - LOAD_AHEAD_ITEMS
        }.distinctUntilChanged().filter { it }.collect { loadMore() }
    }
}
