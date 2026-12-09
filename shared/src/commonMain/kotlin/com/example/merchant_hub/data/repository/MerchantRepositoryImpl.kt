package com.example.merchant_hub.data.repository

import com.example.merchant_hub.core.settings.AppSettings
import com.example.merchant_hub.core.util.currentLocalEpochDays
import com.example.merchant_hub.core.util.epochDaysToDayMonth
import com.example.merchant_hub.core.util.parseIsoDateToEpochDays
import com.example.merchant_hub.data.mapper.extractInitials
import com.example.merchant_hub.data.mapper.normalizePhone
import com.example.merchant_hub.data.mapper.toCatalogProduct
import com.example.merchant_hub.data.mapper.toDomainCustomer
import com.example.merchant_hub.data.mapper.toDomainOrder
import com.example.merchant_hub.data.remote.LiveMerchantApiService
import com.example.merchant_hub.data.remote.dto.*
import com.example.merchant_hub.domain.model.*
import com.example.merchant_hub.domain.repository.MerchantRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlin.math.roundToInt

class MerchantRepositoryImpl(
    private val apiService: LiveMerchantApiService,
    private val appSettings: AppSettings
) : MerchantRepository {

    private var cachedProductsById: Map<String, CatalogProduct> = emptyMap()

    private val storeId: String
        get() = appSettings.activeStoreId

    override suspend fun getDashboardSummary(period: DashboardPeriod): Result<DashboardSummary> {
        return runCatching {
            coroutineScope {
                val pagedDeferred = async {
                    apiService.getOrdersPaged(
                        storeId = storeId,
                        page = 1,
                        pageSize = 100
                    )
                }
                val storeNameDeferred = async { apiService.getStoreName(storeId) }

                val paged = pagedDeferred.await()
                val orders = paged.items
                val storeName = storeNameDeferred.await() ?: "Kyiv Flagship Store"

                val ordersWithDays = orders.map { dto ->
                    dto to dto.createdAt?.let { parseIsoDateToEpochDays(it) }
                }
                val todayDay = currentLocalEpochDays()
                val periodDays = period.days
                val startDay = if (periodDays != null) {
                    todayDay - periodDays + 1
                } else {
                    ordersWithDays.mapNotNull { it.second }.minOrNull()?.coerceAtMost(todayDay) ?: (todayDay - 29)
                }
                val endDay = todayDay

                val periodAllOrders = ordersWithDays
                    .filter { (_, day) -> day != null && day in startDay..endDay }
                    .map { it.first }
                val previousPeriodOrders = if (periodDays != null) {
                    val prevStart = startDay - periodDays
                    ordersWithDays
                        .filter { (_, day) -> day != null && day in prevStart until startDay }
                        .map { it.first }
                } else {
                    emptyList()
                }

                val activeMonthlyOrders = periodAllOrders.filter { !it.status.equals("Cancelled", ignoreCase = true) }
                val activePreviousOrders = previousPeriodOrders.filter { !it.status.equals("Cancelled", ignoreCase = true) }

                val monthlyRevenue = activeMonthlyOrders.sumOf { it.totalAmount }
                val previousRevenue = activePreviousOrders.sumOf { it.totalAmount }
                val revenueDiff = monthlyRevenue - previousRevenue
                val isGrowthPositive = revenueDiff >= 0.0
                val growthText = when {
                    periodDays == null -> if (monthlyRevenue > 0.0) "All time" else "0%"
                    previousRevenue > 0.0 -> {
                        val pctTenths = ((revenueDiff / previousRevenue) * 1000.0).roundToInt()
                        val sign = if (pctTenths >= 0) "+" else "-"
                        val absTenths = if (pctTenths >= 0) pctTenths else -pctTenths
                        "$sign${absTenths / 10}.${absTenths % 10}%"
                    }
                    monthlyRevenue > 0.0 -> "+100%"
                    else -> "0%"
                }

                val dailyTotals = activeMonthlyOrders
                    .mapNotNull { dto ->
                        val day = dto.createdAt?.let { parseIsoDateToEpochDays(it) }
                        day?.let { it to dto.totalAmount }
                    }
                    .groupBy({ it.first }, { it.second })
                    .mapValues { (_, amounts) -> amounts.sum() }

                val chartPoints = (startDay..endDay).map { epochDay ->
                    RevenueChartPoint(
                        label = epochDaysToDayMonth(epochDay),
                        amount = dailyTotals[epochDay] ?: 0.0
                    )
                }

                val peakIndex = chartPoints.indices.maxByOrNull { chartPoints[it].amount } ?: 0
                val peakPoint = chartPoints.getOrNull(peakIndex)
                val peakTime = peakPoint?.label ?: epochDaysToDayMonth(endDay)
                val peakAmountText = "₴ ${(peakPoint?.amount ?: monthlyRevenue).roundToInt()}"

                val activeCount = periodAllOrders.size
                val avgCheck = if (activeMonthlyOrders.isNotEmpty()) monthlyRevenue / activeMonthlyOrders.size else 0.0
                val pendingCount = periodAllOrders.count { it.status.equals("Submitted", ignoreCase = true) }
                val completedCount = periodAllOrders.count {
                    it.status.equals("Paid", ignoreCase = true) ||
                        it.status.equals("Confirmed", ignoreCase = true) ||
                        it.status.equals("Approved", ignoreCase = true) ||
                        it.status.equals("Shipped", ignoreCase = true) ||
                        it.status.equals("Delivered", ignoreCase = true)
                }
                val completedPct = if (periodAllOrders.isNotEmpty()) ((completedCount * 100.0) / periodAllOrders.size).roundToInt() else 100
                val minPlan = when (period) {
                    DashboardPeriod.LAST_7_DAYS -> 20000.0
                    DashboardPeriod.LAST_30_DAYS -> 50000.0
                    DashboardPeriod.LAST_90_DAYS -> 150000.0
                    DashboardPeriod.ALL_TIME -> 200000.0
                }
                val planStep = if (period == DashboardPeriod.LAST_7_DAYS) 5000.0 else 10000.0
                val monthlyPlan = maxOf(((monthlyRevenue * 1.15) / planStep).roundToInt() * planStep, minPlan)
                val planPct = (monthlyRevenue / monthlyPlan).toFloat().coerceIn(0.05f, 1f)

                val periodLabel = "${epochDaysToDayMonth(startDay)} – ${epochDaysToDayMonth(endDay)}"

                val courierInfo = when (pendingCount) {
                    0 -> "Усі замовлення підтверджено"
                    1 -> "1 замовлення очікує підтвердження"
                    in 2..4 -> "$pendingCount замовлення очікують підтвердження"
                    else -> "$pendingCount замовлень очікують підтвердження"
                }

                DashboardSummary(
                    storeName = storeName,
                    dateLabel = periodLabel,
                    updatedAgo = "Synced now",
                    todayRevenue = monthlyRevenue,
                    growthPercent = growthText,
                    yesterdayRevenue = previousRevenue,
                    revenueDiff = revenueDiff,
                    peakTime = peakTime,
                    peakAmount = peakAmountText,
                    dailyPlan = monthlyPlan,
                    planPercent = planPct,
                    ordersCount = activeCount,
                    ordersPerHour = if (periodDays != null) "+$activeCount (${periodDays}d)" else "+$activeCount (all)",
                    completedPercent = "$completedPct% виконано",
                    avgCheck = avgCheck,
                    avgCheckGrowth = "+8.2%",
                    avgCheckTarget = maxOf(avgCheck * 0.9, 550.0),
                    packSpeedMin = "18 хв",
                    packSpeedDelta = "(-4 хв)",
                    conversionRate = "3.4%",
                    conversionDelta = "(+0.6%)",
                    courierPickupInfo = courierInfo,
                    pendingOrdersCount = pendingCount,
                    chartPoints = chartPoints,
                    peakPointIndex = peakIndex,
                    isGrowthPositive = isGrowthPositive,
                    completedRatePercent = completedPct
                )
            }
        }
    }

    override suspend fun getOrdersPage(
        page: Int,
        size: Int,
        query: String,
        statusFilter: OrderStatus?
    ): Result<PaginatedResponse<OrderItem>> {
        return runCatching {
            coroutineScope {
                val customersDeferred = async {
                    runCatching { apiService.getCustomers(storeId) }.getOrDefault(emptyList())
                }
                val productsDeferred = async { getProductsMap() }

                if (statusFilter == OrderStatus.CONFIRMED) {
                    val pagedDeferred = async {
                        apiService.getOrdersPaged(
                            storeId = storeId,
                            page = 1,
                            pageSize = 100,
                            search = query.takeIf { it.isNotBlank() },
                            status = null
                        )
                    }
                    val customersMap = customersDeferred.await().associateBy { it.id }
                    val productsMap = productsDeferred.await()
                    val filtered = pagedDeferred.await().items
                        .map { dto -> dto.toDomainOrder(customersMap[dto.customerId], productsMap) }
                        .filter { it.status == OrderStatus.CONFIRMED }
                    val fromIndex = ((page - 1) * size).coerceAtMost(filtered.size)
                    val toIndex = (fromIndex + size).coerceAtMost(filtered.size)
                    PaginatedResponse(
                        items = filtered.subList(fromIndex, toIndex),
                        page = page,
                        pageSize = size,
                        totalCount = filtered.size,
                        hasMore = toIndex < filtered.size
                    )
                } else {
                    val backendStatus = when (statusFilter) {
                        OrderStatus.PENDING -> "Submitted"
                        OrderStatus.SHIPPED -> "Shipped"
                        OrderStatus.CANCELLED -> "Cancelled"
                        OrderStatus.CONFIRMED, null -> null
                    }
                    val pagedDeferred = async {
                        apiService.getOrdersPaged(
                            storeId = storeId,
                            page = page,
                            pageSize = size,
                            search = query.takeIf { it.isNotBlank() },
                            status = backendStatus
                        )
                    }

                    val customersMap = customersDeferred.await().associateBy { it.id }
                    val productsMap = productsDeferred.await()
                    val paged = pagedDeferred.await()

                    val mapped = paged.items.map { dto ->
                        dto.toDomainOrder(customersMap[dto.customerId], productsMap)
                    }

                    PaginatedResponse(
                        items = mapped,
                        page = paged.page,
                        pageSize = paged.pageSize,
                        totalCount = paged.totalCount,
                        hasMore = paged.hasNext
                    )
                }
            }
        }
    }

    override suspend fun getOrderById(id: String): Result<OrderItem?> {
        return runCatching {
            val dto = apiService.getOrderById(id, storeId) ?: return@runCatching null
            val customer = runCatching { apiService.getCustomers(storeId) }
                .getOrDefault(emptyList())
                .firstOrNull { it.id == dto.customerId }
            val productsMap = getProductsMap()
            dto.toDomainOrder(customer, productsMap)
        }
    }

    override suspend fun updateOrderStatus(id: String, newStatus: OrderStatus): Result<OrderItem?> {
        return runCatching {
            val current = apiService.getOrderById(id, storeId) ?: return@runCatching null
            if (newStatus == OrderStatus.CONFIRMED && current.status.equals("Submitted", ignoreCase = true)) {
                runCatching {
                    apiService.approveOrder(id, storeId)
                }.recoverCatching {
                    apiService.payOrder(id, storeId)
                }.onFailure {
                    apiService.changeOrderStatus(
                        id = id,
                        request = ChangeOrderStatusApiDto(
                            storeId = storeId,
                            expectedVersion = current.version,
                            newStatus = "Confirmed",
                            changedBy = "merchant",
                            comment = "Confirmed via Merchant Hub"
                        )
                    )
                }
            } else if (newStatus == OrderStatus.SHIPPED) {
                runCatching {
                    apiService.changeOrderStatus(
                        id = id,
                        request = ChangeOrderStatusApiDto(
                            storeId = storeId,
                            expectedVersion = current.version,
                            newStatus = "Shipped",
                            changedBy = "merchant",
                            comment = "Shipped via Merchant Hub"
                        )
                    )
                }.getOrElse { error ->
                    val canTryPay = current.status.equals("Approved", ignoreCase = true) ||
                        current.status.equals("Confirmed", ignoreCase = true)
                    if (!canTryPay) {
                        throw error
                    }
                    apiService.payOrder(id, storeId)
                    val afterPay = apiService.getOrderById(id, storeId)
                    apiService.changeOrderStatus(
                        id = id,
                        request = ChangeOrderStatusApiDto(
                            storeId = storeId,
                            expectedVersion = afterPay?.version ?: (current.version + 1),
                            newStatus = "Shipped",
                            changedBy = "merchant",
                            comment = "Shipped via Merchant Hub"
                        )
                    )
                }
            } else {
                val backendStatus = when (newStatus) {
                    OrderStatus.PENDING -> "Submitted"
                    OrderStatus.CONFIRMED -> "Confirmed"
                    OrderStatus.SHIPPED -> "Shipped"
                    OrderStatus.CANCELLED -> "Cancelled"
                }
                apiService.changeOrderStatus(
                    id = id,
                    request = ChangeOrderStatusApiDto(
                        storeId = storeId,
                        expectedVersion = current.version,
                        newStatus = backendStatus,
                        changedBy = "merchant",
                        comment = "Updated via Merchant Hub"
                    )
                )
            }
            val updated = apiService.getOrderById(id, storeId) ?: return@runCatching null
            val customer = runCatching { apiService.getCustomers(storeId) }
                .getOrDefault(emptyList())
                .firstOrNull { it.id == updated.customerId }
            val productsMap = getProductsMap()
            updated.toDomainOrder(customer, productsMap)
        }
    }

    override suspend fun getCustomersPage(
        page: Int,
        size: Int,
        query: String,
        tierFilter: CustomerTier?,
        cityFilter: String?
    ): Result<PaginatedResponse<CustomerItem>> {
        return runCatching {
            val allOrders = runCatching {
                apiService.getOrdersPaged(storeId = storeId, page = 1, pageSize = 100).items
            }.getOrDefault(emptyList())
            val ordersByCustomer = allOrders.groupBy { it.customerId }

            val mapped = apiService.getCustomers(storeId).map { dto ->
                dto.toDomainCustomer(ordersByCustomer[dto.id].orEmpty())
            }

            val filtered = mapped.filter { customer ->
                val matchesQuery = query.isBlank() ||
                    customer.fullName.contains(query, ignoreCase = true) ||
                    customer.email.contains(query, ignoreCase = true) ||
                    customer.phone.contains(query, ignoreCase = true)
                val matchesTier = tierFilter == null || customer.tier == tierFilter
                val matchesCity = cityFilter == null || customer.city.equals(cityFilter, ignoreCase = true)
                matchesQuery && matchesTier && matchesCity
            }

            val fromIndex = (page - 1) * size
            if (fromIndex >= filtered.size) {
                PaginatedResponse(emptyList(), page, size, filtered.size, false)
            } else {
                val toIndex = minOf(fromIndex + size, filtered.size)
                PaginatedResponse(
                    items = filtered.subList(fromIndex, toIndex),
                    page = page,
                    pageSize = size,
                    totalCount = filtered.size,
                    hasMore = toIndex < filtered.size
                )
            }
        }
    }

    override suspend fun createCustomer(
        fullName: String,
        phone: String,
        email: String?
    ): Result<CustomerItem> {
        return runCatching {
            val cleanName = fullName.trim()
            if (cleanName.length < 2) {
                throw IllegalArgumentException("Name must be at least 2 characters")
            }
            val digits = phone.filter { it.isDigit() }
            val cleanPhone = when {
                digits.startsWith("0") && digits.length == 10 -> "+38$digits"
                digits.length in 8..15 && !digits.startsWith("0") -> "+$digits"
                else -> throw IllegalArgumentException("Enter a valid phone number, e.g. +380501234567")
            }
            val cleanEmail = email?.trim()?.takeIf { it.isNotBlank() }
            val dto = apiService.createCustomer(
                CreateCustomerApiDto(
                    storeId = storeId,
                    phone = cleanPhone,
                    email = cleanEmail,
                    fullName = cleanName
                )
            )
            val resolvedName = dto.fullName.ifBlank { cleanName }
            CustomerItem(
                id = dto.id,
                fullName = resolvedName,
                initials = extractInitials(resolvedName),
                tier = CustomerTier.NEW,
                city = "Київ",
                ordersCount = 0,
                joinedDate = dto.createdAt?.take(10) ?: "2026",
                ltv = 0.0,
                repeatRate = null,
                lastOrderAgo = null,
                statusNote = dto.email ?: dto.phone,
                statusActionLabel = if (dto.isRegistered) "Зареєстрований" else "Гість",
                phone = dto.phone,
                email = dto.email.orEmpty()
            )
        }
    }

    private suspend fun getProductsMap(): Map<String, CatalogProduct> {
        val existing = cachedProductsById
        if (existing.isNotEmpty()) return existing
        return getCatalogProducts().getOrDefault(emptyList()).associateBy { it.id }
    }

    override suspend fun getCatalogProducts(): Result<List<CatalogProduct>> {
        return runCatching {
            val mapped = apiService.getProducts(storeId = storeId, page = 1, pageSize = 100).items.map { dto ->
                dto.toCatalogProduct()
            }
            cachedProductsById = mapped.associateBy { it.id }
            mapped
        }
    }

    override suspend fun createOrder(
        customer: CustomerItem,
        items: List<OrderLineItem>,
        fulfillment: FulfillmentMethod,
        destination: String,
        notes: String
    ): Result<OrderItem> {
        return runCatching {
            val provider = when (fulfillment) {
                FulfillmentMethod.NOVA_POSHTA -> "NovaPoshta"
                FulfillmentMethod.COURIER -> "NovaPoshta"
                FulfillmentMethod.SELF_PICKUP -> "UkrPoshta"
            }
            val cleanPhone = normalizePhone(customer.phone)
            val createdDto = apiService.createOrder(
                CreateOrderApiDto(
                    storeId = storeId,
                    customerId = customer.id.takeIf { it.length >= 32 },
                    customerPhone = cleanPhone,
                    customerFullName = customer.fullName.ifBlank { "Merchant Customer" },
                    customerEmail = customer.email.takeIf { it.contains("@") },
                    deliveryProvider = provider,
                    city = customer.city.ifBlank { "Київ" },
                    warehouseAddress = if (fulfillment == FulfillmentMethod.SELF_PICKUP) {
                        "Самовивіз із магазину"
                    } else {
                        destination.ifBlank { "Відділення #42, Київ" }
                    },
                    recipientPhone = cleanPhone,
                    notes = notes.takeIf { it.isNotBlank() },
                    paymentMethod = "Prepaid",
                    items = items.map {
                        CreateOrderItemApiDto(
                            productId = it.productId,
                            quantity = it.quantity
                        )
                    }
                )
            )
            createdDto.toDomainOrder(
                customer = null,
                productsMap = getProductsMap(),
                fallbackCustomerName = customer.fullName,
                fallbackPhone = cleanPhone
            )
        }
    }
}
