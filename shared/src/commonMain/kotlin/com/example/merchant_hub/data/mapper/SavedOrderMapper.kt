package com.example.merchant_hub.data.mapper

import com.example.merchant_hub.data.local.entity.SavedOrderDeliveryEntity
import com.example.merchant_hub.data.local.entity.SavedOrderEntity
import com.example.merchant_hub.data.local.entity.SavedOrderFull
import com.example.merchant_hub.data.local.entity.SavedOrderItemEntity
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.model.OrderStatus
import kotlin.math.roundToInt

fun OrderItem.toSavedOrderEntity(): SavedOrderEntity {
    return SavedOrderEntity(
        id = id,
        orderNumber = orderNumber,
        status = status.name,
        totalAmount = totalAmount,
        customerName = customerName,
        customerPhone = customerPhone,
        isVip = isVip,
        createdAt = timeAgo,
        version = version,
        paymentMethod = paymentMethod.ifBlank { "Prepaid" }
    )
}

fun OrderItem.toSavedOrderDeliveryEntity(): SavedOrderDeliveryEntity {
    return SavedOrderDeliveryEntity(
        orderId = id,
        deliveryProvider = deliveryProvider,
        city = deliveryBranch.ifBlank { "Київ" },
        warehouseAddress = deliveryAddress.ifBlank { "Відділення #1" }
    )
}

fun OrderItem.toSavedOrderItemEntities(): List<SavedOrderItemEntity> {
    return items.map { item ->
        SavedOrderItemEntity(
            orderId = id,
            productId = item.productId,
            sku = item.sku,
            productName = item.name,
            unitPrice = item.unitPrice,
            quantity = item.quantity
        )
    }
}

fun SavedOrderFull.toDomainOrder(): OrderItem {
    val entity = order
    val status = runCatching { OrderStatus.valueOf(entity.status) }.getOrDefault(OrderStatus.PENDING)
    val isPaid = status == OrderStatus.CONFIRMED || status == OrderStatus.SHIPPED
    val usd = ((entity.totalAmount / 41.4) * 100.0).roundToInt() / 100.0
    val branch = delivery?.city?.takeIf { it.isNotBlank() } ?: "Київ"
    val warehouse = delivery?.warehouseAddress?.takeIf { it.isNotBlank() } ?: "Відділення #1"

    return OrderItem(
        id = entity.id,
        version = entity.version,
        orderNumber = entity.orderNumber,
        timeAgo = entity.createdAt,
        status = status,
        customerName = entity.customerName,
        customerInitials = extractInitials(entity.customerName),
        isVip = entity.isVip,
        customerPhone = entity.customerPhone,
        deliveryProvider = delivery?.deliveryProvider ?: "NovaPoshta",
        deliveryBranch = branch,
        deliveryAddress = warehouse,
        items = items.map { item ->
            OrderLineItem(
                productId = item.productId,
                sku = item.sku,
                name = item.productName,
                variant = "Offline Copy",
                quantity = item.quantity,
                unitPrice = item.unitPrice,
                fxRateLabel = "41.40 UAH/USD"
            )
        },
        totalAmount = entity.totalAmount,
        usdEquivalent = "$$usd (Locked @ 41.40)",
        paymentMethod = entity.paymentMethod,
        paymentBadge = entity.paymentMethod,
        paymentAuthCode = "v${entity.version}",
        isPaid = isPaid
    )
}

fun extractInitials(fullName: String): String {
    val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "CU"
    }
}
