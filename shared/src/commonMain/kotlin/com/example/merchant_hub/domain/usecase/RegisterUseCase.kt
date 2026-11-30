package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.AuthRepository

class RegisterUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        userName: String,
        email: String,
        password: String,
        fullName: String
    ): Result<Unit> {
        return repository.register(userName, email, password, fullName)
    }
}
