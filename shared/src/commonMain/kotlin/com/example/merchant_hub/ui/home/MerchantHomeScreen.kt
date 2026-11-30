package com.example.merchant_hub.ui.home

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
    initialOrderId: String? = null,
    onInitialOrderConsumed: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeOrderId by viewModel.activeOrderId.collectAsStateWithLifecycle()
    var hideBottomBar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.checkOnboardingStatus()
    }

    LaunchedEffect(initialOrderId) {
        if (initialOrderId != null) {
            viewModel.openOrder(initialOrderId)
            onInitialOrderConsumed()
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab != MainTab.ORDERS) {
            hideBottomBar = false
        }
    }

    MainShell(
        selectedTab = selectedTab,
        onSelectTab = { tab ->
            viewModel.selectTab(tab)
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
                        viewModel.selectTab(MainTab.ORDERS)
                    },
                    onOrderClick = { orderId ->
                        viewModel.openOrder(orderId)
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
