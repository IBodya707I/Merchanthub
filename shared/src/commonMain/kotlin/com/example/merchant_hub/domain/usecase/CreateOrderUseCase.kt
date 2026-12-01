package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.FulfillmentMethod
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.repository.MerchantRepository

class CreateOrderUseCase(
    private val repository: MerchantRepository
) {
    suspend operator fun invoke(
        customer: CustomerItem,
        items: List<OrderLineItem>,
        fulfillment: FulfillmentMethod,
        destination: String,
        notes: String
    ): Result<OrderItem> {
        return repository.createOrder(customer, items, fulfillment, destination, notes)
    }
}
