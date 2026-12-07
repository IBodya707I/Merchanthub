package com.example.merchant_hub.ui.home.mvi

import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.ui.main.MainTab

data class HomeState(
    val isOnboardingCompleted: Boolean = false,
    val selectedTab: MainTab = MainTab.DASHBOARD,
    val activeOrderId: String? = null,
    val ordersInitialStatusFilter: OrderStatus? = null,
    val ordersFilterVersion: Int = 0
)

sealed interface HomeIntent {
    data object CheckOnboardingStatus : HomeIntent
    data class SelectTab(val tab: MainTab) : HomeIntent
    data class OpenOrder(val orderId: String) : HomeIntent
    data class OpenOrdersWithFilter(val status: OrderStatus?) : HomeIntent
    data object ClearActiveOrder : HomeIntent
    data object ResetOnboarding : HomeIntent
    data object Logout : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToOnboarding : HomeEffect
    data object NavigateToAuth : HomeEffect
}
