package com.example.merchant_hub.ui.saved.mvi

import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.usecase.ObserveSavedOrdersUseCase
import com.example.merchant_hub.domain.usecase.RemoveSavedOrderUseCase
import com.example.merchant_hub.domain.usecase.UpdateOrderStatusUseCase
import com.example.merchant_hub.domain.usecase.UpsertSavedOrderUseCase
import com.example.merchant_hub.testutil.FakeMerchantRepository
import com.example.merchant_hub.testutil.FakeSavedOrdersRepository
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

@OptIn(ExperimentalCoroutinesApi::class)
class SavedOrdersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var merchantRepository: FakeMerchantRepository
    private lateinit var savedOrdersRepository: FakeSavedOrdersRepository
    private lateinit var viewModel: SavedOrdersViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        merchantRepository = FakeMerchantRepository()
        savedOrdersRepository = FakeSavedOrdersRepository(
            initialOrders = listOf(
                sampleOrder(id = "ord-1", status = OrderStatus.PENDING),
                sampleOrder(id = "ord-2", status = OrderStatus.CONFIRMED)
            )
        )
        viewModel = SavedOrdersViewModel(
            observeSavedOrdersUseCase = ObserveSavedOrdersUseCase(savedOrdersRepository),
            removeSavedOrderUseCase = RemoveSavedOrderUseCase(savedOrdersRepository),
            updateOrderStatusUseCase = UpdateOrderStatusUseCase(merchantRepository),
            upsertSavedOrderUseCase = UpsertSavedOrderUseCase(savedOrdersRepository)
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun observesSavedOrdersAndMaintainsSelectionOnRemoval() = runTest(testDispatcher) {
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(2, viewModel.state.value.orders.size)
        assertEquals("ord-1", viewModel.state.value.selectedOrderId)

        viewModel.handleIntent(SavedOrdersIntent.SelectOrder("ord-2"))
        assertEquals("ord-2", viewModel.state.value.selectedOrderId)

        viewModel.handleIntent(SavedOrdersIntent.RemoveOrder("ord-2"))
        advanceUntilIdle()

        assertEquals(listOf("ord-2"), savedOrdersRepository.removedIds)
        assertEquals(listOf("ord-1"), viewModel.state.value.orders.map { it.id })
        assertEquals("ord-1", viewModel.state.value.selectedOrderId)
    }

    @Test
    fun updateOrderStatusUpsertsSavedCopyAndEmitsStatusUpdated() = runTest(testDispatcher) {
        val updated = sampleOrder(id = "ord-1", status = OrderStatus.SHIPPED)
        merchantRepository.updateStatusHandler = { _, _ -> Result.success(updated) }

        advanceUntilIdle()
        viewModel.handleIntent(SavedOrdersIntent.UpdateOrderStatus("ord-1", OrderStatus.SHIPPED))
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isUpdatingStatus)
        assertEquals(listOf(updated), savedOrdersRepository.upsertedOrders)
        assertEquals(SavedOrdersEffect.ShowStatusUpdated, viewModel.effect.first())
    }

    @Test
    fun updateOrderStatusFailureEmitsShowErrorEffect() = runTest(testDispatcher) {
        merchantRepository.updateStatusHandler = { _, _ ->
            Result.failure(IllegalStateException("Network timeout"))
        }

        advanceUntilIdle()
        viewModel.handleIntent(SavedOrdersIntent.UpdateOrderStatus("ord-1", OrderStatus.CONFIRMED))
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isUpdatingStatus)
        assertEquals(SavedOrdersEffect.ShowError("Network timeout"), viewModel.effect.first())
    }
}
