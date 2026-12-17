package com.dirzaaulia.loottrack.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.dirzaaulia.loottrack.model.CheapSharkDeal

class DealsPagingSource(private val fetch: suspend (page: Int) -> List<CheapSharkDeal>) :
    PagingSource<Int, CheapSharkDeal>() {

    override fun getRefreshKey(state: PagingState<Int, CheapSharkDeal>): Int? = state.anchorPosition?.let { anchor ->
        state.closestPageToPosition(anchor)?.let { page ->
            page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CheapSharkDeal> {
        val page = params.key ?: 0
        return try {
            val data = fetch(page)
            LoadResult.Page(
                data = data,
                prevKey = if (page <= 0) null else page - 1,
                nextKey = if (data.isEmpty()) null else page + 1,
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
