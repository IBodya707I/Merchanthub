package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.repository.SavedOrdersRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavedOrdersUseCase(
    private val repository: SavedOrdersRepository
) {
    operator fun invoke(): Flow<List<OrderItem>> = repository.observeSavedOrders()
}
