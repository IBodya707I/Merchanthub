package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.repository.MerchantRepository

class GetOrderDetailsUseCase(
    private val repository: MerchantRepository
) {
    suspend operator fun invoke(id: String): Result<OrderItem?> {
        return repository.getOrderById(id)
    }
}
