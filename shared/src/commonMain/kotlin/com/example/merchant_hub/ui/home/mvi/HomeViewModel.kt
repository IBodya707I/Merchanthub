package com.example.merchant_hub.ui.home.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.usecase.IsOnboardingCompletedUseCase
import com.example.merchant_hub.domain.usecase.LogoutUseCase
import com.example.merchant_hub.domain.usecase.ResetOnboardingUseCase
import com.example.merchant_hub.ui.main.MainTab
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase,
    private val resetOnboardingUseCase: ResetOnboardingUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        HomeState(isOnboardingCompleted = isOnboardingCompletedUseCase())
    )
    val state = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.CheckOnboardingStatus -> {
                _state.update { it.copy(isOnboardingCompleted = isOnboardingCompletedUseCase()) }
            }
            is HomeIntent.SelectTab -> {
                _state.update {
                    it.copy(
                        selectedTab = intent.tab,
                        activeOrderId = null
                    )
                }
            }
            is HomeIntent.OpenOrder -> {
                _state.update {
                    it.copy(
                        activeOrderId = intent.orderId,
                        selectedTab = MainTab.ORDERS
                    )
                }
            }
            is HomeIntent.OpenOrdersWithFilter -> {
                _state.update {
                    it.copy(
                        selectedTab = MainTab.ORDERS,
                        activeOrderId = null,
                        ordersInitialStatusFilter = intent.status,
                        ordersFilterVersion = it.ordersFilterVersion + 1
                    )
                }
            }
            HomeIntent.ClearActiveOrder -> {
                _state.update { it.copy(activeOrderId = null) }
            }
            HomeIntent.ResetOnboarding -> {
                resetOnboardingUseCase()
                _state.update {
                    it.copy(
                        isOnboardingCompleted = false,
                        selectedTab = MainTab.DASHBOARD,
                        activeOrderId = null
                    )
                }
                viewModelScope.launch {
                    _effect.send(HomeEffect.NavigateToOnboarding)
                }
            }
            HomeIntent.Logout -> {
                viewModelScope.launch {
                    logoutUseCase()
                    _state.update {
                        it.copy(
                            selectedTab = MainTab.DASHBOARD,
                            activeOrderId = null
                        )
                    }
                    _effect.send(HomeEffect.NavigateToAuth)
                }
            }
        }
    }
}
