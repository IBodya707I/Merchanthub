package com.example.merchant_hub.ui.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.domain.repository.MerchantRepository
import com.example.merchant_hub.ui.auth.components.IconLightning
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.dashboard.OrderStatusPill
import com.example.merchant_hub.ui.onboarding.components.IconHeadphones
import com.example.merchant_hub.ui.onboarding.components.IconRefresh
import com.example.merchant_hub.ui.theme.*
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun OrdersAdaptiveScreen(
    initialOrderId: String? = null,
    onNewOrderClick: () -> Unit,
    onDetailFullScreenChanged: (Boolean) -> Unit = {},
    repository: MerchantRepository = koinInject(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val coroutineScope = rememberCoroutineScope()
    val navigator = rememberListDetailPaneScaffoldNavigator<String>()

    var orders by remember { mutableStateOf<List<OrderItem>>(emptyList()) }
    var totalCount by remember { mutableStateOf(0) }
    var currentPage by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedOrderId by remember { mutableStateOf(initialOrderId) }

    fun loadOrders(page: Int, reset: Boolean, query: String = searchQuery) {
        coroutineScope.launch {
            isLoading = true
            repository.getOrdersPage(page = page, size = 5, query = query).onSuccess { response ->
                orders = if (reset) response.items else orders + response.items
                totalCount = response.totalCount
                currentPage = response.page
                hasMore = response.hasMore
                if (selectedOrderId == null && orders.isNotEmpty()) {
                    selectedOrderId = orders.first().id
                }
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadOrders(page = 1, reset = true)
    }

    LaunchedEffect(initialOrderId) {
        if (initialOrderId != null) {
            selectedOrderId = initialOrderId
            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, initialOrderId)
        }
    }

    val isSinglePane = navigator.scaffoldDirective.maxHorizontalPartitions == 1
    val isDetailVisibleOnly = isSinglePane && navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded

    LaunchedEffect(isDetailVisibleOnly) {
        onDetailFullScreenChanged(isDetailVisibleOnly)
    }

    val activeOrderId = navigator.currentDestination?.contentKey ?: selectedOrderId
    var detailedOrder by remember { mutableStateOf<OrderItem?>(null) }

    LaunchedEffect(activeOrderId, orders) {
        val targetId = activeOrderId ?: orders.firstOrNull()?.id
        if (targetId != null) {
            detailedOrder = orders.firstOrNull { it.id == targetId }
            repository.getOrderById(targetId).onSuccess { full ->
                if (full != null) {
                    detailedOrder = full
                }
            }
        } else {
            detailedOrder = null
        }
    }

    val selectedOrder = detailedOrder ?: orders.firstOrNull { it.id == activeOrderId } ?: orders.firstOrNull()

    ListDetailPaneScaffold(
        modifier = modifier.fillMaxSize(),
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        listPane = {
            AnimatedPane(
                modifier = Modifier
                    .preferredWidth(460.dp)
                    .fillMaxSize()
            ) {
                OrdersListPaneContent(
                    orders = orders,
                    totalCount = totalCount,
                    selectedOrderId = if (!isSinglePane) selectedOrder?.id else null,
                    searchQuery = searchQuery,
                    onSearchChange = { query ->
                        searchQuery = query
                        loadOrders(page = 1, reset = true, query = query)
                    },
                    hasMore = hasMore,
                    isLoading = isLoading,
                    onLoadMore = { loadOrders(page = currentPage + 1, reset = false) },
                    onRefresh = { loadOrders(page = 1, reset = true) },
                    onNewOrderClick = onNewOrderClick,
                    onSelectOrder = { orderId ->
                        selectedOrderId = orderId
                        coroutineScope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, orderId)
                        }
                    },
                    onQuickConfirm = { orderId ->
                        coroutineScope.launch {
                            repository.updateOrderStatus(orderId, OrderStatus.CONFIRMED).onSuccess { updated ->
                                if (updated != null) {
                                    orders = orders.map { if (it.id == updated.id) updated else it }
                                    if (detailedOrder?.id == updated.id) {
                                        detailedOrder = updated
                                    }
                                }
                            }
                        }
                    },
                    onConfirmAllPending = {
                        coroutineScope.launch {
                            val pendingIds = orders.filter { it.status == OrderStatus.PENDING }.map { it.id }
                            pendingIds.forEach { pid ->
                                repository.updateOrderStatus(pid, OrderStatus.CONFIRMED).onSuccess { updated ->
                                    if (updated != null) {
                                        orders = orders.map { if (it.id == updated.id) updated else it }
                                        if (detailedOrder?.id == updated.id) {
                                            detailedOrder = updated
                                        }
                                    }
                                }
                            }
                        }
                    },
                    isUk = isUk
                )
            }
        },
        detailPane = {
            AnimatedPane(
                modifier = Modifier.fillMaxSize()
            ) {
                OrderDetailsPane(
                    order = selectedOrder,
                    showBackButton = isSinglePane,
                    onBack = {
                        coroutineScope.launch {
                            navigator.navigateBack()
                        }
                    },
                    onConfirmOrder = { orderId ->
                        coroutineScope.launch {
                            repository.updateOrderStatus(orderId, OrderStatus.CONFIRMED).onSuccess { updated ->
                                if (updated != null) {
                                    orders = orders.map { if (it.id == updated.id) updated else it }
                                }
                            }
                        }
                    },
                    onCancelOrder = { orderId ->
                        coroutineScope.launch {
                            repository.updateOrderStatus(orderId, OrderStatus.CANCELLED).onSuccess { updated ->
                                if (updated != null) {
                                    orders = orders.map { if (it.id == updated.id) updated else it }
                                }
                            }
                        }
                    }
                )
            }
        }
    )
}

@Composable
private fun OrdersListPaneContent(
    orders: List<OrderItem>,
    totalCount: Int,
    selectedOrderId: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    hasMore: Boolean,
    isLoading: Boolean,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    onNewOrderClick: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onQuickConfirm: (String) -> Unit,
    onConfirmAllPending: () -> Unit,
    isUk: Boolean
) {
    val pendingCount = orders.count { it.status == OrderStatus.PENDING }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isUk) "Замовлення" else "Orders",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = totalCount.toString(),
                    color = AppTheme.colors.badgeBrandText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppTheme.colors.badgeBrandBg)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppTheme.colors.cardBg)
                        .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(10.dp))
                        .clickable { onRefresh() },
                    contentAlignment = Alignment.Center
                ) {
                    IconRefresh(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppTheme.colors.primaryButton)
                        .clickable { onNewOrderClick() },
                    contentAlignment = Alignment.Center
                ) {
                    IconPlus(modifier = Modifier.size(17.dp), tint = Color.White)
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(
                    text = if (isUk) "Пошук за номером, клієнтом..." else "Search order, customer...",
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                IconSearch(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppTheme.colors.primaryButton,
                unfocusedBorderColor = AppTheme.colors.cardBorder,
                focusedContainerColor = AppTheme.colors.cardBg,
                unfocusedContainerColor = AppTheme.colors.cardBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (pendingCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppTheme.colors.badgeBrandBg)
                    .border(1.dp, AppTheme.colors.badgeBrandBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.primaryButton)
                    )
                    val pendingLabel = if (isUk) {
                        if (pendingCount == 1) "1 замовлення очікує підтвердження"
                        else "$pendingCount замовлень очікують підтвердження"
                    } else {
                        if (pendingCount == 1) "1 pending order requires action"
                        else "$pendingCount pending orders require action"
                    }
                    Text(
                        text = pendingLabel,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppTheme.colors.cardBg)
                        .clickable { onConfirmAllPending() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconLightning(modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (isUk) "Підтвердити всі ($pendingCount)" else "Confirm All ($pendingCount)",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = orders, key = { it.id }) { order ->
                OrderListCard(
                    order = order,
                    isSelected = order.id == selectedOrderId,
                    isUk = isUk,
                    onClick = { onSelectOrder(order.id) },
                    onQuickConfirm = { onQuickConfirm(order.id) }
                )
            }

            if (hasMore) {
                item(key = "load_more") {
                    OutlinedButton(
                        onClick = onLoadMore,
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AppTheme.colors.cardBorder)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (isUk) "Завантажити ще" else "Load More Orders",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item(key = "live_sync_footer") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AppTheme.colors.badgeBrandBg)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconRefresh(modifier = Modifier.size(12.dp), tint = AppTheme.colors.badgeBrandText)
                        Text(
                            text = if (isUk) "Live Sync Активний • Щойно оновлено" else "Live Sync Active • Updated just now",
                            color = AppTheme.colors.badgeBrandText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderListCard(
    order: OrderItem,
    isSelected: Boolean,
    isUk: Boolean,
    onClick: () -> Unit,
    onQuickConfirm: () -> Unit
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else AppTheme.colors.cardBorder
    val borderWidth = if (isSelected) 1.5.dp else 1.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppTheme.colors.cardBg)
            .border(borderWidth, borderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = order.orderNumber,
                        style = AppTheme.typography.codeMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "• ${order.timeAgo}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                OrderStatusPill(status = order.status, isUk = isUk)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = order.customerName,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (order.isVip) {
                        Text(
                            text = "★ VIP",
                            color = AppTheme.colors.badgeBrandText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AppTheme.colors.badgeBrandBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Text(
                    text = "${order.items.size} ${if (isUk) "поз." else "items"}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = "${order.deliveryProvider} • ${order.deliveryBranch}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )

            if (order.cancelReason != null) {
                Text(
                    text = order.cancelReason,
                    color = if (AppTheme.colors.isDark) Red400 else Red500,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            } else {
                val firstItem = order.items.firstOrNull()
                if (firstItem != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppTheme.colors.subCardBg)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AppTheme.colors.badgeBrandBg),
                            contentAlignment = Alignment.Center
                        ) {
                            IconHeadphones(modifier = Modifier.size(16.dp), tint = AppTheme.colors.badgeBrandText)
                        }
                        Column {
                            Text(
                                text = firstItem.name,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = "SKU: ${firstItem.sku} • Qty: ${firstItem.quantity}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatUah(order.totalAmount),
                        style = AppTheme.typography.codeMedium,
                        color = if (order.status == OrderStatus.CANCELLED) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (order.status == OrderStatus.CANCELLED) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Text(
                        text = if (order.isPaid) "✓ ${order.paymentBadge}" else order.paymentMethod,
                        color = if (order.isPaid) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                when (order.status) {
                    OrderStatus.PENDING -> {
                        Button(
                            onClick = onQuickConfirm,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppTheme.colors.primaryButton,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (isUk) "Підтвердити →" else "Confirm →",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    else -> {
                        OutlinedButton(
                            onClick = onClick,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, AppTheme.colors.cardBorder)
                        ) {
                            Text(
                                text = if (isUk) "Деталі ›" else "Details ›",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
