package com.example.merchant_hub.ui.neworder.mvi

import com.example.merchant_hub.domain.model.FulfillmentMethod
import com.example.merchant_hub.domain.model.PaginatedResponse
import com.example.merchant_hub.domain.usecase.CreateCustomerUseCase
import com.example.merchant_hub.domain.usecase.CreateOrderUseCase
import com.example.merchant_hub.domain.usecase.GetCatalogProductsUseCase
import com.example.merchant_hub.domain.usecase.GetCustomersPageUseCase
import com.example.merchant_hub.testutil.FakeMerchantRepository
import com.example.merchant_hub.testutil.sampleCustomer
import com.example.merchant_hub.testutil.sampleOrder
import com.example.merchant_hub.testutil.sampleProduct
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NewOrderViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var merchantRepository: FakeMerchantRepository
    private lateinit var viewModel: NewOrderViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        merchantRepository = FakeMerchantRepository().apply {
            customersPageResult = Result.success(
                PaginatedResponse(
                    items = listOf(sampleCustomer(id = "c-1", fullName = "Олена Коваль")),
                    page = 1,
                    pageSize = 100,
                    totalCount = 1,
                    hasMore = false
                )
            )
            catalogResult = Result.success(
                listOf(
                    sampleProduct(id = "p-1", sku = "SKU-1", name = "Perfume A", unitPrice = 1500.0),
                    sampleProduct(id = "p-2", sku = "SKU-2", name = "Perfume B", unitPrice = 2200.0)
                )
            )
        }
        viewModel = NewOrderViewModel(
            getCatalogProductsUseCase = GetCatalogProductsUseCase(merchantRepository),
            getCustomersPageUseCase = GetCustomersPageUseCase(merchantRepository),
            createOrderUseCase = CreateOrderUseCase(merchantRepository),
            createCustomerUseCase = CreateCustomerUseCase(merchantRepository)
        )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialLoadSelectsFirstCustomerAndProductAndSupportsCartMutations() = runTest(testDispatcher) {
        advanceUntilIdle()
        assertEquals("c-1", viewModel.state.value.selectedCustomerId)
        assertEquals(1, viewModel.state.value.lineItems.size)
        assertEquals("p-1", viewModel.state.value.lineItems[0].productId)

        viewModel.handleIntent(NewOrderIntent.AddCatalogProduct("p-1"))
        assertEquals(2, viewModel.state.value.lineItems[0].quantity)

        viewModel.handleIntent(NewOrderIntent.AddCatalogProduct("p-2"))
        assertEquals(2, viewModel.state.value.lineItems.size)

        viewModel.handleIntent(NewOrderIntent.UpdateQuantity(index = 0, delta = -1))
        assertEquals(1, viewModel.state.value.lineItems[0].quantity)
        viewModel.handleIntent(NewOrderIntent.UpdateQuantity(index = 0, delta = -1))
        assertEquals(1, viewModel.state.value.lineItems[0].quantity)

        viewModel.handleIntent(NewOrderIntent.RemoveLineItem(1))
        assertEquals(1, viewModel.state.value.lineItems.size)

        viewModel.handleIntent(NewOrderIntent.ClearDraft)
        assertTrue(viewModel.state.value.lineItems.isEmpty())
        assertTrue(viewModel.state.value.isProductPickerExpanded)

        viewModel.handleIntent(NewOrderIntent.ResetDraft)
        assertEquals(1, viewModel.state.value.lineItems.size)
        assertFalse(viewModel.state.value.isProductPickerExpanded)
    }

    @Test
    fun createCustomerInNewOrderPrependsAndSelectsNewCustomer() = runTest(testDispatcher) {
        advanceUntilIdle()
        val created = sampleCustomer(id = "c-new", fullName = "Новий Клієнт")
        merchantRepository.createCustomerResult = Result.success(created)

        viewModel.handleIntent(NewOrderIntent.OpenCreateCustomerDialog)
        assertTrue(viewModel.state.value.isCreateCustomerDialogVisible)

        viewModel.handleIntent(NewOrderIntent.CreateCustomer("Новий Клієнт", "+380991112233", ""))
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isCreateCustomerDialogVisible)
        assertEquals("c-new", viewModel.state.value.selectedCustomerId)
        assertEquals("c-new", viewModel.state.value.customers.first().id)
    }

    @Test
    fun submitOrderResolvesSelfPickupAndHandlesSuccessAndFailure() = runTest(testDispatcher) {
        advanceUntilIdle()
        merchantRepository.createOrderResult = Result.success(sampleOrder(id = "ord-created"))

        viewModel.handleIntent(NewOrderIntent.FulfillmentChanged(FulfillmentMethod.SELF_PICKUP))
        viewModel.handleIntent(NewOrderIntent.NotesChanged("Pack nicely"))
        viewModel.handleIntent(NewOrderIntent.SubmitOrder)
        advanceUntilIdle()

        assertEquals("Самовивіз із магазину", merchantRepository.lastCreateOrderDestination)
        assertEquals("Pack nicely", merchantRepository.lastCreateOrderNotes)
        assertEquals(NewOrderEffect.OrderCreated("ord-created"), viewModel.effect.first())

        merchantRepository.createOrderResult = Result.failure(IllegalStateException("Insufficient stock"))
        viewModel.handleIntent(NewOrderIntent.SubmitOrder)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isSubmitting)
        assertEquals("Insufficient stock", viewModel.state.value.errorMessage)
        assertEquals(NewOrderEffect.ShowError("Insufficient stock"), viewModel.effect.first())
    }
}
