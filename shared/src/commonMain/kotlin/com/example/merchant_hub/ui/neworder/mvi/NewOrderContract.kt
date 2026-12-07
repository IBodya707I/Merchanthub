package com.example.merchant_hub.ui.neworder.mvi

import com.example.merchant_hub.domain.model.CatalogProduct
import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.FulfillmentMethod
import com.example.merchant_hub.domain.model.OrderLineItem

data class NewOrderState(
    val catalog: List<CatalogProduct> = emptyList(),
    val customers: List<CustomerItem> = emptyList(),
    val selectedCustomerId: String? = null,
    val customerQuery: String = "",
    val isCustomerPickerExpanded: Boolean = false,
    val lineItems: List<OrderLineItem> = emptyList(),
    val productQuery: String = "",
    val isProductPickerExpanded: Boolean = false,
    val fulfillment: FulfillmentMethod = FulfillmentMethod.NOVA_POSHTA,
    val destination: String = "Відділення #42, вул. Січових Стрільців, 14",
    val notes: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isCreateCustomerDialogVisible: Boolean = false,
    val isCreatingCustomer: Boolean = false,
    val createCustomerError: String? = null
)

sealed interface NewOrderIntent {
    data object LoadInitialData : NewOrderIntent
    data object ToggleCustomerPicker : NewOrderIntent
    data class CustomerQueryChanged(val query: String) : NewOrderIntent
    data class SelectCustomer(val customerId: String) : NewOrderIntent
    data object OpenCreateCustomerDialog : NewOrderIntent
    data object DismissCreateCustomerDialog : NewOrderIntent
    data class CreateCustomer(
        val fullName: String,
        val phone: String,
        val email: String
    ) : NewOrderIntent
    data object ToggleProductPicker : NewOrderIntent
    data class ProductQueryChanged(val query: String) : NewOrderIntent
    data class AddCatalogProduct(val productId: String) : NewOrderIntent
    data class RemoveLineItem(val index: Int) : NewOrderIntent
    data class UpdateQuantity(val index: Int, val delta: Int) : NewOrderIntent
    data object ClearDraft : NewOrderIntent
    data object ResetDraft : NewOrderIntent
    data class FulfillmentChanged(val method: FulfillmentMethod) : NewOrderIntent
    data class DestinationChanged(val value: String) : NewOrderIntent
    data class NotesChanged(val value: String) : NewOrderIntent
    data object SubmitOrder : NewOrderIntent
}

sealed interface NewOrderEffect {
    data class OrderCreated(val orderId: String) : NewOrderEffect
    data class ShowError(val message: String) : NewOrderEffect
}
