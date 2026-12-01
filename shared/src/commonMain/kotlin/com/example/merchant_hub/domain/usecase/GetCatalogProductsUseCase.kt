package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.CatalogProduct
import com.example.merchant_hub.domain.repository.MerchantRepository

class GetCatalogProductsUseCase(
    private val repository: MerchantRepository
) {
    suspend operator fun invoke(): Result<List<CatalogProduct>> {
        return repository.getCatalogProducts()
    }
}
