package com.example.merchant_hub.data.remote

import com.example.merchant_hub.core.network.HttpClientFactory
import com.example.merchant_hub.data.remote.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess

class LiveMerchantApiService(
    private val httpClient: HttpClient
) {
    suspend fun getOrdersPaged(
        storeId: String,
        page: Int,
        pageSize: Int,
        search: String? = null,
        status: String? = null
    ): PagedOrdersApiDto {
        val response = httpClient.get("/api/orders/paged") {
            parameter("storeId", storeId)
            parameter("page", page)
            parameter("pageSize", pageSize)
            if (!search.isNullOrBlank()) {
                parameter("search", search)
            }
            if (!status.isNullOrBlank()) {
                parameter("status", status)
            }
        }
        if (!response.status.isSuccess()) {
            throw AuthApiException("Failed to load orders (${response.status.value})")
        }
        return response.body()
    }

    suspend fun getOrderById(id: String, storeId: String): OrderApiDto? {
        val response = httpClient.get("/api/orders/$id") {
            parameter("storeId", storeId)
        }
        return if (response.status.isSuccess()) response.body() else null
    }

    suspend fun createOrder(request: CreateOrderApiDto): OrderApiDto {
        val response = httpClient.post("/api/orders") {
            setBody(request)
        }
        if (!response.status.isSuccess()) {
            throw AuthApiException(extractError(response, "Create order failed (${response.status.value})"))
        }
        return response.body()
    }

    suspend fun approveOrder(id: String, storeId: String) {
        val response = httpClient.post("/api/orders/$id/approve") {
            parameter("storeId", storeId)
        }
        if (!response.status.isSuccess()) {
            throw AuthApiException(extractError(response, "Approve order failed (${response.status.value})"))
        }
    }

    suspend fun payOrder(id: String, storeId: String) {
        val response = httpClient.post("/api/orders/$id/pay") {
            parameter("storeId", storeId)
        }
        if (!response.status.isSuccess()) {
            throw AuthApiException(extractError(response, "Pay order failed (${response.status.value})"))
        }
    }

    suspend fun changeOrderStatus(id: String, request: ChangeOrderStatusApiDto) {
        val response = httpClient.put("/api/orders/$id/status") {
            setBody(request)
        }
        if (!response.status.isSuccess()) {
            throw AuthApiException(extractError(response, "Change status failed (${response.status.value})"))
        }
    }

    private suspend fun extractError(response: HttpResponse, fallback: String): String {
        val raw = runCatching { response.bodyAsText() }.getOrNull().orEmpty()
        if (raw.isNotBlank()) {
            val parsed = runCatching {
                HttpClientFactory.jsonConfig.decodeFromString<ApiErrorResponse>(raw)
            }.getOrNull()
            val candidate = parsed?.detail ?: parsed?.message ?: parsed?.title
            if (!candidate.isNullOrBlank()) {
                return candidate
            }
        }
        return fallback
    }

    suspend fun getProducts(storeId: String, page: Int = 1, pageSize: Int = 20): PagedProductsApiDto {
        val response = httpClient.get("/api/products") {
            parameter("storeId", storeId)
            parameter("page", page)
            parameter("pageSize", pageSize)
        }
        return if (response.status.isSuccess()) {
            response.body()
        } else {
            PagedProductsApiDto()
        }
    }

    suspend fun getCustomers(storeId: String): List<CustomerApiDto> {
        val response = httpClient.get("/api/customers") {
            parameter("storeId", storeId)
        }
        return if (response.status.isSuccess()) response.body() else emptyList()
    }

    suspend fun createCustomer(request: CreateCustomerApiDto): CustomerApiDto {
        val response = httpClient.post("/api/customers") {
            setBody(request)
        }
        if (!response.status.isSuccess()) {
            throw AuthApiException(extractError(response, "Create customer failed (${response.status.value})"))
        }
        return response.body()
    }

    suspend fun getStoreName(storeId: String): String? {
        return runCatching {
            val response = httpClient.get("/api/stores/$storeId")
            if (response.status.isSuccess()) {
                response.body<StoreApiDto>().name.takeIf { it.isNotBlank() }
            } else {
                null
            }
        }.getOrNull()
    }
}
