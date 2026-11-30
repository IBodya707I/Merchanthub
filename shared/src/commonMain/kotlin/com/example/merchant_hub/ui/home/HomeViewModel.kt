package com.example.merchant_hub.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.usecase.IsOnboardingCompletedUseCase
import com.example.merchant_hub.domain.usecase.LogoutUseCase
import com.example.merchant_hub.domain.usecase.ResetOnboardingUseCase
import com.example.merchant_hub.ui.main.MainTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase,
    private val resetOnboardingUseCase: ResetOnboardingUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _isOnboardingCompleted = MutableStateFlow(isOnboardingCompletedUseCase())
    val isOnboardingCompleted = _isOnboardingCompleted.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.DASHBOARD)
    val selectedTab = _selectedTab.asStateFlow()

    private val _activeOrderId = MutableStateFlow<String?>(null)
    val activeOrderId = _activeOrderId.asStateFlow()

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun openOrder(orderId: String) {
        _activeOrderId.value = orderId
        _selectedTab.value = MainTab.ORDERS
    }

    fun checkOnboardingStatus(): Boolean {
        val completed = isOnboardingCompletedUseCase()
        _isOnboardingCompleted.update { completed }
        return completed
    }

    fun resetOnboarding() {
        resetOnboardingUseCase()
        _isOnboardingCompleted.update { false }
        _selectedTab.value = MainTab.DASHBOARD
        _activeOrderId.value = null
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            _selectedTab.value = MainTab.DASHBOARD
            _activeOrderId.value = null
            onComplete()
        }
    }
}
