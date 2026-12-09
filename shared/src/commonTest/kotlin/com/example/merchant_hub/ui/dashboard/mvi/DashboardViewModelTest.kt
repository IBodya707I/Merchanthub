package com.example.merchant_hub.ui.dashboard.mvi

import com.example.merchant_hub.domain.model.DashboardPeriod
import com.example.merchant_hub.domain.model.PaginatedResponse
import com.example.merchant_hub.domain.usecase.GetDashboardSummaryUseCase
import com.example.merchant_hub.domain.usecase.GetOrdersPageUseCase
import com.example.merchant_hub.testutil.FakeMerchantRepository
import com.example.merchant_hub.testutil.sampleDashboardSummary
import com.example.merchant_hub.testutil.sampleOrder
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

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var merchantRepository: FakeMerchantRepository

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        merchantRepository = FakeMerchantRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialLoadAndPeriodSelectionUpdateSummaryAndOrders() = runTest(testDispatcher) {
        val summary30d = sampleDashboardSummary(storeName = "Flagship 30d", revenue = 50000.0)
        val recent = listOf(sampleOrder(id = "ord-1"), sampleOrder(id = "ord-2"))
        merchantRepository.dashboardResult = Result.success(summary30d)
        merchantRepository.ordersPageResult = Result.success(PaginatedResponse(recent, 1, 4, 2, false))

        val viewModel = DashboardViewModel(
            getDashboardSummaryUseCase = GetDashboardSummaryUseCase(merchantRepository),
            getOrdersPageUseCase = GetOrdersPageUseCase(merchantRepository)
        )
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.errorMessage)
        assertEquals(summary30d, viewModel.state.value.summary)
        assertEquals(2, viewModel.state.value.recentOrders.size)

        val summary7d = sampleDashboardSummary(storeName = "Flagship 7d", revenue = 12000.0)
        merchantRepository.dashboardResult = Result.success(summary7d)
        viewModel.handleIntent(DashboardIntent.PeriodSelected(DashboardPeriod.LAST_7_DAYS))
        advanceUntilIdle()

        assertEquals(DashboardPeriod.LAST_7_DAYS, viewModel.state.value.selectedPeriod)
        assertEquals(summary7d, viewModel.state.value.summary)
        assertEquals(
            listOf(DashboardPeriod.LAST_30_DAYS, DashboardPeriod.LAST_7_DAYS),
            merchantRepository.requestedDashboardPeriods
        )
    }

    @Test
    fun loadFailureSetsErrorMessageAndEmitsShowError() = runTest(testDispatcher) {
        merchantRepository.dashboardResult = Result.failure(IllegalStateException("Gateway unavailable"))

        val viewModel = DashboardViewModel(
            getDashboardSummaryUseCase = GetDashboardSummaryUseCase(merchantRepository),
            getOrdersPageUseCase = GetOrdersPageUseCase(merchantRepository)
        )
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals("Gateway unavailable", viewModel.state.value.errorMessage)
        assertEquals(DashboardEffect.ShowError("Gateway unavailable"), viewModel.effect.first())
    }
}
