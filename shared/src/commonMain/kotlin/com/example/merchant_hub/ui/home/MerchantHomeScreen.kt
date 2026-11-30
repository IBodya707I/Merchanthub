package com.example.merchant_hub.ui.home

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.ui.customers.CustomersScreen
import com.example.merchant_hub.ui.dashboard.DashboardScreen
import com.example.merchant_hub.ui.main.MainShell
import com.example.merchant_hub.ui.main.MainTab
import com.example.merchant_hub.ui.orders.OrdersAdaptiveScreen
import com.example.merchant_hub.ui.settings.SettingsScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MerchantHomeScreen(
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onNewOrderClick: () -> Unit,
    onResetOnboarding: () -> Unit,
    onLogout: () -> Unit,
    initialTab: MainTab = MainTab.DASHBOARD,
    initialOrderId: String? = null,
    viewModel: HomeViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var activeOrderId by remember(initialOrderId) { mutableStateOf(initialOrderId) }
    var hideBottomBar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.checkOnboardingStatus()
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab != MainTab.ORDERS) {
            hideBottomBar = false
        }
    }

    MainShell(
        selectedTab = selectedTab,
        onSelectTab = { tab ->
            selectedTab = tab
        },
        onNewOrderClick = onNewOrderClick,
        isDarkMode = isDarkMode,
        onToggleDarkMode = onToggleDarkMode,
        hideBottomBarOnCompact = hideBottomBar && selectedTab == MainTab.ORDERS
    ) { contentModifier ->
        when (selectedTab) {
            MainTab.DASHBOARD -> {
                DashboardScreen(
                    onNewOrderClick = onNewOrderClick,
                    onOpenOrders = {
                        selectedTab = MainTab.ORDERS
                    },
                    onOrderClick = { orderId ->
                        activeOrderId = orderId
                        selectedTab = MainTab.ORDERS
                    },
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = onToggleDarkMode,
                    modifier = contentModifier
                )
            }
            MainTab.ORDERS -> {
                OrdersAdaptiveScreen(
                    initialOrderId = activeOrderId,
                    onNewOrderClick = onNewOrderClick,
                    onDetailFullScreenChanged = { isFullScreen ->
                        hideBottomBar = isFullScreen
                    },
                    modifier = contentModifier
                )
            }
            MainTab.CUSTOMERS -> {
                CustomersScreen(modifier = contentModifier)
            }
            MainTab.SETTINGS -> {
                SettingsScreen(
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = onToggleDarkMode,
                    onLanguageChange = onLanguageChange,
                    onResetOnboarding = {
                        viewModel.resetOnboarding()
                        onResetOnboarding()
                    },
                    onLogout = {
                        viewModel.logout {
                            onLogout()
                        }
                    },
                    modifier = contentModifier
                )
            }
        }
    }
}
