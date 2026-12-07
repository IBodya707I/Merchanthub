package com.example.merchant_hub.ui.neworder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.*
import com.example.merchant_hub.ui.auth.components.IconLightning
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.neworder.mvi.NewOrderEffect
import com.example.merchant_hub.ui.neworder.mvi.NewOrderIntent
import com.example.merchant_hub.ui.neworder.mvi.NewOrderState
import com.example.merchant_hub.ui.neworder.mvi.NewOrderViewModel
import com.example.merchant_hub.ui.onboarding.components.IconCoffee
import com.example.merchant_hub.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NewOrderScreen(
    onCancel: () -> Unit,
    onOrderCreated: (String) -> Unit,
    viewModel: NewOrderViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val isWide = windowSizeClass.isWidthAtLeastBreakpoint(840)

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is NewOrderEffect.OrderCreated -> onOrderCreated(effect.orderId)
                is NewOrderEffect.ShowError -> Unit
            }
        }
    }

    val selectedCustomer = remember(uiState.customers, uiState.selectedCustomerId) {
        uiState.customers.firstOrNull { it.id == uiState.selectedCustomerId }
            ?: uiState.customers.firstOrNull()
    }
    val subtotal = uiState.lineItems.sumOf { it.unitPrice * it.quantity }
    val vat = subtotal * 0.20
    val totalCount = uiState.lineItems.sumOf { it.quantity }
    val canSubmit = uiState.lineItems.isNotEmpty() &&
        selectedCustomer != null &&
        !uiState.isSubmitting &&
        (uiState.fulfillment == FulfillmentMethod.SELF_PICKUP || uiState.destination.isNotBlank())

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppTheme.colors.cardBg)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUk) "Скасувати" else "Cancel",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        viewModel.handleIntent(NewOrderIntent.ResetDraft)
                        onCancel()
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )

            Text(
                text = if (isUk) "Нове замовлення" else "New Order",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (isUk) "Очистити" else "Clear",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { viewModel.handleIntent(NewOrderIntent.ClearDraft) }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        HorizontalDivider(color = AppTheme.colors.cardBorder, thickness = 1.dp)

        if (isWide) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 1140.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DraftHeaderRow(isUk = isUk)
                    CustomerSection(
                        uiState = uiState,
                        selectedCustomer = selectedCustomer,
                        isUk = isUk,
                        onIntent = viewModel::handleIntent
                    )
                    ProductsSection(
                        uiState = uiState,
                        isUk = isUk,
                        onIntent = viewModel::handleIntent
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FulfillmentSection(
                        uiState = uiState,
                        isUk = isUk,
                        onIntent = viewModel::handleIntent
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(AppTheme.colors.cardBg)
                            .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isUk) "ПІДСУМОК ЗАМОВЛЕННЯ" else "ORDER SUMMARY",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        OrderSummaryContent(
                            subtotal = subtotal,
                            vat = vat,
                            totalCount = totalCount,
                            isSubmitting = uiState.isSubmitting,
                            canSubmit = canSubmit,
                            errorMessage = uiState.errorMessage,
                            isUk = isUk,
                            onSubmit = { viewModel.handleIntent(NewOrderIntent.SubmitOrder) }
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DraftHeaderRow(isUk = isUk)
                CustomerSection(
                    uiState = uiState,
                    selectedCustomer = selectedCustomer,
                    isUk = isUk,
                    onIntent = viewModel::handleIntent
                )
                ProductsSection(
                    uiState = uiState,
                    isUk = isUk,
                    onIntent = viewModel::handleIntent
                )
                FulfillmentSection(
                    uiState = uiState,
                    isUk = isUk,
                    onIntent = viewModel::handleIntent
                )
            }

            HorizontalDivider(color = AppTheme.colors.cardBorder, thickness = 1.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.cardBg)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                ) {
                    OrderSummaryContent(
                        subtotal = subtotal,
                        vat = vat,
                        totalCount = totalCount,
                        isSubmitting = uiState.isSubmitting,
                        canSubmit = canSubmit,
                        errorMessage = uiState.errorMessage,
                        isUk = isUk,
                        onSubmit = { viewModel.handleIntent(NewOrderIntent.SubmitOrder) }
                    )
                }
            }
        }
    }

    if (uiState.isCreateCustomerDialogVisible) {
        CreateCustomerDialog(
            isUk = isUk,
            isSubmitting = uiState.isCreatingCustomer,
            errorMessage = uiState.createCustomerError,
            onDismiss = { viewModel.handleIntent(NewOrderIntent.DismissCreateCustomerDialog) },
            onConfirm = { fullName, phone, email ->
                viewModel.handleIntent(
                    NewOrderIntent.CreateCustomer(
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
private fun DraftHeaderRow(isUk: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.primaryButton)
            )
            Text(
                text = if (isUk) "Чернетка #ORD-8942" else "Drafting Order #ORD-8942",
                style = AppTheme.typography.codeMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }

        Text(
            text = "LIVE TERMINAL",
            color = AppTheme.colors.badgeSuccessText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(AppTheme.colors.badgeSuccessBg)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun CustomerSection(
    uiState: NewOrderState,
    selectedCustomer: CustomerItem?,
    isUk: Boolean,
    onIntent: (NewOrderIntent) -> Unit
) {
    val filteredCustomers = remember(uiState.customers, uiState.customerQuery) {
        val q = uiState.customerQuery.trim()
        if (q.isEmpty()) {
            uiState.customers
        } else {
            uiState.customers.filter { customer ->
                customer.fullName.contains(q, ignoreCase = true) ||
                    customer.phone.contains(q, ignoreCase = true) ||
                    customer.email.contains(q, ignoreCase = true) ||
                    customer.city.contains(q, ignoreCase = true)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    text = if (isUk) "КЛІЄНТ" else "CUSTOMER",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = if (isUk) "ОБОВ'ЯЗКОВО" else "REQUIRED",
                    color = Red500,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Red100.copy(alpha = if (AppTheme.colors.isDark) 0.18f else 1f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${if (isUk) "Доступно" else "Available"} (${uiState.customers.size})",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppTheme.colors.badgeBrandBg)
                        .clickable { onIntent(NewOrderIntent.OpenCreateCustomerDialog) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconPlus(modifier = Modifier.size(12.dp), tint = AppTheme.colors.badgeBrandText)
                    Text(
                        text = if (isUk) "Новий клієнт" else "New Customer",
                        color = AppTheme.colors.badgeBrandText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (selectedCustomer != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(AppTheme.colors.cardBg)
                    .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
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
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(AppTheme.colors.badgeBrandBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = selectedCustomer.initials,
                                    color = AppTheme.colors.badgeBrandText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = selectedCustomer.fullName,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(selectedCustomer.phone)
                                        if (selectedCustomer.email.isNotBlank()) {
                                            append(" • ")
                                            append(selectedCustomer.email)
                                        }
                                    },
                                    style = AppTheme.typography.codeMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onIntent(NewOrderIntent.ToggleCustomerPicker) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, AppTheme.colors.cardBorder)
                        ) {
                            Text(
                                text = when {
                                    uiState.isCustomerPickerExpanded && isUk -> "Закрити"
                                    uiState.isCustomerPickerExpanded -> "Close"
                                    isUk -> "Пошук"
                                    else -> "Search"
                                },
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppTheme.colors.badgeSuccessBg)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${selectedCustomer.ordersCount} ${if (isUk) "замовлень виконано" else "orders completed"}",
                            color = AppTheme.colors.badgeSuccessText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (selectedCustomer.city.isNotBlank()) selectedCustomer.city else "100% On-Time",
                            style = AppTheme.typography.labelBadge,
                            color = AppTheme.colors.badgeSuccessText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onIntent(NewOrderIntent.ToggleCustomerPicker) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AppTheme.colors.cardBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconSearch(modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (isUk) "Обрати" else "Select",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Button(
                    onClick = { onIntent(NewOrderIntent.OpenCreateCustomerDialog) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.colors.primaryButton,
                        contentColor = Color.White
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconPlus(modifier = Modifier.size(15.dp), tint = Color.White)
                        Text(
                            text = if (isUk) "Створити" else "Create",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = uiState.isCustomerPickerExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppTheme.colors.cardBg)
                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.customerQuery,
                    onValueChange = { onIntent(NewOrderIntent.CustomerQueryChanged(it)) },
                    placeholder = {
                        Text(
                            text = if (isUk) "Швидкий пошук клієнта (ім'я, телефон, email)..." else "Quick search customer (name, phone, email)...",
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        IconSearch(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppTheme.colors.primaryButton,
                        unfocusedBorderColor = AppTheme.colors.cardBorder,
                        focusedContainerColor = AppTheme.colors.subCardBg,
                        unfocusedContainerColor = AppTheme.colors.subCardBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (filteredCustomers.isEmpty()) {
                    Text(
                        text = if (isUk) "Клієнтів не знайдено" else "No matching customers",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredCustomers.forEach { customer ->
                            val isSelected = customer.id == selectedCustomer?.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) AppTheme.colors.badgeBrandBg else AppTheme.colors.subCardBg
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else AppTheme.colors.cardBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onIntent(NewOrderIntent.SelectCustomer(customer.id)) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(AppTheme.colors.cardBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = customer.initials,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = customer.fullName,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append(customer.phone)
                                            if (customer.city.isNotBlank()) {
                                                append(" • ")
                                                append(customer.city)
                                            }
                                        },
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Text(
                                        text = if (isUk) "Обрано" else "Selected",
                                        color = AppTheme.colors.badgeBrandText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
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

@Composable
private fun ProductsSection(
    uiState: NewOrderState,
    isUk: Boolean,
    onIntent: (NewOrderIntent) -> Unit
) {
    val lineItems = uiState.lineItems
    val filteredCatalog = remember(uiState.catalog, uiState.productQuery) {
        val q = uiState.productQuery.trim()
        if (q.isEmpty()) {
            uiState.catalog
        } else {
            uiState.catalog.filter { product ->
                product.name.contains(q, ignoreCase = true) ||
                    product.sku.contains(q, ignoreCase = true)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUk) "ПОЗИЦІЇ ЗАМОВЛЕННЯ (${lineItems.size})" else "ORDER LINE ITEMS (${lineItems.size})",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onIntent(NewOrderIntent.ToggleProductPicker) }
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                IconSearch(modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (isUk) "Каталог (${uiState.catalog.size})" else "Catalog (${uiState.catalog.size})",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (lineItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppTheme.colors.cardBg)
                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(16.dp))
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isUk) "Додайте товари з каталогу нижче" else "Add products from the catalog below",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        }

        lineItems.forEachIndexed { index, item ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(AppTheme.colors.cardBg)
                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProductThumbnail(
                                    imageUrl = item.imageUrl,
                                    contentDescription = item.name,
                                    size = 44.dp,
                                    cornerRadius = 12.dp,
                                    backgroundColor = AppTheme.colors.subCardBg
                                ) {
                                    IconCoffee(modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                                Column {
                                Text(
                                    text = item.name,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${item.sku} • ${item.variant}",
                                    color = Emerald500,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { onIntent(NewOrderIntent.RemoveLineItem(index)) },
                            contentAlignment = Alignment.Center
                        ) {
                            IconTrash(modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatUah(item.unitPrice),
                            style = AppTheme.typography.codeMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(AppTheme.colors.subCardBg)
                                .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "−",
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onIntent(NewOrderIntent.UpdateQuantity(index, -1)) }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                            Text(
                                text = item.quantity.toString(),
                                style = AppTheme.typography.codeMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "+",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onIntent(NewOrderIntent.UpdateQuantity(index, 1)) }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppTheme.colors.subCardBg)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isUk) "Розрахунок" else "Subtotal breakdown",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${formatUah(item.unitPrice)} × ${item.quantity} = ${formatUah(item.unitPrice * item.quantity)}",
                            style = AppTheme.typography.codeMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { onIntent(NewOrderIntent.ToggleProductPicker) },
            enabled = uiState.catalog.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.isProductPickerExpanded) {
                    Text(
                        text = if (isUk) "Приховати пошук товарів" else "Hide Product Search",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    IconPlus(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (isUk) "Знайти та додати товар" else "Search & Add Product",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        AnimatedVisibility(visible = uiState.isProductPickerExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppTheme.colors.cardBg)
                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.productQuery,
                    onValueChange = { onIntent(NewOrderIntent.ProductQueryChanged(it)) },
                    placeholder = {
                        Text(
                            text = if (isUk) "Швидкий пошук товару (назва або SKU)..." else "Quick search product (name or SKU)...",
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        IconSearch(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppTheme.colors.primaryButton,
                        unfocusedBorderColor = AppTheme.colors.cardBorder,
                        focusedContainerColor = AppTheme.colors.subCardBg,
                        unfocusedContainerColor = AppTheme.colors.subCardBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (filteredCatalog.isEmpty()) {
                    Text(
                        text = if (isUk) "Товарів за цим запитом не знайдено" else "No matching products",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredCatalog.forEach { product ->
                            val inCartQty = lineItems.firstOrNull { it.productId == product.id }?.quantity ?: 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AppTheme.colors.subCardBg)
                                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(12.dp))
                                    .clickable { onIntent(NewOrderIntent.AddCatalogProduct(product.id)) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProductThumbnail(
                                    imageUrl = product.imageUrl,
                                    contentDescription = product.name,
                                    size = 38.dp,
                                    cornerRadius = 10.dp,
                                    backgroundColor = AppTheme.colors.cardBg,
                                    borderColor = AppTheme.colors.cardBorder
                                ) {
                                    IconCoffee(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.name,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${product.sku} • In Stock (${product.stockCount})",
                                        color = Emerald500,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (inCartQty > 0) {
                                    Text(
                                        text = if (isUk) "${inCartQty} шт." else "${inCartQty}x",
                                        color = AppTheme.colors.badgeBrandText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AppTheme.colors.badgeBrandBg)
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }

                                Text(
                                    text = formatUah(product.unitPrice),
                                    style = AppTheme.typography.codeMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(AppTheme.colors.primaryButton),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconPlus(modifier = Modifier.size(14.dp), tint = Color.White)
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
private fun FulfillmentSection(
    uiState: NewOrderState,
    isUk: Boolean,
    onIntent: (NewOrderIntent) -> Unit
) {
    val fulfillment = uiState.fulfillment

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (isUk) "СПОСІБ ДОСТАВКИ" else "FULFILLMENT METHOD",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FulfillmentOptionCard(
                label = "Nova Poshta",
                isSelected = fulfillment == FulfillmentMethod.NOVA_POSHTA,
                onClick = { onIntent(NewOrderIntent.FulfillmentChanged(FulfillmentMethod.NOVA_POSHTA)) },
                modifier = Modifier.weight(1f)
            )
            FulfillmentOptionCard(
                label = if (isUk) "Кур'єр" else "Courier",
                isSelected = fulfillment == FulfillmentMethod.COURIER,
                onClick = { onIntent(NewOrderIntent.FulfillmentChanged(FulfillmentMethod.COURIER)) },
                modifier = Modifier.weight(1f)
            )
            FulfillmentOptionCard(
                label = if (isUk) "Самовивіз" else "Self-Pickup",
                isSelected = fulfillment == FulfillmentMethod.SELF_PICKUP,
                onClick = { onIntent(NewOrderIntent.FulfillmentChanged(FulfillmentMethod.SELF_PICKUP)) },
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(AppTheme.colors.cardBg)
                .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (fulfillment == FulfillmentMethod.SELF_PICKUP) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppTheme.colors.badgeSuccessBg)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isUk) "Самовивіз із магазину" else "Store Self-Pickup",
                            color = AppTheme.colors.badgeSuccessText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isUk) {
                                "Адреса доставки не потрібна — покупець забере замовлення самостійно."
                            } else {
                                "No delivery address needed — customer will pick up the order at the store."
                            },
                            color = AppTheme.colors.badgeSuccessText.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Text(
                        text = if (fulfillment == FulfillmentMethod.COURIER) {
                            if (isUk) "Адреса для кур'єра" else "Courier Delivery Address"
                        } else {
                            if (isUk) "Адреса / Відділення Нової Пошти" else "Nova Poshta Branch / Address"
                        },
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = uiState.destination,
                        onValueChange = { onIntent(NewOrderIntent.DestinationChanged(it)) },
                        placeholder = {
                            Text(
                                text = if (isUk) "Вкажіть відділення або вулицю..." else "Enter branch or street address...",
                                fontSize = 12.sp
                            )
                        },
                        isError = uiState.destination.isBlank(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = uiState.notes,
                    onValueChange = { onIntent(NewOrderIntent.NotesChanged(it)) },
                    placeholder = {
                        Text(
                            text = if (isUk) "Внутрішні нотатки (напр. зателефонувати перед пакуванням)" else "Internal merchant notes...",
                            fontSize = 12.sp
                        )
                    },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun OrderSummaryContent(
    subtotal: Double,
    vat: Double,
    totalCount: Int,
    isSubmitting: Boolean,
    canSubmit: Boolean,
    errorMessage: String?,
    isUk: Boolean,
    onSubmit: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Subtotal: ${formatUah(subtotal)} • VAT (20%): ${formatUah(vat)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
            Text(
                text = if (isUk) "Доставка: ₴ 0" else "Delivery: Free",
                color = Emerald500,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUk) "До сплати ($totalCount шт.)" else "Total Payable ($totalCount items)",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatUah(subtotal),
                style = AppTheme.typography.codeLarge,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (!errorMessage.isNullOrBlank()) {
            val friendly = formatUiError(errorMessage, isUk)
            Text(
                text = "${friendly.title}: ${friendly.description}",
                color = Red500,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Button(
            onClick = onSubmit,
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.colors.primaryButton,
                contentColor = Color.White
            )
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconLightning(modifier = Modifier.size(16.dp), tint = Amber400)
                    Text(
                        text = if (isUk) "Створити замовлення →" else "Create Order →",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FulfillmentOptionCard(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) AppTheme.colors.primaryButton else AppTheme.colors.cardBg)
            .border(
                1.dp,
                if (isSelected) AppTheme.colors.primaryButton else AppTheme.colors.cardBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}
