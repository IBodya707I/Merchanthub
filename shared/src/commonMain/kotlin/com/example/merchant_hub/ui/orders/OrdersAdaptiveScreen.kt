package com.example.merchant_hub.ui.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.ui.auth.components.IconLightning
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.dashboard.OrderStatusPill
import com.example.merchant_hub.ui.onboarding.components.IconHeadphones
import com.example.merchant_hub.ui.onboarding.components.IconRefresh
import com.example.merchant_hub.ui.orders.mvi.OrdersEffect
import com.example.merchant_hub.ui.orders.mvi.OrdersIntent
import com.example.merchant_hub.ui.orders.mvi.OrdersViewModel
import com.example.merchant_hub.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun OrdersAdaptiveScreen(
    initialOrderId: String? = null,
    onInitialOrderConsumed: () -> Unit = {},
    initialStatusFilter: OrderStatus? = null,
    filterTriggerVersion: Int = 0,
    onNewOrderClick: () -> Unit,
    onOpenSaved: (() -> Unit)? = null,
    onDetailFullScreenChanged: (Boolean) -> Unit = {},
    viewModel: OrdersViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val coroutineScope = rememberCoroutineScope()
    val navigator = rememberListDetailPaneScaffoldNavigator<String>()
    val snackbarHostState = remember { SnackbarHostState() }

    val pagingItems = viewModel.ordersFlow.collectAsLazyPagingItems()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val searchQuery = state.searchQuery
    val selectedStatus = state.selectedStatus
    val totalCount = state.totalCount
    val selectedOrder = state.selectedOrder
    val savedOrderIds = state.savedOrderIds

    LaunchedEffect(filterTriggerVersion) {
        if (filterTriggerVersion > 0) {
            viewModel.handleIntent(OrdersIntent.StatusFilterSelected(initialStatusFilter))
        }
    }

    LaunchedEffect(viewModel, isUk) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                OrdersEffect.RefreshOrders -> pagingItems.refresh()
                OrdersEffect.ShowStatusUpdated -> {
                    snackbarHostState.showSnackbar(
                        if (isUk) "Статус замовлення оновлено" else "Order status updated"
                    )
                }
                is OrdersEffect.ShowError -> {
                    val info = formatUiError(effect.message, isUk)
                    snackbarHostState.showSnackbar("${info.title}: ${info.description}")
                }
            }
        }
    }

    val isSinglePane = navigator.scaffoldDirective.maxHorizontalPartitions == 1
    val isDetailVisibleOnly = isSinglePane && navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded

    LaunchedEffect(initialOrderId) {
        if (initialOrderId != null) {
            viewModel.handleIntent(OrdersIntent.SelectOrder(initialOrderId))
            if (isSinglePane) {
                navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, initialOrderId)
            }
            onInitialOrderConsumed()
        }
    }

    LaunchedEffect(pagingItems.itemCount, isSinglePane) {
        if (!isSinglePane && selectedOrder == null && pagingItems.itemCount > 0) {
            val first = pagingItems[0]
            if (first != null) {
                viewModel.handleIntent(OrdersIntent.SelectOrder(first.id, first))
            }
        }
    }

    LaunchedEffect(isSinglePane) {
        if (!isSinglePane && navigator.canNavigateBack()) {
            navigator.navigateBack()
        }
    }

    LaunchedEffect(isDetailVisibleOnly) {
        onDetailFullScreenChanged(isDetailVisibleOnly)
    }

    Box(modifier = modifier.fillMaxSize()) {
        ListDetailPaneScaffold(
            modifier = Modifier.fillMaxSize(),
            directive = navigator.scaffoldDirective,
            value = navigator.scaffoldValue,
            listPane = {
                AnimatedPane(
                    modifier = Modifier
                        .preferredWidth(460.dp)
                        .fillMaxSize()
                ) {
                    OrdersListPaneContent(
                        pagingItems = pagingItems,
                        totalCount = totalCount,
                        selectedOrderId = if (!isSinglePane) selectedOrder?.id else null,
                        savedOrderIds = savedOrderIds,
                        searchQuery = searchQuery,
                        selectedStatus = selectedStatus,
                        onSearchChange = { query ->
                            viewModel.handleIntent(OrdersIntent.SearchQueryChanged(query))
                        },
                        onStatusSelected = { status ->
                            viewModel.handleIntent(OrdersIntent.StatusFilterSelected(status))
                        },
                        onRefresh = {
                            pagingItems.refresh()
                        },
                        onNewOrderClick = onNewOrderClick,
                        onOpenSaved = onOpenSaved,
                        onSelectOrder = { order ->
                            viewModel.handleIntent(OrdersIntent.SelectOrder(order.id, order))
                            if (isSinglePane) {
                                coroutineScope.launch {
                                    navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, order.id)
                                }
                            }
                        },
                        onQuickConfirm = { orderId ->
                            viewModel.handleIntent(OrdersIntent.UpdateOrderStatus(orderId, OrderStatus.CONFIRMED))
                        },
                        onQuickShip = { orderId ->
                            viewModel.handleIntent(OrdersIntent.UpdateOrderStatus(orderId, OrderStatus.SHIPPED))
                        },
                        onConfirmAllPending = { pendingIds ->
                            viewModel.handleIntent(OrdersIntent.ConfirmAllPending(pendingIds))
                        },
                        onToggleSave = { order ->
                            viewModel.handleIntent(OrdersIntent.ToggleSaveOrder(order))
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
                            viewModel.handleIntent(OrdersIntent.UpdateOrderStatus(orderId, OrderStatus.CONFIRMED))
                        },
                        onCancelOrder = { orderId ->
                            viewModel.handleIntent(OrdersIntent.UpdateOrderStatus(orderId, OrderStatus.CANCELLED))
                        },
                        onShipOrder = { orderId ->
                            viewModel.handleIntent(OrdersIntent.UpdateOrderStatus(orderId, OrderStatus.SHIPPED))
                        }
                    )
                }
            }
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Composable
private fun OrdersListPaneContent(
    pagingItems: LazyPagingItems<OrderItem>,
    totalCount: Int,
    selectedOrderId: String?,
    savedOrderIds: Set<String>,
    searchQuery: String,
    selectedStatus: OrderStatus?,
    onSearchChange: (String) -> Unit,
    onStatusSelected: (OrderStatus?) -> Unit,
    onRefresh: () -> Unit,
    onNewOrderClick: () -> Unit,
    onOpenSaved: (() -> Unit)?,
    onSelectOrder: (OrderItem) -> Unit,
    onQuickConfirm: (String) -> Unit,
    onQuickShip: (String) -> Unit,
    onConfirmAllPending: (List<String>) -> Unit,
    onToggleSave: (OrderItem) -> Unit,
    isUk: Boolean
) {
    val loadedItems = pagingItems.itemSnapshotList.items
    val pendingIds = loadedItems.filter { it.status == OrderStatus.PENDING }.map { it.id }
    val pendingCount = pendingIds.size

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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val statusOptions = listOf(
                null to if (isUk) "Всі" else "All",
                OrderStatus.PENDING to if (isUk) "Очікують" else "Pending",
                OrderStatus.CONFIRMED to if (isUk) "Підтверджені" else "Confirmed",
                OrderStatus.SHIPPED to if (isUk) "Відправлені" else "Shipped",
                OrderStatus.CANCELLED to if (isUk) "Скасовані" else "Cancelled"
            )
            statusOptions.forEach { (statusOption, label) ->
                val isSelected = selectedStatus == statusOption
                Text(
                    text = label,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) AppTheme.colors.primaryButton else AppTheme.colors.cardBg)
                        .border(
                            1.dp,
                            if (isSelected) AppTheme.colors.primaryButton else AppTheme.colors.cardBorder,
                            RoundedCornerShape(50)
                        )
                        .clickable { onStatusSelected(statusOption) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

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
                        .clickable { onConfirmAllPending(pendingIds) }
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

        val refreshState = pagingItems.loadState.refresh

        when {
            refreshState is LoadState.Loading && pagingItems.itemCount == 0 -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = AppTheme.colors.primaryButton,
                        strokeWidth = 3.dp
                    )
                }
            }
            refreshState is LoadState.Error && pagingItems.itemCount == 0 -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NetworkErrorCard(
                        errorMessage = refreshState.error.message,
                        isUk = isUk,
                        onRetry = { pagingItems.retry() },
                        onOpenOffline = onOpenSaved
                    )
                }
            }
            refreshState is LoadState.NotLoading && pagingItems.itemCount == 0 -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconOrdersDoc(
                            modifier = Modifier.size(34.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val isFiltered = selectedStatus != null || searchQuery.isNotBlank()
                        Text(
                            text = when {
                                isFiltered && isUk -> "Замовлень за цим фільтром не знайдено"
                                isFiltered -> "No orders match this filter"
                                isUk -> "Замовлень поки що немає"
                                else -> "No orders yet"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (isFiltered) {
                            OutlinedButton(
                                onClick = {
                                    onStatusSelected(null)
                                    onSearchChange("")
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AppTheme.colors.cardBorder)
                            ) {
                                Text(
                                    text = if (isUk) "Скинути фільтри" else "Reset Filters",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey { it.id }
                    ) { index ->
                        val order = pagingItems[index]
                        if (order != null) {
                            OrderListCard(
                                order = order,
                                isSelected = order.id == selectedOrderId,
                                isSaved = order.id in savedOrderIds,
                                isUk = isUk,
                                onClick = { onSelectOrder(order) },
                                onQuickConfirm = { onQuickConfirm(order.id) },
                                onQuickShip = { onQuickShip(order.id) },
                                onToggleSave = { onToggleSave(order) }
                            )
                        }
                    }

                    when (val appendState = pagingItems.loadState.append) {
                        is LoadState.Loading -> {
                            item(key = "append_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(26.dp),
                                        color = AppTheme.colors.primaryButton,
                                        strokeWidth = 2.5.dp
                                    )
                                }
                            }
                        }
                        is LoadState.Error -> {
                            item(key = "append_error") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(AppTheme.colors.cardBg)
                                        .border(1.dp, Red400.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = appendState.error.message ?: if (isUk) "Не вдалося довантажити" else "Failed to load more",
                                        color = if (AppTheme.colors.isDark) Red400 else Red500,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = { pagingItems.retry() },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isUk) "Повторити" else "Retry",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        is LoadState.NotLoading -> {
                            if (appendState.endOfPaginationReached && pagingItems.itemCount > 0) {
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
                                                text = if (isUk) "Усі замовлення завантажено" else "All orders loaded",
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
                }
            }
        }
    }
}

@Composable
private fun OrderListCard(
    order: OrderItem,
    isSelected: Boolean,
    isSaved: Boolean,
    isUk: Boolean,
    onClick: () -> Unit,
    onQuickConfirm: () -> Unit,
    onQuickShip: () -> Unit,
    onToggleSave: () -> Unit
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

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OrderStatusPill(status = order.status, isUk = isUk)
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSaved) AppTheme.colors.badgeBrandBg else AppTheme.colors.subCardBg)
                            .clickable { onToggleSave() },
                        contentAlignment = Alignment.Center
                    ) {
                        IconBookmark(
                            modifier = Modifier.size(15.dp),
                            tint = if (isSaved) AppTheme.colors.primaryButton else MaterialTheme.colorScheme.onSurfaceVariant,
                            filled = isSaved
                        )
                    }
                }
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
                        ProductThumbnail(
                            imageUrl = firstItem.imageUrl,
                            contentDescription = firstItem.name,
                            size = 38.dp,
                            cornerRadius = 9.dp,
                            backgroundColor = AppTheme.colors.badgeBrandBg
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
                    OrderStatus.CONFIRMED -> {
                        Button(
                            onClick = onQuickShip,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppTheme.colors.primaryButton,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (isUk) "Відправити →" else "Ship →",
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
