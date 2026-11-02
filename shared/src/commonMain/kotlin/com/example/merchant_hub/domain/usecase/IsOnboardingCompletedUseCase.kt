package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.OnboardingRepository

class IsOnboardingCompletedUseCase(
    private val repository: OnboardingRepository
) {
    operator fun invoke(): Boolean {
        return repository.isOnboardingCompleted()
    }
}
