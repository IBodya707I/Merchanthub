package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.repository.MerchantRepository

class CreateCustomerUseCase(
    private val repository: MerchantRepository
) {
    suspend operator fun invoke(
        fullName: String,
        phone: String,
        email: String? = null
    ): Result<CustomerItem> {
        return repository.createCustomer(
            fullName = fullName,
            phone = phone,
            email = email
        )
    }
}
