package com.example.merchant_hub.ui.onboarding.mvi

data class OnboardingState(
    val currentPage: Int = 0,
    val isCompleted: Boolean = false
)

sealed interface OnboardingIntent {
    data class PageChanged(val page: Int) : OnboardingIntent
    data object NextPage : OnboardingIntent
    data object PreviousPage : OnboardingIntent
    data object Skip : OnboardingIntent
    data object Complete : OnboardingIntent
}

sealed interface OnboardingEffect {
    data object NavigateToAuth : OnboardingEffect
}
