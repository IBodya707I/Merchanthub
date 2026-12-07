package com.example.merchant_hub.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class OrderDetailsApiDto(
    val deliveryProvider: String? = null,
    val city: String? = null,
    val warehouseAddress: String? = null,
    val recipientPhone: String? = null,
    val notes: String? = null
)

@Serializable
data class OrderItemApiDto(
    val productId: String,
    val productName: String? = null,
    val unitPrice: Double = 0.0,
    val quantity: Int = 1
)

@Serializable
data class OrderApiDto(
    val id: String,
    val storeId: String,
    val customerId: String,
    val status: String? = null,
    val paymentMethod: String? = null,
    val totalAmount: Double = 0.0,
    val version: Int = 1,
    val createdAt: String? = null,
    val details: OrderDetailsApiDto? = null,
    val items: List<OrderItemApiDto> = emptyList()
)

@Serializable
data class CreateOrderItemApiDto(
    val productId: String,
    val quantity: Int
)

@Serializable
data class CreateOrderApiDto(
    val storeId: String,
    val customerId: String? = null,
    val customerPhone: String,
    val customerFullName: String,
    val customerEmail: String? = null,
    val deliveryProvider: String,
    val city: String,
    val warehouseAddress: String,
    val recipientPhone: String,
    val notes: String? = null,
    val paymentMethod: String = "Prepaid",
    val items: List<CreateOrderItemApiDto>
)

@Serializable
data class ChangeOrderStatusApiDto(
    val storeId: String,
    val expectedVersion: Int,
    val newStatus: String,
    val changedBy: String = "merchant",
    val comment: String? = null
)

@Serializable
data class CustomerApiDto(
    val id: String,
    val storeId: String,
    val phone: String = "",
    val email: String? = null,
    val fullName: String = "",
    val isRegistered: Boolean = false,
    val version: Int = 1,
    val createdAt: String? = null
)

@Serializable
data class CreateCustomerApiDto(
    val storeId: String,
    val phone: String,
    val email: String? = null,
    val fullName: String,
    val password: String? = null
)

@Serializable
data class ProductImageApiDto(
    val id: String = "",
    val url: String = "",
    val displayOrder: Int = 0
)

@Serializable
data class ProductApiDto(
    val id: String,
    val storeId: String? = null,
    val categoryId: String? = null,
    val name: String = "",
    val sku: String = "",
    val price: Double = 0.0,
    val availableStock: Int = 0,
    val isActive: Boolean = true,
    val images: List<ProductImageApiDto> = emptyList()
)

@Serializable
data class PagedProductsApiDto(
    val items: List<ProductApiDto> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalPages: Int = 1,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false
)

@Serializable
data class PagedOrdersApiDto(
    val items: List<OrderApiDto> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val pageSize: Int = 10,
    val totalPages: Int = 0,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false
)

@Serializable
data class StoreApiDto(
    val id: String,
    val name: String = ""
)
