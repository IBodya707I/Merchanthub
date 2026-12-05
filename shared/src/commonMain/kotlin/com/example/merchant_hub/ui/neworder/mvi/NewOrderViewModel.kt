package com.example.merchant_hub.ui.neworder.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.model.FulfillmentMethod
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.usecase.CreateOrderUseCase
import com.example.merchant_hub.domain.usecase.GetCatalogProductsUseCase
import com.example.merchant_hub.domain.usecase.GetCustomersPageUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewOrderViewModel(
    private val getCatalogProductsUseCase: GetCatalogProductsUseCase,
    private val getCustomersPageUseCase: GetCustomersPageUseCase,
    private val createOrderUseCase: CreateOrderUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(NewOrderState())
    val state = _state.asStateFlow()

    private val _effect = Channel<NewOrderEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(NewOrderIntent.LoadInitialData)
    }

    fun handleIntent(intent: NewOrderIntent) {
        when (intent) {
            NewOrderIntent.LoadInitialData -> loadInitialData()
            NewOrderIntent.CycleCustomer -> cycleCustomer()
            NewOrderIntent.AddNextCatalogProduct -> addNextCatalogProduct()
            is NewOrderIntent.RemoveLineItem -> removeLineItem(intent.index)
            is NewOrderIntent.UpdateQuantity -> updateQuantity(intent.index, intent.delta)
            NewOrderIntent.ClearDraft -> clearDraft()
            NewOrderIntent.ResetDraft -> resetDraft()
            is NewOrderIntent.FulfillmentChanged -> {
                _state.update { it.copy(fulfillment = intent.method) }
            }
            is NewOrderIntent.DestinationChanged -> {
                _state.update { it.copy(destination = intent.value) }
            }
            is NewOrderIntent.NotesChanged -> {
                _state.update { it.copy(notes = intent.value) }
            }
            NewOrderIntent.SubmitOrder -> submitOrder()
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            coroutineScope {
                val customersDeferred = async { getCustomersPageUseCase(page = 1, size = 20) }
                val catalogDeferred = async { getCatalogProductsUseCase() }

                val customers = customersDeferred.await().getOrNull()?.items ?: emptyList()
                val products = catalogDeferred.await().getOrNull() ?: emptyList()

                _state.update { current ->
                    val initialItems = if (current.lineItems.isEmpty() && products.isNotEmpty()) {
                        val first = products.first()
                        listOf(
                            OrderLineItem(
                                productId = first.id,
                                sku = first.sku,
                                name = first.name,
                                variant = "In Stock (${first.stockCount})",
                                quantity = 1,
                                unitPrice = first.unitPrice
                            )
                        )
                    } else {
                        current.lineItems
                    }
                    current.copy(
                        customers = customers,
                        catalog = products,
                        lineItems = initialItems
                    )
                }
            }
        }
    }

    private fun cycleCustomer() {
        _state.update { current ->
            if (current.customers.isEmpty()) current
            else current.copy(selectedCustomerIndex = (current.selectedCustomerIndex + 1) % current.customers.size)
        }
    }

    private fun addNextCatalogProduct() {
        _state.update { current ->
            if (current.catalog.isEmpty()) return@update current
            val nextProduct = current.catalog[current.lineItems.size % current.catalog.size]
            val item = OrderLineItem(
                productId = nextProduct.id,
                sku = nextProduct.sku,
                name = nextProduct.name,
                variant = "In Stock (${nextProduct.stockCount})",
                quantity = 1,
                unitPrice = nextProduct.unitPrice
            )
            current.copy(lineItems = current.lineItems + item)
        }
    }

    private fun removeLineItem(index: Int) {
        _state.update { current ->
            if (index !in current.lineItems.indices) return@update current
            current.copy(
                lineItems = current.lineItems.toMutableList().apply { removeAt(index) }
            )
        }
    }

    private fun updateQuantity(index: Int, delta: Int) {
        _state.update { current ->
            val item = current.lineItems.getOrNull(index) ?: return@update current
            val newQty = item.quantity + delta
            if (newQty < 1) return@update current
            val updated = current.lineItems.toMutableList().apply {
                this[index] = item.copy(quantity = newQty)
            }
            current.copy(lineItems = updated)
        }
    }

    private fun clearDraft() {
        _state.update {
            it.copy(
                lineItems = emptyList(),
                notes = "",
                errorMessage = null
            )
        }
    }

    private fun resetDraft() {
        _state.update { current ->
            val defaultItems = current.catalog.firstOrNull()?.let { first ->
                listOf(
                    OrderLineItem(
                        productId = first.id,
                        sku = first.sku,
                        name = first.name,
                        variant = "In Stock (${first.stockCount})",
                        quantity = 1,
                        unitPrice = first.unitPrice
                    )
                )
            } ?: emptyList()
            current.copy(
                selectedCustomerIndex = 0,
                lineItems = defaultItems,
                fulfillment = FulfillmentMethod.NOVA_POSHTA,
                destination = "Відділення #42, вул. Січових Стрільців, 14",
                notes = "",
                isSubmitting = false,
                errorMessage = null
            )
        }
    }

    private fun submitOrder() {
        val current = _state.value
        val customer = current.customers.getOrNull(current.selectedCustomerIndex) ?: return
        if (current.lineItems.isEmpty() || current.isSubmitting) return

        _state.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            createOrderUseCase(
                customer = customer,
                items = current.lineItems,
                fulfillment = current.fulfillment,
                destination = current.destination,
                notes = current.notes
            ).onSuccess { created ->
                resetDraft()
                _effect.send(NewOrderEffect.OrderCreated(created.id))
            }.onFailure { error ->
                val message = error.message ?: "Order creation failed"
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = message
                    )
                }
                _effect.send(NewOrderEffect.ShowError(message))
            }
        }
    }
}
