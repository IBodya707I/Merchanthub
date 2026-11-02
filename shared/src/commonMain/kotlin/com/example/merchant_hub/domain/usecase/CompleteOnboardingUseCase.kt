package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.OnboardingRepository

class CompleteOnboardingUseCase(
    private val repository: OnboardingRepository
) {
    operator fun invoke() {
        repository.setOnboardingCompleted(true)
    }
}
