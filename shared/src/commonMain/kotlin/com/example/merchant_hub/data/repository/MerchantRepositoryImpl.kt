package com.example.merchant_hub.data.repository

import com.example.merchant_hub.core.settings.AppSettings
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
                val latestDay = ordersWithDays.mapNotNull { it.second }.maxOrNull()
                val periodDays = period.days

                val periodAllOrders = if (latestDay != null && periodDays != null) {
                    ordersWithDays.filter { (_, day) -> day != null && day > latestDay - periodDays }.map { it.first }
                } else {
                    orders
                }
                val previousPeriodOrders = if (latestDay != null && periodDays != null) {
                    ordersWithDays.filter { (_, day) -> day != null && day in (latestDay - periodDays * 2 + 1)..(latestDay - periodDays) }.map { it.first }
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

                val dailyGrouped = activeMonthlyOrders
                    .mapNotNull { dto ->
                        val dateKey = dto.createdAt?.take(10)?.takeIf { parseIsoDateToEpochDays(it) != null }
                        dateKey?.let { it to dto.totalAmount }
                    }
                    .groupBy({ it.first }, { it.second })
                    .toList()
                    .sortedBy { it.first }

                val rawPoints = dailyGrouped.map { (isoDate, amounts) ->
                    RevenueChartPoint(
                        label = formatDayMonth(isoDate),
                        amount = amounts.sum()
                    )
                }
                val chartPoints = if (rawPoints.size == 1) {
                    listOf(RevenueChartPoint(label = rawPoints.first().label, amount = 0.0)) + rawPoints
                } else {
                    rawPoints
                }

                val peakIndex = chartPoints.indices.maxByOrNull { chartPoints[it].amount } ?: 0
                val peakPoint = chartPoints.getOrNull(peakIndex)
                val peakTime = peakPoint?.label ?: (periodDays?.let { "${it}d" } ?: "All")
                val peakAmountText = "₴ ${(peakPoint?.amount ?: monthlyRevenue).roundToInt()}"

                val activeCount = periodAllOrders.size
                val avgCheck = if (activeMonthlyOrders.isNotEmpty()) monthlyRevenue / activeMonthlyOrders.size else 0.0
                val pendingCount = periodAllOrders.count { it.status.equals("Submitted", ignoreCase = true) }
                val completedCount = periodAllOrders.count {
                    it.status.equals("Paid", ignoreCase = true) || it.status.equals("Shipped", ignoreCase = true)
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

                val periodLabel = when {
                    rawPoints.size >= 2 -> "${rawPoints.first().label} – ${rawPoints.last().label}"
                    periodDays != null -> "${periodDays}d • Live"
                    else -> "All • Live"
                }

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

    private fun parseIsoDateToEpochDays(dateStr: String): Int? {
        val parts = dateStr.take(10).split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        val yr = y - if (m <= 2) 1 else 0
        val era = if (yr >= 0) yr / 400 else (yr - 399) / 400
        val yoe = yr - era * 400
        val doy = (153 * (m + if (m > 2) -3 else 9) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    private fun formatDayMonth(isoDate: String): String {
        val parts = isoDate.take(10).split("-")
        return if (parts.size == 3) "${parts[2]}.${parts[1]}" else isoDate
    }

    override suspend fun getOrdersPage(page: Int, size: Int, query: String): Result<PaginatedResponse<OrderItem>> {
        return runCatching {
            coroutineScope {
                val customersDeferred = async {
                    runCatching { apiService.getCustomers(storeId) }.getOrDefault(emptyList())
                }
                val pagedDeferred = async {
                    apiService.getOrdersPaged(
                        storeId = storeId,
                        page = page,
                        pageSize = size,
                        search = query.takeIf { it.isNotBlank() }
                    )
                }

                val customersMap = customersDeferred.await().associateBy { it.id }
                val paged = pagedDeferred.await()

                val mapped = paged.items.map { dto ->
                    mapOrder(dto, customersMap[dto.customerId])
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

    override suspend fun getOrderById(id: String): Result<OrderItem?> {
        return runCatching {
            val dto = apiService.getOrderById(id, storeId) ?: return@runCatching null
            val customer = runCatching { apiService.getCustomers(storeId) }
                .getOrDefault(emptyList())
                .firstOrNull { it.id == dto.customerId }
            mapOrder(dto, customer)
        }
    }

    override suspend fun updateOrderStatus(id: String, newStatus: OrderStatus): Result<OrderItem?> {
        return runCatching {
            val current = apiService.getOrderById(id, storeId) ?: return@runCatching null
            if (newStatus == OrderStatus.CONFIRMED && current.status.equals("Submitted", ignoreCase = true)) {
                runCatching {
                    apiService.payOrder(id, storeId)
                }.onFailure {
                    apiService.changeOrderStatus(
                        id = id,
                        request = ChangeOrderStatusApiDto(
                            storeId = storeId,
                            expectedVersion = current.version,
                            newStatus = "Paid",
                            changedBy = "merchant",
                            comment = "Confirmed via Merchant Hub"
                        )
                    )
                }
            } else {
                val backendStatus = when (newStatus) {
                    OrderStatus.PENDING -> "Submitted"
                    OrderStatus.CONFIRMED -> "Paid"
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
            mapOrder(updated, customer)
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
                val customerOrders = ordersByCustomer[dto.id].orEmpty()
                val ltv = customerOrders.sumOf { it.totalAmount }
                val tier = when {
                    ltv >= 10000.0 || customerOrders.size >= 3 -> CustomerTier.VIP
                    dto.isRegistered || customerOrders.size >= 1 -> CustomerTier.REGULAR
                    else -> CustomerTier.NEW
                }
                val city = customerOrders.firstOrNull()?.details?.city?.takeIf { it.isNotBlank() } ?: "Київ"
                CustomerItem(
                    id = dto.id,
                    fullName = dto.fullName.ifBlank { "Customer" },
                    initials = extractInitials(dto.fullName),
                    tier = tier,
                    city = city,
                    ordersCount = customerOrders.size,
                    joinedDate = dto.createdAt?.take(10) ?: "2026",
                    ltv = ltv,
                    repeatRate = if (customerOrders.size >= 2) "Повторний покупець" else null,
                    lastOrderAgo = customerOrders.firstOrNull()?.createdAt?.take(10),
                    statusNote = dto.email ?: dto.phone,
                    statusActionLabel = if (dto.isRegistered) "Зареєстрований" else "Гість",
                    phone = dto.phone,
                    email = dto.email.orEmpty()
                )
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

    override suspend fun getCatalogProducts(): Result<List<CatalogProduct>> {
        return runCatching {
            apiService.getProducts(storeId = storeId, page = 1, pageSize = 50).items.map { dto ->
                CatalogProduct(
                    id = dto.id,
                    sku = dto.sku.ifBlank { dto.id.take(8) },
                    name = dto.name,
                    unitPrice = dto.price,
                    stockCount = dto.availableStock
                )
            }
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
            mapOrder(createdDto, null, fallbackCustomerName = customer.fullName, fallbackPhone = cleanPhone)
        }
    }

    private fun mapOrder(
        dto: OrderApiDto,
        customer: CustomerApiDto?,
        fallbackCustomerName: String? = null,
        fallbackPhone: String? = null
    ): OrderItem {
        val status = when (dto.status?.lowercase()) {
            "submitted" -> OrderStatus.PENDING
            "paid", "confirmed" -> OrderStatus.CONFIRMED
            "shipped", "delivered" -> OrderStatus.SHIPPED
            "cancelled" -> OrderStatus.CANCELLED
            else -> OrderStatus.PENDING
        }
        val customerName = customer?.fullName?.takeIf { it.isNotBlank() }
            ?: fallbackCustomerName
            ?: "Customer ${dto.customerId.take(6)}"
        val phone = customer?.phone?.takeIf { it.isNotBlank() }
            ?: dto.details?.recipientPhone?.takeIf { it.isNotBlank() }
            ?: fallbackPhone
            ?: "+380501112233"
        val shortCode = dto.id.takeLast(6).uppercase()
        val isPaid = status == OrderStatus.CONFIRMED || status == OrderStatus.SHIPPED
        val usd = ((dto.totalAmount / 41.4) * 100.0).roundToInt() / 100.0

        return OrderItem(
            id = dto.id,
            version = dto.version,
            orderNumber = "#ORD-$shortCode",
            timeAgo = dto.createdAt?.take(10) ?: "Live",
            status = status,
            customerName = customerName,
            customerInitials = extractInitials(customerName),
            isVip = dto.totalAmount >= 5000.0,
            customerPhone = phone,
            deliveryProvider = dto.details?.deliveryProvider ?: "NovaPoshta",
            deliveryBranch = dto.details?.city ?: "Київ",
            deliveryAddress = dto.details?.warehouseAddress ?: "Відділення #1",
            items = dto.items.map { item ->
                OrderLineItem(
                    productId = item.productId,
                    sku = item.productId.take(8).uppercase(),
                    name = item.productName ?: "Product",
                    variant = "Snapshot",
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                    fxRateLabel = "41.40 UAH/USD"
                )
            },
            totalAmount = dto.totalAmount,
            usdEquivalent = "$$usd (Locked @ 41.40)",
            paymentMethod = dto.paymentMethod ?: "Prepaid",
            paymentBadge = dto.paymentMethod ?: "Prepaid",
            paymentAuthCode = "v${dto.version}",
            isPaid = isPaid,
            cancelReason = if (status == OrderStatus.CANCELLED) dto.details?.notes else null
        )
    }

    private fun extractInitials(fullName: String): String {
        val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "CU"
        }
    }

    private fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length >= 10) "+$digits" else "+380501112233"
    }
}
