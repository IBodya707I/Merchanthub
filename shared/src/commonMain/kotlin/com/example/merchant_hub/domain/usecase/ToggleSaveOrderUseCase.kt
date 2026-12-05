package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.repository.SavedOrdersRepository

class ToggleSaveOrderUseCase(
    private val repository: SavedOrdersRepository
) {
    suspend operator fun invoke(order: OrderItem): Result<Boolean> =
        repository.toggleSaveOrder(order)
}
