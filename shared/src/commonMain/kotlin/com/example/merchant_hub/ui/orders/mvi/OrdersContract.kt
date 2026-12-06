package com.example.merchant_hub.ui.orders.mvi

import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus

data class OrdersState(
    val searchQuery: String = "",
    val selectedStatus: OrderStatus? = null,
    val totalCount: Int = 0,
    val selectedOrder: OrderItem? = null,
    val savedOrderIds: Set<String> = emptySet()
)

sealed interface OrdersIntent {
    data class SearchQueryChanged(val query: String) : OrdersIntent
    data class StatusFilterSelected(val status: OrderStatus?) : OrdersIntent
    data class SelectOrder(val orderId: String, val fallback: OrderItem? = null) : OrdersIntent
    data class UpdateOrderStatus(val orderId: String, val newStatus: OrderStatus) : OrdersIntent
    data class ConfirmAllPending(val pendingIds: List<String>) : OrdersIntent
    data class ToggleSaveOrder(val order: OrderItem) : OrdersIntent
}

sealed interface OrdersEffect {
    data object RefreshOrders : OrdersEffect
    data object ShowStatusUpdated : OrdersEffect
    data class ShowError(val message: String) : OrdersEffect
}
