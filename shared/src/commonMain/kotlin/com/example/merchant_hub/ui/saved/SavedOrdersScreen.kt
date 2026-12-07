package com.example.merchant_hub.ui.saved

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.ui.common.IconBookmark
import com.example.merchant_hub.ui.common.formatUiError
import com.example.merchant_hub.ui.common.formatUah
import com.example.merchant_hub.ui.dashboard.OrderStatusPill
import com.example.merchant_hub.ui.orders.OrderDetailsPane
import com.example.merchant_hub.ui.saved.mvi.SavedOrdersEffect
import com.example.merchant_hub.ui.saved.mvi.SavedOrdersIntent
import com.example.merchant_hub.ui.saved.mvi.SavedOrdersViewModel
import com.example.merchant_hub.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun SavedOrdersScreen(
    onDetailFullScreenChanged: (Boolean) -> Unit = {},
    viewModel: SavedOrdersViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val coroutineScope = rememberCoroutineScope()
    val navigator = rememberListDetailPaneScaffoldNavigator<String>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val orders = state.orders
    val selectedOrder = orders.firstOrNull { it.id == state.selectedOrderId } ?: orders.firstOrNull()

    val isSinglePane = navigator.scaffoldDirective.maxHorizontalPartitions == 1
    val isDetailVisibleOnly = isSinglePane && navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded

    LaunchedEffect(isSinglePane) {
        if (!isSinglePane && navigator.canNavigateBack()) {
            navigator.navigateBack()
        }
    }

    LaunchedEffect(isDetailVisibleOnly) {
        onDetailFullScreenChanged(isDetailVisibleOnly)
    }

    LaunchedEffect(viewModel, isUk) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is SavedOrdersEffect.ShowError -> {
                    val info = formatUiError(effect.message, isUk)
                    snackbarHostState.showSnackbar("${info.title}: ${info.description}")
                }
                SavedOrdersEffect.ShowStatusUpdated -> {
                    snackbarHostState.showSnackbar(
                        if (isUk) "Статус замовлення оновлено та збережено" else "Order status updated and synced"
                    )
                }
            }
        }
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
                    SavedOrdersListPane(
                        orders = orders,
                        isLoading = state.isLoading,
                        selectedOrderId = if (!isSinglePane) selectedOrder?.id else null,
                        isUk = isUk,
                        onSelectOrder = { order ->
                            viewModel.handleIntent(SavedOrdersIntent.SelectOrder(order.id))
                            if (isSinglePane) {
                                coroutineScope.launch {
                                    navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, order.id)
                                }
                            }
                        },
                        onQuickConfirm = { orderId ->
                            viewModel.handleIntent(SavedOrdersIntent.UpdateOrderStatus(orderId, OrderStatus.CONFIRMED))
                        },
                        onQuickShip = { orderId ->
                            viewModel.handleIntent(SavedOrdersIntent.UpdateOrderStatus(orderId, OrderStatus.SHIPPED))
                        },
                        onRemoveOrder = { orderId ->
                            viewModel.handleIntent(SavedOrdersIntent.RemoveOrder(orderId))
                        }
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
                        showActions = true,
                        onBack = {
                            coroutineScope.launch {
                                navigator.navigateBack()
                            }
                        },
                        onConfirmOrder = { orderId ->
                            viewModel.handleIntent(SavedOrdersIntent.UpdateOrderStatus(orderId, OrderStatus.CONFIRMED))
                        },
                        onCancelOrder = { orderId ->
                            viewModel.handleIntent(SavedOrdersIntent.UpdateOrderStatus(orderId, OrderStatus.CANCELLED))
                        },
                        onShipOrder = { orderId ->
                            viewModel.handleIntent(SavedOrdersIntent.UpdateOrderStatus(orderId, OrderStatus.SHIPPED))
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
private fun SavedOrdersListPane(
    orders: List<OrderItem>,
    isLoading: Boolean,
    selectedOrderId: String?,
    isUk: Boolean,
    onSelectOrder: (OrderItem) -> Unit,
    onQuickConfirm: (String) -> Unit,
    onQuickShip: (String) -> Unit,
    onRemoveOrder: (String) -> Unit
) {
    val totalItemsCount = orders.sumOf { it.items.sumOf { item -> item.quantity } }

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
                    text = if (isUk) "Закріплені" else "Pinned",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = orders.size.toString(),
                    color = AppTheme.colors.badgeBrandText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppTheme.colors.badgeBrandBg)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }

            Text(
                text = if (isUk) "Room SQLite • Офлайн" else "Room SQLite • Offline",
                color = AppTheme.colors.badgeSuccessText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AppTheme.colors.badgeSuccessBg)
                    .border(1.dp, AppTheme.colors.badgeSuccessBorder, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        if (orders.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppTheme.colors.cardBg)
                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUk) "У локальній базі: ${orders.size} зам." else "Stored locally: ${orders.size} orders",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isUk) "Товарів: $totalItemsCount шт." else "Items: $totalItemsCount pcs",
                    style = AppTheme.typography.codeMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        when {
            isLoading -> {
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
            orders.isEmpty() -> {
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
                        IconBookmark(
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            filled = false
                        )
                        Text(
                            text = if (isUk) "Поки що немає закріплених замовлень" else "No pinned orders yet",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isUk) "Натисніть іконку закладки на будь-якому замовленні у вкладці «Замовлення», щоб зберегти його офлайн." else "Tap the bookmark icon on any order in the Orders tab to save it offline.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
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
                    items(items = orders, key = { it.id }) { order ->
                        SavedOrderCard(
                            order = order,
                            isSelected = order.id == selectedOrderId,
                            isUk = isUk,
                            onClick = { onSelectOrder(order) },
                            onQuickConfirm = { onQuickConfirm(order.id) },
                            onQuickShip = { onQuickShip(order.id) },
                            onRemove = { onRemoveOrder(order.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedOrderCard(
    order: OrderItem,
    isSelected: Boolean,
    isUk: Boolean,
    onClick: () -> Unit,
    onQuickConfirm: () -> Unit,
    onQuickShip: () -> Unit,
    onRemove: () -> Unit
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
                            .background(AppTheme.colors.badgeBrandBg)
                            .clickable { onRemove() },
                        contentAlignment = Alignment.Center
                    ) {
                        IconBookmark(
                            modifier = Modifier.size(15.dp),
                            tint = AppTheme.colors.primaryButton,
                            filled = true
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.customerName,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "${order.items.size} ${if (isUk) "поз." else "items"}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "${order.deliveryProvider} • ${order.deliveryBranch} • ${order.deliveryAddress}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 1
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatUah(order.totalAmount),
                    style = AppTheme.typography.codeMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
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
