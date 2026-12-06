package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.model.PaginatedResponse
import com.example.merchant_hub.domain.repository.MerchantRepository

class GetOrdersPageUseCase(
    private val repository: MerchantRepository
) {
    suspend operator fun invoke(
        page: Int,
        size: Int,
        query: String = "",
        statusFilter: OrderStatus? = null
    ): Result<PaginatedResponse<OrderItem>> {
        return repository.getOrdersPage(
            page = page,
            size = size,
            query = query,
            statusFilter = statusFilter
        )
    }
}
