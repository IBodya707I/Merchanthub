package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.OnboardingRepository

class ResetOnboardingUseCase(
    private val repository: OnboardingRepository
) {
    operator fun invoke() {
        repository.setOnboardingCompleted(false)
    }
}
