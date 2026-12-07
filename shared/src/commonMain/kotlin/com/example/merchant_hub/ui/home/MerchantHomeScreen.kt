package com.example.merchant_hub.ui.home

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.ui.customers.CustomersScreen
import com.example.merchant_hub.ui.dashboard.DashboardScreen
import com.example.merchant_hub.ui.home.mvi.HomeEffect
import com.example.merchant_hub.ui.home.mvi.HomeIntent
import com.example.merchant_hub.ui.home.mvi.HomeViewModel
import com.example.merchant_hub.ui.main.MainShell
import com.example.merchant_hub.ui.main.MainTab
import com.example.merchant_hub.ui.orders.OrdersAdaptiveScreen
import com.example.merchant_hub.ui.saved.SavedOrdersScreen
import com.example.merchant_hub.ui.settings.SettingsScreen
import kotlinx.coroutines.flow.collectLatest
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
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedTab = state.selectedTab
    val activeOrderId = state.activeOrderId
    var hideBottomBar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(HomeIntent.CheckOnboardingStatus)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                HomeEffect.NavigateToOnboarding -> onResetOnboarding()
                HomeEffect.NavigateToAuth -> onLogout()
            }
        }
    }

    LaunchedEffect(initialOrderId) {
        if (initialOrderId != null) {
            viewModel.handleIntent(HomeIntent.OpenOrder(initialOrderId))
            onInitialOrderConsumed()
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab != MainTab.ORDERS && selectedTab != MainTab.SAVED) {
            hideBottomBar = false
        }
    }

    MainShell(
        selectedTab = selectedTab,
        onSelectTab = { tab ->
            viewModel.handleIntent(HomeIntent.SelectTab(tab))
        },
        onNewOrderClick = onNewOrderClick,
        isDarkMode = isDarkMode,
        onToggleDarkMode = onToggleDarkMode,
        hideBottomBarOnCompact = hideBottomBar && (selectedTab == MainTab.ORDERS || selectedTab == MainTab.SAVED)
    ) { contentModifier ->
        when (selectedTab) {
            MainTab.DASHBOARD -> {
                DashboardScreen(
                    onNewOrderClick = onNewOrderClick,
                    onOpenOrders = {
                        viewModel.handleIntent(HomeIntent.OpenOrdersWithFilter(null))
                    },
                    onOpenPendingOrders = {
                        viewModel.handleIntent(HomeIntent.OpenOrdersWithFilter(OrderStatus.PENDING))
                    },
                    onOpenSaved = {
                        viewModel.handleIntent(HomeIntent.SelectTab(MainTab.SAVED))
                    },
                    onOrderClick = { orderId ->
                        viewModel.handleIntent(HomeIntent.OpenOrder(orderId))
                    },
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = onToggleDarkMode,
                    modifier = contentModifier
                )
            }
            MainTab.ORDERS -> {
                OrdersAdaptiveScreen(
                    initialOrderId = activeOrderId,
                    onInitialOrderConsumed = {
                        viewModel.handleIntent(HomeIntent.ClearActiveOrder)
                    },
                    initialStatusFilter = state.ordersInitialStatusFilter,
                    filterTriggerVersion = state.ordersFilterVersion,
                    onNewOrderClick = onNewOrderClick,
                    onOpenSaved = {
                        viewModel.handleIntent(HomeIntent.SelectTab(MainTab.SAVED))
                    },
                    onDetailFullScreenChanged = { isFullScreen ->
                        hideBottomBar = isFullScreen
                    },
                    modifier = contentModifier
                )
            }
            MainTab.SAVED -> {
                SavedOrdersScreen(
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
                        viewModel.handleIntent(HomeIntent.ResetOnboarding)
                    },
                    onLogout = {
                        viewModel.handleIntent(HomeIntent.Logout)
                    },
                    modifier = contentModifier
                )
            }
        }
    }
}
