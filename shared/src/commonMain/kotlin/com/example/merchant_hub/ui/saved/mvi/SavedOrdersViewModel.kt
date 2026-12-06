package com.example.merchant_hub.ui.saved.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.usecase.ObserveSavedOrdersUseCase
import com.example.merchant_hub.domain.usecase.RemoveSavedOrderUseCase
import com.example.merchant_hub.domain.usecase.UpdateOrderStatusUseCase
import com.example.merchant_hub.domain.usecase.UpsertSavedOrderUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SavedOrdersViewModel(
    private val observeSavedOrdersUseCase: ObserveSavedOrdersUseCase,
    private val removeSavedOrderUseCase: RemoveSavedOrderUseCase,
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase,
    private val upsertSavedOrderUseCase: UpsertSavedOrderUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SavedOrdersState())
    val state = _state.asStateFlow()

    private val _effect = Channel<SavedOrdersEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeSavedOrdersUseCase().collect { savedOrders ->
                _state.update { current ->
                    val stillExists = current.selectedOrderId?.let { id ->
                        savedOrders.any { it.id == id }
                    } == true
                    val nextSelectedId = if (stillExists) {
                        current.selectedOrderId
                    } else {
                        savedOrders.firstOrNull()?.id
                    }
                    current.copy(
                        orders = savedOrders,
                        selectedOrderId = nextSelectedId,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun handleIntent(intent: SavedOrdersIntent) {
        when (intent) {
            is SavedOrdersIntent.SelectOrder -> {
                _state.update { it.copy(selectedOrderId = intent.orderId) }
            }
            is SavedOrdersIntent.RemoveOrder -> removeOrder(intent.orderId)
            is SavedOrdersIntent.UpdateOrderStatus -> updateOrderStatus(intent.orderId, intent.newStatus)
        }
    }

    private fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        if (_state.value.isUpdatingStatus) return
        _state.update { it.copy(isUpdatingStatus = true) }
        viewModelScope.launch {
            try {
                updateOrderStatusUseCase(orderId, newStatus)
                    .onSuccess { updated ->
                        if (updated != null) {
                            upsertSavedOrderUseCase(updated)
                            _effect.send(SavedOrdersEffect.ShowStatusUpdated)
                        }
                    }
                    .onFailure { error ->
                        val message = error.message?.takeIf { it.isNotBlank() } ?: "Failed to update order status"
                        _effect.send(SavedOrdersEffect.ShowError(message))
                    }
            } finally {
                _state.update { it.copy(isUpdatingStatus = false) }
            }
        }
    }

    private fun removeOrder(orderId: String) {
        viewModelScope.launch {
            removeSavedOrderUseCase(orderId).onFailure { error ->
                error.message?.takeIf { it.isNotBlank() }?.let { message ->
                    _effect.send(SavedOrdersEffect.ShowError(message))
                }
            }
        }
    }
}
