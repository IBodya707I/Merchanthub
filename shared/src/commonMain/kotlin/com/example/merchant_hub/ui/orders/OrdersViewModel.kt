package com.example.merchant_hub.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.repository.MerchantRepository
import com.example.merchant_hub.domain.usecase.GetOrdersPageUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OrdersViewModel(
    private val getOrdersPageUseCase: GetOrdersPageUseCase,
    private val repository: MerchantRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _totalCount = MutableStateFlow(0)
    val totalCount = _totalCount.asStateFlow()

    private val _selectedOrder = MutableStateFlow<OrderItem?>(null)
    val selectedOrder = _selectedOrder.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val ordersFlow: Flow<PagingData<OrderItem>> = _searchQuery
        .flatMapLatest { query ->
            Pager(
                config = PagingConfig(
                    pageSize = 6,
                    initialLoadSize = 6,
                    prefetchDistance = 2,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = {
                    OrdersPagingSource(
                        getOrdersPageUseCase = getOrdersPageUseCase,
                        query = query,
                        onTotalCountLoaded = { count -> _totalCount.value = count }
                    )
                }
            ).flow
        }
        .cachedIn(viewModelScope)

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun selectOrder(orderId: String, fallback: OrderItem? = null) {
        if (fallback != null) {
            _selectedOrder.value = fallback
        }
        viewModelScope.launch {
            repository.getOrderById(orderId).onSuccess { full ->
                if (full != null) {
                    _selectedOrder.value = full
                }
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus).onSuccess { updated ->
                if (updated != null && _selectedOrder.value?.id == updated.id) {
                    _selectedOrder.value = updated
                }
                onSuccess()
            }
        }
    }

    fun confirmAllPending(pendingIds: List<String>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            pendingIds.forEach { pid ->
                repository.updateOrderStatus(pid, OrderStatus.CONFIRMED).onSuccess { updated ->
                    if (updated != null && _selectedOrder.value?.id == updated.id) {
                        _selectedOrder.value = updated
                    }
                }
            }
            onSuccess()
        }
    }
}
