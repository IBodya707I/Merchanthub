package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.AuthRepository

class IsUserAuthenticatedUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke(): Boolean {
        return repository.isAuthenticated()
    }
}
