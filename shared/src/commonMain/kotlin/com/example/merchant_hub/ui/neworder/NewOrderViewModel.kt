package com.example.merchant_hub.ui.neworder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.model.CatalogProduct
import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.FulfillmentMethod
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.usecase.CreateOrderUseCase
import com.example.merchant_hub.domain.usecase.GetCatalogProductsUseCase
import com.example.merchant_hub.domain.usecase.GetCustomersPageUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewOrderUiState(
    val catalog: List<CatalogProduct> = emptyList(),
    val customers: List<CustomerItem> = emptyList(),
    val selectedCustomerIndex: Int = 0,
    val lineItems: List<OrderLineItem> = emptyList(),
    val fulfillment: FulfillmentMethod = FulfillmentMethod.NOVA_POSHTA,
    val destination: String = "Відділення #42, вул. Січових Стрільців, 14",
    val notes: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class NewOrderViewModel(
    private val getCatalogProductsUseCase: GetCatalogProductsUseCase,
    private val getCustomersPageUseCase: GetCustomersPageUseCase,
    private val createOrderUseCase: CreateOrderUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(NewOrderUiState())
    val state = _state.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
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

    fun cycleCustomer() {
        _state.update { current ->
            if (current.customers.isEmpty()) current
            else current.copy(selectedCustomerIndex = (current.selectedCustomerIndex + 1) % current.customers.size)
        }
    }

    fun addNextCatalogProduct() {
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

    fun removeLineItem(index: Int) {
        _state.update { current ->
            if (index !in current.lineItems.indices) return@update current
            current.copy(
                lineItems = current.lineItems.toMutableList().apply { removeAt(index) }
            )
        }
    }

    fun updateQuantity(index: Int, delta: Int) {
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

    fun clearDraft() {
        _state.update {
            it.copy(
                lineItems = emptyList(),
                notes = "",
                errorMessage = null
            )
        }
    }

    fun resetDraft() {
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

    fun onFulfillmentChange(method: FulfillmentMethod) {
        _state.update { it.copy(fulfillment = method) }
    }

    fun onDestinationChange(value: String) {
        _state.update { it.copy(destination = value) }
    }

    fun onNotesChange(value: String) {
        _state.update { it.copy(notes = value) }
    }

    fun submitOrder(onCreated: (String) -> Unit) {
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
                onCreated(created.id)
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.message
                    )
                }
            }
        }
    }
}
