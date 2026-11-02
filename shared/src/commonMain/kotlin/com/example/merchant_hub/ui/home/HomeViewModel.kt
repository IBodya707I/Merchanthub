package com.example.merchant_hub.ui.home

import androidx.lifecycle.ViewModel
import com.example.merchant_hub.domain.usecase.IsOnboardingCompletedUseCase
import com.example.merchant_hub.domain.usecase.ResetOnboardingUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HomeViewModel(
    private val isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase,
    private val resetOnboardingUseCase: ResetOnboardingUseCase
) : ViewModel() {

    private val _isOnboardingCompleted = MutableStateFlow(isOnboardingCompletedUseCase())
    val isOnboardingCompleted = _isOnboardingCompleted.asStateFlow()

    fun checkOnboardingStatus(): Boolean {
        val completed = isOnboardingCompletedUseCase()
        _isOnboardingCompleted.update { completed }
        return completed
    }

    fun resetOnboarding() {
        resetOnboardingUseCase()
        _isOnboardingCompleted.update { false }
    }
}
