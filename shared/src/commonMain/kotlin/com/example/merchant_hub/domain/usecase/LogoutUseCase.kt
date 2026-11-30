package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.AuthRepository

class LogoutUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke() {
        repository.logout()
    }
}
