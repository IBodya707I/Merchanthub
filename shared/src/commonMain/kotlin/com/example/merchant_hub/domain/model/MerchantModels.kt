package com.example.merchant_hub.domain.model

enum class OrderStatus {
    PENDING,
    CONFIRMED,
    SHIPPED,
    CANCELLED
}

enum class CustomerTier {
    VIP,
    REGULAR,
    NEW
}

enum class FulfillmentMethod {
    NOVA_POSHTA,
    COURIER,
    SELF_PICKUP
}

enum class DashboardPeriod(val days: Int?) {
    LAST_7_DAYS(7),
    LAST_30_DAYS(30),
    LAST_90_DAYS(90),
    ALL_TIME(null)
}

data class OrderLineItem(
    val productId: String = "",
    val sku: String,
    val name: String,
    val variant: String,
    val quantity: Int,
    val unitPrice: Double,
    val fxRateLabel: String? = null,
    val isPromoReward: Boolean = false,
    val imageUrl: String? = null
)

data class OrderItem(
    val id: String,
    val version: Int = 1,
    val orderNumber: String,
    val timeAgo: String,
    val status: OrderStatus,
    val customerName: String,
    val customerInitials: String,
    val isVip: Boolean,
    val customerPhone: String,
    val deliveryProvider: String,
    val deliveryBranch: String,
    val deliveryAddress: String,
    val trackingNumber: String? = null,
    val items: List<OrderLineItem>,
    val totalAmount: Double,
    val usdEquivalent: String,
    val paymentMethod: String,
    val paymentBadge: String,
    val paymentAuthCode: String,
    val isPaid: Boolean,
    val cancelReason: String? = null,
    val estimatedDelivery: String? = null
)

data class CustomerItem(
    val id: String,
    val fullName: String,
    val initials: String,
    val tier: CustomerTier,
    val city: String,
    val ordersCount: Int,
    val joinedDate: String,
    val ltv: Double,
    val repeatRate: String? = null,
    val lastOrderAgo: String? = null,
    val statusNote: String,
    val statusActionLabel: String? = null,
    val phone: String,
    val email: String,
    val avgCheck: Double = 0.0,
    val repeatRatePercent: Int = 0,
    val lastOrderNumber: String? = null,
    val lastOrderAmount: Double? = null,
    val lastOrderStatus: OrderStatus? = null
)

data class CatalogProduct(
    val id: String = "",
    val sku: String,
    val name: String,
    val unitPrice: Double,
    val stockCount: Int,
    val imageUrl: String? = null
)

data class RevenueChartPoint(
    val label: String,
    val amount: Double
)

data class DashboardSummary(
    val storeName: String,
    val dateLabel: String,
    val updatedAgo: String,
    val todayRevenue: Double,
    val growthPercent: String,
    val yesterdayRevenue: Double,
    val revenueDiff: Double,
    val peakTime: String,
    val peakAmount: String,
    val dailyPlan: Double,
    val planPercent: Float,
    val ordersCount: Int,
    val ordersPerHour: String,
    val completedPercent: String,
    val avgCheck: Double,
    val avgCheckGrowth: String,
    val avgCheckTarget: Double,
    val packSpeedMin: String,
    val packSpeedDelta: String,
    val conversionRate: String,
    val conversionDelta: String,
    val courierPickupInfo: String,
    val pendingOrdersCount: Int,
    val chartPoints: List<RevenueChartPoint> = emptyList(),
    val peakPointIndex: Int = 0,
    val isGrowthPositive: Boolean = true,
    val completedRatePercent: Int = 0
)

data class PaginatedResponse<T>(
    val items: List<T>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
    val hasMore: Boolean
)
