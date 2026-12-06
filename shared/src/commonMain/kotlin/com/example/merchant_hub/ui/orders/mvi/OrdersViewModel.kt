package com.example.merchant_hub.ui.orders.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.usecase.GetOrderDetailsUseCase
import com.example.merchant_hub.domain.usecase.GetOrdersPageUseCase
import com.example.merchant_hub.domain.usecase.ObserveSavedOrderIdsUseCase
import com.example.merchant_hub.domain.usecase.ToggleSaveOrderUseCase
import com.example.merchant_hub.domain.usecase.UpdateOrderStatusUseCase
import com.example.merchant_hub.domain.usecase.UpsertSavedOrderUseCase
import com.example.merchant_hub.ui.orders.OrdersPagingSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OrdersViewModel(
    private val getOrdersPageUseCase: GetOrdersPageUseCase,
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase,
    private val observeSavedOrderIdsUseCase: ObserveSavedOrderIdsUseCase,
    private val toggleSaveOrderUseCase: ToggleSaveOrderUseCase,
    private val upsertSavedOrderUseCase: UpsertSavedOrderUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OrdersState())
    val state = _state.asStateFlow()

    private val _effect = Channel<OrdersEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeSavedOrderIdsUseCase().collect { ids ->
                _state.update { it.copy(savedOrderIds = ids) }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val ordersFlow: Flow<PagingData<OrderItem>> = _state
        .map { it.searchQuery to it.selectedStatus }
        .distinctUntilChanged()
        .flatMapLatest { (query, status) ->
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
                        statusFilter = status,
                        onTotalCountLoaded = { count ->
                            _state.update { it.copy(totalCount = count) }
                        }
                    )
                }
            ).flow
        }
        .cachedIn(viewModelScope)

    fun handleIntent(intent: OrdersIntent) {
        when (intent) {
            is OrdersIntent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = intent.query) }
            }
            is OrdersIntent.StatusFilterSelected -> {
                _state.update { it.copy(selectedStatus = intent.status) }
            }
            is OrdersIntent.SelectOrder -> selectOrder(intent.orderId, intent.fallback)
            is OrdersIntent.UpdateOrderStatus -> updateOrderStatus(intent.orderId, intent.newStatus)
            is OrdersIntent.ConfirmAllPending -> confirmAllPending(intent.pendingIds)
            is OrdersIntent.ToggleSaveOrder -> toggleSaveOrder(intent.order)
        }
    }

    private fun toggleSaveOrder(order: OrderItem) {
        viewModelScope.launch {
            toggleSaveOrderUseCase(order).onFailure { error ->
                error.message?.takeIf { it.isNotBlank() }?.let { message ->
                    _effect.send(OrdersEffect.ShowError(message))
                }
            }
        }
    }

    private fun selectOrder(orderId: String, fallback: OrderItem?) {
        if (fallback != null) {
            _state.update { it.copy(selectedOrder = fallback) }
        }
        viewModelScope.launch {
            getOrderDetailsUseCase(orderId).onSuccess { full ->
                if (full != null) {
                    _state.update { it.copy(selectedOrder = full) }
                }
            }
        }
    }

    private fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        viewModelScope.launch {
            updateOrderStatusUseCase(orderId, newStatus).onSuccess { updated ->
                if (updated != null && _state.value.selectedOrder?.id == updated.id) {
                    _state.update { it.copy(selectedOrder = updated) }
                }
                if (updated != null && updated.id in _state.value.savedOrderIds) {
                    upsertSavedOrderUseCase(updated)
                }
                _effect.send(OrdersEffect.ShowStatusUpdated)
                _effect.send(OrdersEffect.RefreshOrders)
            }.onFailure { error ->
                error.message?.takeIf { it.isNotBlank() }?.let { message ->
                    _effect.send(OrdersEffect.ShowError(message))
                }
            }
        }
    }

    private fun confirmAllPending(pendingIds: List<String>) {
        viewModelScope.launch {
            pendingIds.forEach { pid ->
                updateOrderStatusUseCase(pid, OrderStatus.CONFIRMED).onSuccess { updated ->
                    if (updated != null && _state.value.selectedOrder?.id == updated.id) {
                        _state.update { it.copy(selectedOrder = updated) }
                    }
                    if (updated != null && updated.id in _state.value.savedOrderIds) {
                        upsertSavedOrderUseCase(updated)
                    }
                }
            }
            _effect.send(OrdersEffect.RefreshOrders)
        }
    }
}
