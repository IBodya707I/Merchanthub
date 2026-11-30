package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.DashboardSummary
import com.example.merchant_hub.domain.repository.MerchantRepository

class GetDashboardSummaryUseCase(
    private val repository: MerchantRepository
) {
    suspend operator fun invoke(): Result<DashboardSummary> {
        return repository.getDashboardSummary()
    }
}
