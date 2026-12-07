package com.example.merchant_hub.ui.neworder.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.merchant_hub.domain.model.FulfillmentMethod
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.usecase.CreateCustomerUseCase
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
    private val createOrderUseCase: CreateOrderUseCase,
    private val createCustomerUseCase: CreateCustomerUseCase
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
            NewOrderIntent.ToggleCustomerPicker -> {
                _state.update {
                    it.copy(
                        isCustomerPickerExpanded = !it.isCustomerPickerExpanded,
                        customerQuery = if (it.isCustomerPickerExpanded) "" else it.customerQuery
                    )
                }
            }
            is NewOrderIntent.CustomerQueryChanged -> {
                _state.update { it.copy(customerQuery = intent.query) }
            }
            is NewOrderIntent.SelectCustomer -> {
                _state.update {
                    it.copy(
                        selectedCustomerId = intent.customerId,
                        isCustomerPickerExpanded = false,
                        customerQuery = ""
                    )
                }
            }
            NewOrderIntent.OpenCreateCustomerDialog -> {
                _state.update {
                    it.copy(
                        isCreateCustomerDialogVisible = true,
                        createCustomerError = null
                    )
                }
            }
            NewOrderIntent.DismissCreateCustomerDialog -> {
                if (!_state.value.isCreatingCustomer) {
                    _state.update {
                        it.copy(
                            isCreateCustomerDialogVisible = false,
                            createCustomerError = null
                        )
                    }
                }
            }
            is NewOrderIntent.CreateCustomer -> {
                createCustomer(intent.fullName, intent.phone, intent.email)
            }
            NewOrderIntent.ToggleProductPicker -> {
                _state.update {
                    it.copy(
                        isProductPickerExpanded = !it.isProductPickerExpanded,
                        productQuery = if (it.isProductPickerExpanded) "" else it.productQuery
                    )
                }
            }
            is NewOrderIntent.ProductQueryChanged -> {
                _state.update { it.copy(productQuery = intent.query) }
            }
            is NewOrderIntent.AddCatalogProduct -> addCatalogProduct(intent.productId)
            is NewOrderIntent.RemoveLineItem -> removeLineItem(intent.index)
            is NewOrderIntent.UpdateQuantity -> updateQuantity(intent.index, intent.delta)
            NewOrderIntent.ClearDraft -> clearDraft()
            NewOrderIntent.ResetDraft -> resetDraft()
            is NewOrderIntent.FulfillmentChanged -> {
                _state.update { it.copy(fulfillment = intent.method, errorMessage = null) }
            }
            is NewOrderIntent.DestinationChanged -> {
                _state.update { it.copy(destination = intent.value, errorMessage = null) }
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
                val customersDeferred = async { getCustomersPageUseCase(page = 1, size = 100) }
                val catalogDeferred = async { getCatalogProductsUseCase() }

                val customers = customersDeferred.await().getOrNull()?.items ?: emptyList()
                val products = catalogDeferred.await().getOrNull() ?: emptyList()

                _state.update { current ->
                    val resolvedCustomerId = current.selectedCustomerId
                        ?.takeIf { id -> customers.any { it.id == id } }
                        ?: customers.firstOrNull()?.id
                    val initialItems = if (current.lineItems.isEmpty() && products.isNotEmpty()) {
                        val first = products.first()
                        listOf(
                            OrderLineItem(
                                productId = first.id,
                                sku = first.sku,
                                name = first.name,
                                variant = "In Stock (${first.stockCount})",
                                quantity = 1,
                                unitPrice = first.unitPrice,
                                imageUrl = first.imageUrl
                            )
                        )
                    } else {
                        current.lineItems
                    }
                    current.copy(
                        customers = customers,
                        catalog = products,
                        selectedCustomerId = resolvedCustomerId,
                        lineItems = initialItems
                    )
                }
            }
        }
    }

    private fun addCatalogProduct(productId: String) {
        _state.update { current ->
            val product = current.catalog.firstOrNull { it.id == productId } ?: return@update current
            val existingIndex = current.lineItems.indexOfFirst { it.productId == product.id }
            val updatedItems = if (existingIndex >= 0) {
                val existing = current.lineItems[existingIndex]
                current.lineItems.toMutableList().apply {
                    this[existingIndex] = existing.copy(quantity = existing.quantity + 1)
                }
            } else {
                current.lineItems + OrderLineItem(
                    productId = product.id,
                    sku = product.sku,
                    name = product.name,
                    variant = "In Stock (${product.stockCount})",
                    quantity = 1,
                    unitPrice = product.unitPrice,
                    imageUrl = product.imageUrl
                )
            }
            current.copy(
                lineItems = updatedItems,
                errorMessage = null
            )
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
                isProductPickerExpanded = true,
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
                        unitPrice = first.unitPrice,
                        imageUrl = first.imageUrl
                    )
                )
            } ?: emptyList()
            current.copy(
                selectedCustomerId = current.customers.firstOrNull()?.id,
                customerQuery = "",
                isCustomerPickerExpanded = false,
                lineItems = defaultItems,
                productQuery = "",
                isProductPickerExpanded = false,
                fulfillment = FulfillmentMethod.NOVA_POSHTA,
                destination = "Відділення #42, вул. Січових Стрільців, 14",
                notes = "",
                isSubmitting = false,
                errorMessage = null
            )
        }
    }

    private fun createCustomer(fullName: String, phone: String, email: String) {
        if (_state.value.isCreatingCustomer) return
        _state.update { it.copy(isCreatingCustomer = true, createCustomerError = null) }
        viewModelScope.launch {
            createCustomerUseCase(
                fullName = fullName,
                phone = phone,
                email = email.takeIf { it.isNotBlank() }
            ).onSuccess { created ->
                _state.update { current ->
                    val updatedList = listOf(created) + current.customers.filterNot { it.id == created.id }
                    current.copy(
                        customers = updatedList,
                        selectedCustomerId = created.id,
                        customerQuery = "",
                        isCustomerPickerExpanded = false,
                        isCreateCustomerDialogVisible = false,
                        isCreatingCustomer = false,
                        createCustomerError = null
                    )
                }
            }.onFailure { error ->
                val message = error.message?.takeIf { it.isNotBlank() } ?: "Failed to create customer"
                _state.update {
                    it.copy(
                        isCreatingCustomer = false,
                        createCustomerError = message
                    )
                }
            }
        }
    }

    private fun submitOrder() {
        val current = _state.value
        val customer = current.customers.firstOrNull { it.id == current.selectedCustomerId }
            ?: current.customers.firstOrNull()
            ?: return
        val requiresDestination = current.fulfillment != FulfillmentMethod.SELF_PICKUP
        if (current.lineItems.isEmpty() || current.isSubmitting) return
        if (requiresDestination && current.destination.isBlank()) return

        val resolvedDestination = if (current.fulfillment == FulfillmentMethod.SELF_PICKUP) {
            "Самовивіз із магазину"
        } else {
            current.destination
        }

        _state.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            createOrderUseCase(
                customer = customer,
                items = current.lineItems,
                fulfillment = current.fulfillment,
                destination = resolvedDestination,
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
