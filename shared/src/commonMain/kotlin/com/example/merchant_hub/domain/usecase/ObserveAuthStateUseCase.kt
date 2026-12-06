package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveAuthStateUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke(): StateFlow<Boolean> {
        return repository.observeAuthState()
    }
}
