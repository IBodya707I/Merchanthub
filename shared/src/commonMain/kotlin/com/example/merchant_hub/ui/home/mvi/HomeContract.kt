package com.example.merchant_hub.ui.home.mvi

import com.example.merchant_hub.ui.main.MainTab

data class HomeState(
    val isOnboardingCompleted: Boolean = false,
    val selectedTab: MainTab = MainTab.DASHBOARD,
    val activeOrderId: String? = null
)

sealed interface HomeIntent {
    data object CheckOnboardingStatus : HomeIntent
    data class SelectTab(val tab: MainTab) : HomeIntent
    data class OpenOrder(val orderId: String) : HomeIntent
    data object ResetOnboarding : HomeIntent
    data object Logout : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToOnboarding : HomeEffect
    data object NavigateToAuth : HomeEffect
}
