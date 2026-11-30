package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.repository.MerchantRepository

class UpdateOrderStatusUseCase(
    private val repository: MerchantRepository
) {
    suspend operator fun invoke(id: String, newStatus: OrderStatus): Result<OrderItem?> {
        return repository.updateOrderStatus(id, newStatus)
    }
}
