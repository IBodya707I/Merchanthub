package com.example.merchant_hub.testutil

import com.example.merchant_hub.domain.model.CatalogProduct
import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.CustomerTier
import com.example.merchant_hub.domain.model.DashboardPeriod
import com.example.merchant_hub.domain.model.DashboardSummary
import com.example.merchant_hub.domain.model.FulfillmentMethod
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderLineItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.model.PaginatedResponse
import com.example.merchant_hub.domain.model.RevenueChartPoint
import com.example.merchant_hub.domain.repository.AuthRepository
import com.example.merchant_hub.domain.repository.MerchantRepository
import com.example.merchant_hub.domain.repository.OnboardingRepository
import com.example.merchant_hub.domain.repository.SavedOrdersRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FakeAuthRepository(
    initialAuthenticated: Boolean = false
) : AuthRepository {
    private val authState = MutableStateFlow(initialAuthenticated)
    var loginResult: Result<Unit> = Result.success(Unit)
    var registerResult: Result<Unit> = Result.success(Unit)
    var refreshResult: Result<Unit> = Result.success(Unit)
    var lastLoginEmailOrUser: String? = null
    var lastLoginPassword: String? = null
    var lastRegisterUserName: String? = null
    var lastRegisterEmail: String? = null
    var lastRegisterPassword: String? = null
    var lastRegisterFullName: String? = null
    var logoutCount: Int = 0

    override suspend fun login(emailOrUserName: String, password: String): Result<Unit> {
        lastLoginEmailOrUser = emailOrUserName
        lastLoginPassword = password
        if (loginResult.isSuccess) {
            authState.value = true
        }
        return loginResult
    }

    override suspend fun register(
        userName: String,
        email: String,
        password: String,
        fullName: String
    ): Result<Unit> {
        lastRegisterUserName = userName
        lastRegisterEmail = email
        lastRegisterPassword = password
        lastRegisterFullName = fullName
        if (registerResult.isSuccess) {
            authState.value = true
        }
        return registerResult
    }

    override suspend fun refreshSession(): Result<Unit> {
        return refreshResult
    }

    override suspend fun logout() {
        logoutCount++
        authState.value = false
    }

    override fun isAuthenticated(): Boolean = authState.value

    override fun observeAuthState(): StateFlow<Boolean> = authState.asStateFlow()
}

class FakeOnboardingRepository(
    var completed: Boolean = false
) : OnboardingRepository {
    override fun isOnboardingCompleted(): Boolean = completed

    override fun setOnboardingCompleted(completed: Boolean) {
        this.completed = completed
    }
}

class FakeSavedOrdersRepository(
    initialOrders: List<OrderItem> = emptyList()
) : SavedOrdersRepository {
    val ordersFlow = MutableStateFlow(initialOrders)
    var toggleResultOverride: Result<Boolean>? = null
    var upsertResult: Result<Unit> = Result.success(Unit)
    var removeResult: Result<Unit> = Result.success(Unit)
    val upsertedOrders = mutableListOf<OrderItem>()
    val removedIds = mutableListOf<String>()
    val toggledOrders = mutableListOf<OrderItem>()

    override fun observeSavedOrders(): Flow<List<OrderItem>> = ordersFlow.asStateFlow()

    override fun observeSavedOrderIds(): Flow<Set<String>> = ordersFlow.map { list ->
        list.map { it.id }.toSet()
    }

    override suspend fun toggleSaveOrder(order: OrderItem): Result<Boolean> {
        toggledOrders.add(order)
        toggleResultOverride?.let { return it }
        val exists = ordersFlow.value.any { it.id == order.id }
        ordersFlow.value = if (exists) {
            ordersFlow.value.filterNot { it.id == order.id }
        } else {
            ordersFlow.value + order
        }
        return Result.success(!exists)
    }

    override suspend fun upsertSavedOrder(order: OrderItem): Result<Unit> {
        upsertedOrders.add(order)
        if (upsertResult.isSuccess) {
            val without = ordersFlow.value.filterNot { it.id == order.id }
            ordersFlow.value = listOf(order) + without
        }
        return upsertResult
    }

    override suspend fun removeSavedOrder(orderId: String): Result<Unit> {
        removedIds.add(orderId)
        if (removeResult.isSuccess) {
            ordersFlow.value = ordersFlow.value.filterNot { it.id == orderId }
        }
        return removeResult
    }
}

class FakeMerchantRepository : MerchantRepository {
    var dashboardResult: Result<DashboardSummary> = Result.success(sampleDashboardSummary())
    var ordersPageResult: Result<PaginatedResponse<OrderItem>> = Result.success(
        PaginatedResponse(emptyList(), 1, 10, 0, false)
    )
    var orderByIdResult: Result<OrderItem?> = Result.success(null)
    var updateStatusHandler: suspend (String, OrderStatus) -> Result<OrderItem?> = { id, status ->
        Result.success(sampleOrder(id = id, status = status))
    }
    var customersPageResult: Result<PaginatedResponse<CustomerItem>> = Result.success(
        PaginatedResponse(emptyList(), 1, 50, 0, false)
    )
    var createCustomerResult: Result<CustomerItem> = Result.success(sampleCustomer())
    var catalogResult: Result<List<CatalogProduct>> = Result.success(emptyList())
    var createOrderResult: Result<OrderItem> = Result.success(sampleOrder())

    val requestedDashboardPeriods = mutableListOf<DashboardPeriod>()
    val requestedCustomersQueries = mutableListOf<Triple<String, CustomerTier?, Int>>()
    val updatedStatusCalls = mutableListOf<Pair<String, OrderStatus>>()
    var lastCreateOrderDestination: String? = null
    var lastCreateOrderNotes: String? = null

    override suspend fun getDashboardSummary(period: DashboardPeriod): Result<DashboardSummary> {
        requestedDashboardPeriods.add(period)
        return dashboardResult
    }

    override suspend fun getOrdersPage(
        page: Int,
        size: Int,
        query: String,
        statusFilter: OrderStatus?
    ): Result<PaginatedResponse<OrderItem>> {
        return ordersPageResult
    }

    override suspend fun getOrderById(id: String): Result<OrderItem?> {
        return orderByIdResult
    }

    override suspend fun updateOrderStatus(id: String, newStatus: OrderStatus): Result<OrderItem?> {
        updatedStatusCalls.add(id to newStatus)
        return updateStatusHandler(id, newStatus)
    }

    override suspend fun getCustomersPage(
        page: Int,
        size: Int,
        query: String,
        tierFilter: CustomerTier?,
        cityFilter: String?
    ): Result<PaginatedResponse<CustomerItem>> {
        requestedCustomersQueries.add(Triple(query, tierFilter, page))
        return customersPageResult
    }

    override suspend fun createCustomer(
        fullName: String,
        phone: String,
        email: String?
    ): Result<CustomerItem> {
        return createCustomerResult
    }

    override suspend fun getCatalogProducts(): Result<List<CatalogProduct>> {
        return catalogResult
    }

    override suspend fun createOrder(
        customer: CustomerItem,
        items: List<OrderLineItem>,
        fulfillment: FulfillmentMethod,
        destination: String,
        notes: String
    ): Result<OrderItem> {
        lastCreateOrderDestination = destination
        lastCreateOrderNotes = notes
        return createOrderResult
    }
}

fun sampleOrder(
    id: String = "ord-1",
    orderNumber: String = "#ORD-1001",
    status: OrderStatus = OrderStatus.PENDING,
    customerName: String = "Олена Коваль",
    totalAmount: Double = 2400.0
): OrderItem {
    return OrderItem(
        id = id,
        version = 1,
        orderNumber = orderNumber,
        timeAgo = "2026-12-08",
        status = status,
        customerName = customerName,
        customerInitials = "ОК",
        isVip = totalAmount >= 5000.0,
        customerPhone = "+380501112233",
        deliveryProvider = "NovaPoshta",
        deliveryBranch = "Київ",
        deliveryAddress = "Відділення #1",
        items = listOf(
            OrderLineItem(
                productId = "prod-1",
                sku = "SKU-1",
                name = "Gift Set",
                variant = "Standard",
                quantity = 1,
                unitPrice = totalAmount
            )
        ),
        totalAmount = totalAmount,
        usdEquivalent = "$57.97",
        paymentMethod = "Prepaid",
        paymentBadge = "Prepaid",
        paymentAuthCode = "v1",
        isPaid = status == OrderStatus.CONFIRMED || status == OrderStatus.SHIPPED
    )
}

fun sampleCustomer(
    id: String = "cust-1",
    fullName: String = "Олена Коваль",
    tier: CustomerTier = CustomerTier.VIP,
    ordersCount: Int = 3,
    ltv: Double = 12000.0
): CustomerItem {
    return CustomerItem(
        id = id,
        fullName = fullName,
        initials = "ОК",
        tier = tier,
        city = "Київ",
        ordersCount = ordersCount,
        joinedDate = "2026-10-01",
        ltv = ltv,
        statusNote = "olena@merchant.hub",
        phone = "+380501112233",
        email = "olena@merchant.hub"
    )
}

fun sampleProduct(
    id: String = "prod-1",
    sku: String = "SKU-1",
    name: String = "Silk Scarf",
    unitPrice: Double = 1500.0,
    stockCount: Int = 8
): CatalogProduct {
    return CatalogProduct(
        id = id,
        sku = sku,
        name = name,
        unitPrice = unitPrice,
        stockCount = stockCount
    )
}

fun sampleDashboardSummary(
    storeName: String = "Kyiv Flagship Store",
    revenue: Double = 45000.0
): DashboardSummary {
    return DashboardSummary(
        storeName = storeName,
        dateLabel = "01.12 – 08.12",
        updatedAgo = "Synced now",
        todayRevenue = revenue,
        growthPercent = "+12.5%",
        yesterdayRevenue = 40000.0,
        revenueDiff = 5000.0,
        peakTime = "08.12",
        peakAmount = "₴ 45000",
        dailyPlan = 60000.0,
        planPercent = 0.75f,
        ordersCount = 18,
        ordersPerHour = "+18 (30d)",
        completedPercent = "90% виконано",
        avgCheck = 2500.0,
        avgCheckGrowth = "+8.2%",
        avgCheckTarget = 2250.0,
        packSpeedMin = "18 хв",
        packSpeedDelta = "(-4 хв)",
        conversionRate = "3.4%",
        conversionDelta = "(+0.6%)",
        courierPickupInfo = "1 замовлення очікує підтвердження",
        pendingOrdersCount = 1,
        chartPoints = listOf(RevenueChartPoint("08.12", revenue)),
        peakPointIndex = 0,
        isGrowthPositive = true,
        completedRatePercent = 90
    )
}
