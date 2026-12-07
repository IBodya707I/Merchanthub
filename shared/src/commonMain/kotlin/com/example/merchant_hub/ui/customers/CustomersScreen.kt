package com.example.merchant_hub.ui.customers

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.CustomerTier
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.customers.mvi.CustomersEffect
import com.example.merchant_hub.ui.customers.mvi.CustomersIntent
import com.example.merchant_hub.ui.customers.mvi.CustomersViewModel
import com.example.merchant_hub.ui.onboarding.components.IconMail
import com.example.merchant_hub.ui.onboarding.components.IconPhone
import com.example.merchant_hub.ui.onboarding.components.IconTrendingUp
import com.example.merchant_hub.ui.onboarding.components.IconUser
import com.example.merchant_hub.ui.onboarding.components.PulsingStatusDot
import com.example.merchant_hub.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CustomersScreen(
    viewModel: CustomersViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val isWide = windowSizeClass.isWidthAtLeastBreakpoint(780)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, isUk) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                CustomersEffect.CustomerCreated -> {
                    snackbarHostState.showSnackbar(
                        if (isUk) "Клієнта створено" else "Customer created"
                    )
                }
                is CustomersEffect.ShowError -> {
                    val info = formatUiError(effect.message, isUk)
                    snackbarHostState.showSnackbar("${info.title}: ${info.description}")
                }
            }
        }
    }

    val customers = uiState.customers
    val totalCustomersCount = uiState.totalCustomersCount
    val activeBuyersCount = uiState.activeBuyersCount
    val avgLtv = uiState.avgLtv
    val searchQuery = uiState.searchQuery
    val selectedTier = uiState.selectedTier

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isWide) 2 else 1),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (isWide) 24.dp else 16.dp,
                end = if (isWide) 24.dp else 16.dp,
                top = 14.dp,
                bottom = 84.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isUk) "Клієнти" else "Customers",
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "($totalCustomersCount)",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AppTheme.colors.cardBg)
                                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                IconFilter(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AppTheme.colors.cardBg)
                                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                IconDownload(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(AppTheme.colors.cardBg)
                                .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isUk) "Активні покупці" else "Active Buyers",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AppTheme.colors.badgeBrandBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        IconUser(modifier = Modifier.size(14.dp), tint = AppTheme.colors.badgeBrandText)
                                    }
                                }
                                Text(
                                    text = activeBuyersCount.toString(),
                                    style = AppTheme.typography.codeLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isUk) "• Із замовленнями" else "• With orders",
                                    color = Emerald500,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(AppTheme.colors.cardBg)
                                .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isUk) "Середній LTV" else "Avg Lifetime Value",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AppTheme.colors.badgeTealBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        IconTrendingUp(modifier = Modifier.size(14.dp), tint = AppTheme.colors.badgeTealText)
                                    }
                                }
                                Text(
                                    text = formatUah(avgLtv, showDecimals = false),
                                    style = AppTheme.typography.codeLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isUk) "За останні 365 днів" else "Calculated across 365d",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.handleIntent(CustomersIntent.SearchQueryChanged(it)) },
                        placeholder = {
                            Text(
                                text = if (isUk) "Пошук за ім'ям, email, телефоном..." else "Search by name, email, phone...",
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
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPill(
                            label = if (isUk) "Всі ($totalCustomersCount)" else "All ($totalCustomersCount)",
                            isSelected = selectedTier == null,
                            onClick = { viewModel.handleIntent(CustomersIntent.TierSelected(null)) }
                        )
                        FilterPill(
                            label = "VIP",
                            isSelected = selectedTier == CustomerTier.VIP,
                            onClick = { viewModel.handleIntent(CustomersIntent.TierSelected(CustomerTier.VIP)) }
                        )
                        FilterPill(
                            label = if (isUk) "Постійні" else "Regular",
                            isSelected = selectedTier == CustomerTier.REGULAR,
                            onClick = { viewModel.handleIntent(CustomersIntent.TierSelected(CustomerTier.REGULAR)) }
                        )
                        FilterPill(
                            label = if (isUk) "Нові" else "New",
                            isSelected = selectedTier == CustomerTier.NEW,
                            onClick = { viewModel.handleIntent(CustomersIntent.TierSelected(CustomerTier.NEW)) }
                        )
                    }
                }
            }

            val errorMsg = uiState.errorMessage
            if (customers.isEmpty() && !uiState.isLoading && !errorMsg.isNullOrBlank()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    NetworkErrorCard(
                        errorMessage = errorMsg,
                        isUk = isUk,
                        onRetry = { viewModel.handleIntent(CustomersIntent.Refresh) }
                    )
                }
            } else {
                items(items = customers, key = { it.id }) { customer ->
                    CustomerCard(customer = customer, isUk = isUk)
                }
            }
        }

        FloatingActionButton(
            onClick = { viewModel.handleIntent(CustomersIntent.OpenCreateDialog) },
            containerColor = AppTheme.colors.primaryButton,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
        ) {
            IconPlus(modifier = Modifier.size(22.dp), tint = Color.White)
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (uiState.isCreateDialogVisible) {
        CreateCustomerDialog(
            isUk = isUk,
            isSubmitting = uiState.isCreatingCustomer,
            errorMessage = uiState.createErrorMessage,
            onDismiss = { viewModel.handleIntent(CustomersIntent.DismissCreateDialog) },
            onConfirm = { fullName, phone, email ->
                viewModel.handleIntent(
                    CustomersIntent.CreateCustomer(
                        fullName = fullName,
                        phone = phone,
                        email = email
                    )
                )
            }
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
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
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

@Composable
private fun CustomerCard(
    customer: CustomerItem,
    isUk: Boolean
) {
    val rateLabel = when {
        customer.repeatRatePercent >= 80 -> if (isUk) "Високий" else "High"
        customer.repeatRatePercent >= 50 -> if (isUk) "Середній" else "Medium"
        customer.repeatRatePercent > 0 -> if (isUk) "Початковий" else "Starter"
        else -> if (isUk) "Новий" else "New"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppTheme.colors.cardBg)
            .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = customer.initials,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = customer.fullName,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (customer.ordersCount > 0) {
                                PulsingStatusDot()
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Emerald500)
                                )
                            }
                            Text(
                                text = "${if (isUk) "Активний" else "Active"} • ${customer.city}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                TierBadge(tier = customer.tier, isUk = isUk)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppTheme.colors.subCardBg)
                    .border(1.dp, AppTheme.colors.subCardBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconPhone(modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (isUk) "Телефон" else "Phone",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = customer.phone.ifBlank { "—" },
                            style = AppTheme.typography.codeMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconMail(modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "Email",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = customer.email.ifBlank { "—" },
                            style = AppTheme.typography.codeMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.colors.subCardBg)
                        .border(1.dp, AppTheme.colors.subCardBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = if (isUk) "Усього замовлень" else "Total Orders",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${customer.ordersCount} ${if (isUk) "зам." else "orders"}",
                            style = AppTheme.typography.codeMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (isUk) "Сер. чек" else "Avg check"} ${formatUah(customer.avgCheck, showDecimals = false)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.colors.badgeSuccessBg)
                        .border(1.dp, AppTheme.colors.badgeSuccessBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = if (isUk) "Пожиттєва цінність (LTV)" else "Lifetime Value (LTV)",
                            color = AppTheme.colors.badgeSuccessText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = formatUah(customer.ltv, showDecimals = false),
                            style = AppTheme.typography.codeMedium,
                            color = AppTheme.colors.badgeSuccessText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "${if (isUk) "з" else "since"} ${customer.joinedDate}",
                            color = AppTheme.colors.badgeSuccessText.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppTheme.colors.subCardBg)
                    .border(1.dp, AppTheme.colors.subCardBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUk) "Повторні замовлення" else "Repeat Orders",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${customer.repeatRatePercent}% $rateLabel",
                            color = if (customer.repeatRatePercent > 0) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AppTheme.colors.trackNeutral)
                    ) {
                        val fraction = (customer.repeatRatePercent / 100f).coerceIn(0f, 1f)
                        if (fraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(Emerald500)
                            )
                        }
                    }
                }
            }

            val lastNumber = customer.lastOrderNumber
            if (lastNumber != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.colors.subCardBg)
                        .border(1.dp, AppTheme.colors.subCardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "${if (isUk) "Останнє замовлення" else "Last order"}${customer.lastOrderAgo?.let { " • $it" } ?: ""}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = lastNumber,
                            style = AppTheme.typography.codeMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatUah(customer.lastOrderAmount ?: 0.0),
                            style = AppTheme.typography.codeMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        LastOrderMiniBadge(status = customer.lastOrderStatus, isUk = isUk)
                    }
                }
            }
        }
    }
}

@Composable
private fun LastOrderMiniBadge(status: OrderStatus?, isUk: Boolean) {
    val (bg, border, textColor, label) = when (status) {
        OrderStatus.CONFIRMED -> listOf(
            AppTheme.colors.badgeSuccessBg,
            AppTheme.colors.badgeSuccessBorder,
            AppTheme.colors.badgeSuccessText,
            if (isUk) "ПІДТВЕРДЖЕНО" else "CONFIRMED"
        )
        OrderStatus.SHIPPED -> listOf(
            AppTheme.colors.badgeBrandBg,
            AppTheme.colors.badgeBrandBorder,
            AppTheme.colors.badgeBrandText,
            if (isUk) "ВІДПРАВЛЕНО" else "SHIPPED"
        )
        OrderStatus.CANCELLED -> listOf(
            Red100.copy(alpha = if (AppTheme.colors.isDark) 0.16f else 1f),
            Red400.copy(alpha = 0.45f),
            if (AppTheme.colors.isDark) Red400 else Red500,
            if (isUk) "СКАСОВАНО" else "CANCELLED"
        )
        OrderStatus.PENDING, null -> listOf(
            AppTheme.colors.badgeWarningBg,
            AppTheme.colors.badgeWarningBorder,
            AppTheme.colors.badgeWarningText,
            if (isUk) "В ОБРОБЦІ" else "PENDING"
        )
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg as Color)
            .border(1.dp, border as Color, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label as String,
            color = textColor as Color,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun TierBadge(tier: CustomerTier, isUk: Boolean) {
    if (tier == CustomerTier.VIP) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))
                    )
                )
                .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("★", color = Color(0xFF451A03), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isUk) "VIP Рівень" else "VIP Tier",
                color = Color(0xFF451A03),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        return
    }

    val (bg, text, label) = when (tier) {
        CustomerTier.REGULAR -> Triple(AppTheme.colors.badgeBrandBg, AppTheme.colors.badgeBrandText, if (isUk) "Постійний" else "Regular")
        CustomerTier.NEW -> Triple(AppTheme.colors.badgeSuccessBg, AppTheme.colors.badgeSuccessText, if (isUk) "Новий покупець" else "New Buyer")
        CustomerTier.VIP -> Triple(Amber100, Color(0xFF451A03), "VIP")
    }
    Text(
        text = label,
        color = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    )
}
