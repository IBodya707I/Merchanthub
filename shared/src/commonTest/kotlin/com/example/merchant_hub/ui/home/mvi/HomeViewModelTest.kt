package com.example.merchant_hub.ui.home.mvi

import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.usecase.IsOnboardingCompletedUseCase
import com.example.merchant_hub.domain.usecase.LogoutUseCase
import com.example.merchant_hub.domain.usecase.ResetOnboardingUseCase
import com.example.merchant_hub.testutil.FakeAuthRepository
import com.example.merchant_hub.testutil.FakeOnboardingRepository
import com.example.merchant_hub.ui.main.MainTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var onboardingRepository: FakeOnboardingRepository
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var viewModel: HomeViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        onboardingRepository = FakeOnboardingRepository(completed = true)
        authRepository = FakeAuthRepository(initialAuthenticated = true)
        viewModel = HomeViewModel(
            isOnboardingCompletedUseCase = IsOnboardingCompletedUseCase(onboardingRepository),
            resetOnboardingUseCase = ResetOnboardingUseCase(onboardingRepository),
            logoutUseCase = LogoutUseCase(authRepository)
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun tabOrderAndFilterIntentsUpdateHomeStateCorrectly() {
        assertTrue(viewModel.state.value.isOnboardingCompleted)

        viewModel.handleIntent(HomeIntent.OpenOrder("ord-55"))
        assertEquals(MainTab.ORDERS, viewModel.state.value.selectedTab)
        assertEquals("ord-55", viewModel.state.value.activeOrderId)

        viewModel.handleIntent(HomeIntent.ClearActiveOrder)
        assertNull(viewModel.state.value.activeOrderId)

        viewModel.handleIntent(HomeIntent.OpenOrdersWithFilter(OrderStatus.PENDING))
        assertEquals(MainTab.ORDERS, viewModel.state.value.selectedTab)
        assertEquals(OrderStatus.PENDING, viewModel.state.value.ordersInitialStatusFilter)
        assertEquals(1, viewModel.state.value.ordersFilterVersion)

        viewModel.handleIntent(HomeIntent.SelectTab(MainTab.CUSTOMERS))
        assertEquals(MainTab.CUSTOMERS, viewModel.state.value.selectedTab)
        assertNull(viewModel.state.value.activeOrderId)
    }

    @Test
    fun resetOnboardingAndLogoutUpdateStateAndEmitNavigationEffects() = runTest(testDispatcher) {
        viewModel.handleIntent(HomeIntent.OpenOrder("ord-9"))
        viewModel.handleIntent(HomeIntent.ResetOnboarding)
        advanceUntilIdle()

        assertFalse(onboardingRepository.completed)
        assertFalse(viewModel.state.value.isOnboardingCompleted)
        assertEquals(MainTab.DASHBOARD, viewModel.state.value.selectedTab)
        assertNull(viewModel.state.value.activeOrderId)
        assertEquals(HomeEffect.NavigateToOnboarding, viewModel.effect.first())

        viewModel.handleIntent(HomeIntent.SelectTab(MainTab.SAVED))
        viewModel.handleIntent(HomeIntent.Logout)
        advanceUntilIdle()

        assertEquals(1, authRepository.logoutCount)
        assertFalse(authRepository.isAuthenticated())
        assertEquals(MainTab.DASHBOARD, viewModel.state.value.selectedTab)
        assertEquals(HomeEffect.NavigateToAuth, viewModel.effect.first())
    }
}
