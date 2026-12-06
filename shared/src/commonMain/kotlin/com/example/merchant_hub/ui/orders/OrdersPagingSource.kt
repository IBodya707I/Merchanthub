package com.example.merchant_hub.ui.orders

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.usecase.GetOrdersPageUseCase

class OrdersPagingSource(
    private val getOrdersPageUseCase: GetOrdersPageUseCase,
    private val query: String,
    private val statusFilter: OrderStatus?,
    private val onTotalCountLoaded: (Int) -> Unit
) : PagingSource<Int, OrderItem>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, OrderItem> {
        val page = params.key ?: 1
        return getOrdersPageUseCase(
            page = page,
            size = params.loadSize,
            query = query,
            statusFilter = statusFilter
        ).fold(
            onSuccess = { response ->
                onTotalCountLoaded(response.totalCount)
                LoadResult.Page(
                    data = response.items,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (response.hasMore) page + 1 else null
                )
            },
            onFailure = { error ->
                LoadResult.Error(error)
            }
        )
    }

    override fun getRefreshKey(state: PagingState<Int, OrderItem>): Int? = null
}
