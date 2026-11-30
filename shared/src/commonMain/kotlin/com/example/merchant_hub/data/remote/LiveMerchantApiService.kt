package com.example.merchant_hub.data.remote

import com.example.merchant_hub.core.network.ordersServiceFallbackUrl
import com.example.merchant_hub.data.remote.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class LiveMerchantApiService(
    private val httpClient: HttpClient
) {
    suspend fun getOrdersPaged(
        storeId: String,
        page: Int,
        pageSize: Int,
        search: String? = null,
        status: String? = null,
        hydrateDetails: Boolean = true
    ): PagedOrdersApiDto = coroutineScope {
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
        val paged = response.body<PagedOrdersApiDto>()
        if (!hydrateDetails) {
            return@coroutineScope paged
        }
        val hydrated = paged.items.map { summary ->
            async {
                if (summary.items.isNotEmpty() && summary.details != null) {
                    summary
                } else {
                    runCatching { getOrderById(summary.id, storeId) }.getOrNull() ?: summary
                }
            }
        }.awaitAll()
        paged.copy(items = hydrated)
    }

    suspend fun getAllOrders(storeId: String): List<OrderApiDto> = coroutineScope {
        val statuses = listOf("Submitted", "Paid", "Shipped", "Cancelled")
        val summaries = statuses.map { status ->
            async {
                runCatching {
                    val response = httpClient.get("/api/orders") {
                        parameter("storeId", storeId)
                        parameter("status", status)
                    }
                    if (response.status.isSuccess()) {
                        response.body<List<OrderApiDto>>()
                    } else {
                        emptyList()
                    }
                }.getOrDefault(emptyList())
            }
        }.awaitAll()
            .flatten()
            .distinctBy { it.id }

        summaries.map { summary ->
            async {
                if (summary.items.isNotEmpty() && summary.details != null) {
                    summary
                } else {
                    runCatching { getOrderById(summary.id, storeId) }.getOrNull() ?: summary
                }
            }
        }.awaitAll()
            .sortedByDescending { it.createdAt.orEmpty() }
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
            throw AuthApiException("Create order failed (${response.status.value})")
        }
        return response.body()
    }

    suspend fun payOrder(id: String, storeId: String) {
        val response = httpClient.post("/api/orders/$id/pay") {
            parameter("storeId", storeId)
        }
        if (!response.status.isSuccess()) {
            throw AuthApiException("Pay order failed (${response.status.value})")
        }
    }

    suspend fun changeOrderStatus(id: String, request: ChangeOrderStatusApiDto) {
        val response = httpClient.put("/api/orders/$id/status") {
            setBody(request)
        }
        if (!response.status.isSuccess()) {
            throw AuthApiException("Change status failed (${response.status.value})")
        }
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
        val gatewayResponse = runCatching {
            httpClient.get("/api/customers") {
                parameter("storeId", storeId)
            }
        }.getOrNull()

        if (gatewayResponse != null && gatewayResponse.status.isSuccess()) {
            return gatewayResponse.body()
        }

        if (gatewayResponse == null || gatewayResponse.status == HttpStatusCode.NotFound) {
            val fallbackResponse = httpClient.get("$ordersServiceFallbackUrl/api/customers") {
                parameter("storeId", storeId)
            }
            if (fallbackResponse.status.isSuccess()) {
                return fallbackResponse.body()
            }
        }
        return emptyList()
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
