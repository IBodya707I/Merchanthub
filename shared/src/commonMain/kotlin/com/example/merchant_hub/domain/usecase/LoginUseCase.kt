package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.AuthRepository

class LoginUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(emailOrUserName: String, password: String): Result<Unit> {
        return repository.login(emailOrUserName, password)
    }
}
