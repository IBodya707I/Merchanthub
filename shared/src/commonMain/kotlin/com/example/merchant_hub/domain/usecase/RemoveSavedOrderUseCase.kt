package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.SavedOrdersRepository

class RemoveSavedOrderUseCase(
    private val repository: SavedOrdersRepository
) {
    suspend operator fun invoke(orderId: String): Result<Unit> =
        repository.removeSavedOrder(orderId)
}
