package com.example.merchant_hub.ui.customers.mvi

import com.example.merchant_hub.domain.model.CustomerTier
import com.example.merchant_hub.domain.model.PaginatedResponse
import com.example.merchant_hub.domain.usecase.CreateCustomerUseCase
import com.example.merchant_hub.domain.usecase.GetCustomersPageUseCase
import com.example.merchant_hub.testutil.FakeMerchantRepository
import com.example.merchant_hub.testutil.sampleCustomer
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
class CustomersViewModelTest {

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
    fun initialLoadComputesStatsAndSearchFiltersWithoutOverwritingStats() = runTest(testDispatcher) {
        val c1 = sampleCustomer(id = "c1", tier = CustomerTier.VIP, ordersCount = 3, ltv = 10000.0)
        val c2 = sampleCustomer(id = "c2", tier = CustomerTier.NEW, ordersCount = 0, ltv = 0.0)
        merchantRepository.customersPageResult = Result.success(
            PaginatedResponse(items = listOf(c1, c2), page = 1, pageSize = 50, totalCount = 2, hasMore = false)
        )

        val viewModel = CustomersViewModel(
            getCustomersPageUseCase = GetCustomersPageUseCase(merchantRepository),
            createCustomerUseCase = CreateCustomerUseCase(merchantRepository)
        )
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(2, viewModel.state.value.totalCustomersCount)
        assertEquals(1, viewModel.state.value.activeBuyersCount)
        assertEquals(5000.0, viewModel.state.value.avgLtv)

        merchantRepository.customersPageResult = Result.success(
            PaginatedResponse(items = listOf(c1), page = 1, pageSize = 50, totalCount = 1, hasMore = false)
        )
        viewModel.handleIntent(CustomersIntent.TierSelected(CustomerTier.VIP))
        advanceUntilIdle()

        assertEquals(CustomerTier.VIP, viewModel.state.value.selectedTier)
        assertEquals(listOf(c1), viewModel.state.value.customers)
        assertEquals(2, viewModel.state.value.totalCustomersCount)
    }

    @Test
    fun createCustomerSuccessAndFailureUpdateDialogAndEmitEffect() = runTest(testDispatcher) {
        val viewModel = CustomersViewModel(
            getCustomersPageUseCase = GetCustomersPageUseCase(merchantRepository),
            createCustomerUseCase = CreateCustomerUseCase(merchantRepository)
        )
        advanceUntilIdle()

        viewModel.handleIntent(CustomersIntent.OpenCreateDialog)
        assertTrue(viewModel.state.value.isCreateDialogVisible)

        merchantRepository.createCustomerResult = Result.failure(IllegalArgumentException("Invalid phone"))
        viewModel.handleIntent(CustomersIntent.CreateCustomer("Олег", "123", ""))
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isCreateDialogVisible)
        assertFalse(viewModel.state.value.isCreatingCustomer)
        assertEquals("Invalid phone", viewModel.state.value.createErrorMessage)

        merchantRepository.createCustomerResult = Result.success(sampleCustomer(id = "c-new"))
        viewModel.handleIntent(CustomersIntent.CreateCustomer("Олег Коваль", "+380501234567", "oleg@hub.ua"))
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isCreateDialogVisible)
        assertNull(viewModel.state.value.createErrorMessage)
        assertEquals(CustomersEffect.CustomerCreated, viewModel.effect.first())
    }

    @Test
    fun loadFailureEmitsShowError() = runTest(testDispatcher) {
        merchantRepository.customersPageResult = Result.failure(IllegalStateException("Customers fetch failed"))
        val viewModel = CustomersViewModel(
            getCustomersPageUseCase = GetCustomersPageUseCase(merchantRepository),
            createCustomerUseCase = CreateCustomerUseCase(merchantRepository)
        )
        advanceUntilIdle()

        assertEquals("Customers fetch failed", viewModel.state.value.errorMessage)
        assertEquals(CustomersEffect.ShowError("Customers fetch failed"), viewModel.effect.first())
    }
}
