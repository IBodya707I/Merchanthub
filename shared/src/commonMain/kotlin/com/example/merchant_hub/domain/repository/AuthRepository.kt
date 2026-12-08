package com.example.merchant_hub.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    suspend fun login(emailOrUserName: String, password: String): Result<Unit>
    suspend fun register(
        userName: String,
        email: String,
        password: String,
        fullName: String
    ): Result<Unit>
    suspend fun refreshSession(): Result<Unit>
    suspend fun logout()
    fun isAuthenticated(): Boolean
    fun observeAuthState(): StateFlow<Boolean>
}
