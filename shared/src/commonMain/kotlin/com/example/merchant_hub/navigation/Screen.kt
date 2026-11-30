package com.example.merchant_hub.navigation

sealed interface Screen {
    data object Onboarding : Screen
    data object Auth : Screen
    data object Home : Screen
    data object NewOrder : Screen
}
