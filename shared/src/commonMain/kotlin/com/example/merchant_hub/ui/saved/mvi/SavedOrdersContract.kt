package com.example.merchant_hub.ui.saved.mvi

import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus

data class SavedOrdersState(
    val orders: List<OrderItem> = emptyList(),
    val selectedOrderId: String? = null,
    val isLoading: Boolean = true,
    val isUpdatingStatus: Boolean = false
)

sealed interface SavedOrdersIntent {
    data class SelectOrder(val orderId: String) : SavedOrdersIntent
    data class RemoveOrder(val orderId: String) : SavedOrdersIntent
    data class UpdateOrderStatus(val orderId: String, val newStatus: OrderStatus) : SavedOrdersIntent
}

sealed interface SavedOrdersEffect {
    data class ShowError(val message: String) : SavedOrdersEffect
    data object ShowStatusUpdated : SavedOrdersEffect
}
