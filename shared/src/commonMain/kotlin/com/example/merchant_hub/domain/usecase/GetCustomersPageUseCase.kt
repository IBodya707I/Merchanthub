package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.CustomerTier
import com.example.merchant_hub.domain.model.PaginatedResponse
import com.example.merchant_hub.domain.repository.MerchantRepository

class GetCustomersPageUseCase(
    private val repository: MerchantRepository
) {
    suspend operator fun invoke(
        page: Int,
        size: Int,
        query: String = "",
        tierFilter: CustomerTier? = null,
        cityFilter: String? = null
    ): Result<PaginatedResponse<CustomerItem>> {
        return repository.getCustomersPage(page, size, query, tierFilter, cityFilter)
    }
}
