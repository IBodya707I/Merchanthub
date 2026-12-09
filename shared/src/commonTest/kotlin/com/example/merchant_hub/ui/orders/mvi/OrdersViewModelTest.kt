package com.example.merchant_hub.ui.orders.mvi

import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.usecase.GetOrderDetailsUseCase
import com.example.merchant_hub.domain.usecase.GetOrdersPageUseCase
import com.example.merchant_hub.domain.usecase.ObserveSavedOrderIdsUseCase
import com.example.merchant_hub.domain.usecase.ToggleSaveOrderUseCase
import com.example.merchant_hub.domain.usecase.UpdateOrderStatusUseCase
import com.example.merchant_hub.domain.usecase.UpsertSavedOrderUseCase
import com.example.merchant_hub.testutil.FakeMerchantRepository
import com.example.merchant_hub.testutil.FakeSavedOrdersRepository
import com.example.merchant_hub.testutil.sampleOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class OrdersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var merchantRepository: FakeMerchantRepository
    private lateinit var savedOrdersRepository: FakeSavedOrdersRepository
    private lateinit var viewModel: OrdersViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        merchantRepository = FakeMerchantRepository()
        savedOrdersRepository = FakeSavedOrdersRepository(
            initialOrders = listOf(sampleOrder(id = "ord-1", status = OrderStatus.PENDING))
        )
        viewModel = OrdersViewModel(
            getOrdersPageUseCase = GetOrdersPageUseCase(merchantRepository),
            getOrderDetailsUseCase = GetOrderDetailsUseCase(merchantRepository),
            updateOrderStatusUseCase = UpdateOrderStatusUseCase(merchantRepository),
            observeSavedOrderIdsUseCase = ObserveSavedOrderIdsUseCase(savedOrdersRepository),
            toggleSaveOrderUseCase = ToggleSaveOrderUseCase(savedOrdersRepository),
            upsertSavedOrderUseCase = UpsertSavedOrderUseCase(savedOrdersRepository)
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun observesSavedIdsAndUpdatesSearchAndStatusFilter() = runTest(testDispatcher) {
        advanceUntilIdle()
        assertEquals(setOf("ord-1"), viewModel.state.value.savedOrderIds)

        viewModel.handleIntent(OrdersIntent.SearchQueryChanged("Коваль"))
        viewModel.handleIntent(OrdersIntent.StatusFilterSelected(OrderStatus.CONFIRMED))

        assertEquals("Коваль", viewModel.state.value.searchQuery)
        assertEquals(OrderStatus.CONFIRMED, viewModel.state.value.selectedStatus)
    }

    @Test
    fun selectOrderAppliesFallbackThenReplacesWithFetchedDetails() = runTest(testDispatcher) {
        val fallback = sampleOrder(id = "ord-2", customerName = "Fallback Name")
        val full = sampleOrder(id = "ord-2", customerName = "Fetched Full Name")
        merchantRepository.orderByIdResult = Result.success(full)

        viewModel.handleIntent(OrdersIntent.SelectOrder(orderId = "ord-2", fallback = fallback))
        assertEquals("Fallback Name", viewModel.state.value.selectedOrder?.customerName)

        advanceUntilIdle()
        assertEquals("Fetched Full Name", viewModel.state.value.selectedOrder?.customerName)
    }

    @Test
    fun updateOrderStatusUpdatesSelectedAndSavedOrderAndEmitsEffects() = runTest(testDispatcher) {
        advanceUntilIdle()
        val initial = sampleOrder(id = "ord-1", status = OrderStatus.PENDING)
        val updated = sampleOrder(id = "ord-1", status = OrderStatus.CONFIRMED)
        merchantRepository.orderByIdResult = Result.success(initial)
        merchantRepository.updateStatusHandler = { _, _ -> Result.success(updated) }

        viewModel.handleIntent(OrdersIntent.SelectOrder("ord-1", initial))
        advanceUntilIdle()

        viewModel.handleIntent(OrdersIntent.UpdateOrderStatus("ord-1", OrderStatus.CONFIRMED))
        advanceUntilIdle()

        assertEquals(OrderStatus.CONFIRMED, viewModel.state.value.selectedOrder?.status)
        assertEquals(listOf(updated), savedOrdersRepository.upsertedOrders)
        val emitted = viewModel.effect.take(2).toList()
        assertEquals(listOf(OrdersEffect.ShowStatusUpdated, OrdersEffect.RefreshOrders), emitted)
    }

    @Test
    fun updateStatusFailureAndToggleSaveFailureEmitShowError() = runTest(testDispatcher) {
        merchantRepository.updateStatusHandler = { _, _ ->
            Result.failure(IllegalStateException("Version conflict"))
        }
        viewModel.handleIntent(OrdersIntent.UpdateOrderStatus("ord-1", OrderStatus.SHIPPED))
        advanceUntilIdle()
        assertEquals(OrdersEffect.ShowError("Version conflict"), viewModel.effect.first())

        savedOrdersRepository.toggleResultOverride = Result.failure(IllegalStateException("Disk full"))
        viewModel.handleIntent(OrdersIntent.ToggleSaveOrder(sampleOrder(id = "ord-3")))
        advanceUntilIdle()
        assertEquals(OrdersEffect.ShowError("Disk full"), viewModel.effect.first())
    }

    @Test
    fun confirmAllPendingUpdatesEachPendingOrderAndEmitsRefresh() = runTest(testDispatcher) {
        advanceUntilIdle()
        viewModel.handleIntent(OrdersIntent.ConfirmAllPending(listOf("ord-1", "ord-2")))
        advanceUntilIdle()

        assertEquals(
            listOf("ord-1" to OrderStatus.CONFIRMED, "ord-2" to OrderStatus.CONFIRMED),
            merchantRepository.updatedStatusCalls
        )
        assertEquals(1, savedOrdersRepository.upsertedOrders.size)
        assertEquals(OrdersEffect.RefreshOrders, viewModel.effect.first())
    }
}
