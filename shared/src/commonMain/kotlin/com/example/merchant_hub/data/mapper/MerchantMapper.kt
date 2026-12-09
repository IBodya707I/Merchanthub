package com.example.merchant_hub.data.mapper

import com.example.merchant_hub.core.network.gatewayBaseUrl
import com.example.merchant_hub.data.remote.dto.CustomerApiDto
import com.example.merchant_hub.data.remote.dto.OrderApiDto
import com.example.merchant_hub.data.remote.dto.ProductApiDto
import com.example.merchant_hub.data.remote.dto.ProductImageApiDto
import com.example.merchant_hub.domain.model.CatalogProduct
import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.CustomerTier
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.model.OrderStatus
import kotlin.math.roundToInt

fun mapBackendOrderStatus(rawStatus: String?): OrderStatus {
    return when (rawStatus?.lowercase()) {
        "submitted" -> OrderStatus.PENDING
        "paid", "confirmed", "approved" -> OrderStatus.CONFIRMED
        "shipped", "delivered" -> OrderStatus.SHIPPED
        "cancelled" -> OrderStatus.CANCELLED
        else -> OrderStatus.PENDING
    }
}

fun OrderApiDto.toDomainOrder(
    customer: CustomerApiDto?,
    productsMap: Map<String, CatalogProduct> = emptyMap(),
    fallbackCustomerName: String? = null,
    fallbackPhone: String? = null
): OrderItem {
    val resolvedStatus = mapBackendOrderStatus(status)
    val customerName = customer?.fullName?.takeIf { it.isNotBlank() }
        ?: fallbackCustomerName
        ?: "Customer ${customerId.take(6)}"
    val phone = customer?.phone?.takeIf { it.isNotBlank() }
        ?: details?.recipientPhone?.takeIf { it.isNotBlank() }
        ?: fallbackPhone
        ?: "+380501112233"
    val shortCode = id.takeLast(6).uppercase()
    val isPaid = resolvedStatus == OrderStatus.CONFIRMED || resolvedStatus == OrderStatus.SHIPPED
    val usd = ((totalAmount / 41.4) * 100.0).roundToInt() / 100.0

    return OrderItem(
        id = id,
        version = version,
        orderNumber = "#ORD-$shortCode",
        timeAgo = createdAt?.take(10) ?: "Live",
        status = resolvedStatus,
        customerName = customerName,
        customerInitials = extractInitials(customerName),
        isVip = totalAmount >= 5000.0,
        customerPhone = phone,
        deliveryProvider = details?.deliveryProvider ?: "NovaPoshta",
        deliveryBranch = details?.city ?: "Київ",
        deliveryAddress = details?.warehouseAddress ?: "Відділення #1",
        items = items.map { item ->
            val catalogProduct = productsMap[item.productId]
            OrderLineItem(
                productId = item.productId,
                sku = catalogProduct?.sku?.takeIf { it.isNotBlank() } ?: item.productId.take(8).uppercase(),
                name = item.productName ?: catalogProduct?.name ?: "Product",
                variant = "Snapshot",
                quantity = item.quantity,
                unitPrice = item.unitPrice,
                fxRateLabel = "41.40 UAH/USD",
                imageUrl = catalogProduct?.imageUrl
            )
        },
        totalAmount = totalAmount,
        usdEquivalent = "$$usd (Locked @ 41.40)",
        paymentMethod = paymentMethod ?: "Prepaid",
        paymentBadge = paymentMethod ?: "Prepaid",
        paymentAuthCode = "v$version",
        isPaid = isPaid,
        cancelReason = if (resolvedStatus == OrderStatus.CANCELLED) details?.notes else null
    )
}

fun CustomerApiDto.toDomainCustomer(customerOrders: List<OrderApiDto>): CustomerItem {
    val sortedOrders = customerOrders.sortedByDescending { it.createdAt.orEmpty() }
    val nonCancelled = sortedOrders.filter { !it.status.equals("Cancelled", ignoreCase = true) }
    val ltv = nonCancelled.sumOf { it.totalAmount }
    val avgCheck = if (nonCancelled.isNotEmpty()) ltv / nonCancelled.size else 0.0
    val repeatRatePercent = when {
        sortedOrders.size >= 4 -> 94
        sortedOrders.size == 3 -> 82
        sortedOrders.size == 2 -> 64
        sortedOrders.size == 1 -> 28
        else -> 0
    }
    val latestOrder = sortedOrders.firstOrNull()
    val latestOrderStatus = latestOrder?.let { mapBackendOrderStatus(it.status) }
    val tier = when {
        ltv >= 10000.0 || sortedOrders.size >= 3 -> CustomerTier.VIP
        isRegistered || sortedOrders.size >= 1 -> CustomerTier.REGULAR
        else -> CustomerTier.NEW
    }
    val city = latestOrder?.details?.city?.takeIf { it.isNotBlank() } ?: "Київ"
    return CustomerItem(
        id = id,
        fullName = fullName.ifBlank { "Customer" },
        initials = extractInitials(fullName),
        tier = tier,
        city = city,
        ordersCount = sortedOrders.size,
        joinedDate = createdAt?.take(10) ?: "2026",
        ltv = ltv,
        repeatRate = if (sortedOrders.size >= 2) "Повторний покупець" else null,
        lastOrderAgo = latestOrder?.createdAt?.take(10),
        statusNote = email ?: phone,
        statusActionLabel = if (isRegistered) "Зареєстрований" else "Гість",
        phone = phone,
        email = email.orEmpty(),
        avgCheck = avgCheck,
        repeatRatePercent = repeatRatePercent,
        lastOrderNumber = latestOrder?.let { "#ORD-${it.id.takeLast(6).uppercase()}" },
        lastOrderAmount = latestOrder?.totalAmount,
        lastOrderStatus = latestOrderStatus
    )
}

fun ProductApiDto.toCatalogProduct(baseUrl: String = gatewayBaseUrl): CatalogProduct {
    return CatalogProduct(
        id = id,
        sku = sku.ifBlank { id.take(8) },
        name = name,
        unitPrice = price,
        stockCount = availableStock,
        imageUrl = resolveProductImageUrl(images, baseUrl)
    )
}

fun resolveProductImageUrl(
    images: List<ProductImageApiDto>,
    baseUrl: String = gatewayBaseUrl
): String? {
    val raw = images
        .filter { it.url.isNotBlank() }
        .minByOrNull { it.displayOrder }
        ?.url
        ?.trim()
        ?: return null
    return when {
        raw.startsWith("http://", ignoreCase = true) ||
            raw.startsWith("https://", ignoreCase = true) -> raw
        raw.startsWith("/") -> "${baseUrl.trimEnd('/')}$raw"
        else -> "${baseUrl.trimEnd('/')}/$raw"
    }
}

fun normalizePhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length >= 10) "+$digits" else "+380501112233"
}
