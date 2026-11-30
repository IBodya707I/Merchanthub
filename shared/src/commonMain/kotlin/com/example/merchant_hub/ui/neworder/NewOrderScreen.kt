package com.example.merchant_hub.ui.neworder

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.*
import com.example.merchant_hub.domain.repository.MerchantRepository
import com.example.merchant_hub.ui.auth.components.IconLightning
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.onboarding.components.IconCoffee
import com.example.merchant_hub.ui.theme.*
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun NewOrderScreen(
    onCancel: () -> Unit,
    onOrderCreated: (String) -> Unit,
    repository: MerchantRepository = koinInject(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val coroutineScope = rememberCoroutineScope()

    var catalog by remember { mutableStateOf<List<CatalogProduct>>(emptyList()) }
    var customers by remember { mutableStateOf<List<CustomerItem>>(emptyList()) }
    var selectedCustomerIndex by remember { mutableStateOf(0) }
    var lineItems by remember { mutableStateOf<List<OrderLineItem>>(emptyList()) }
    var fulfillment by remember { mutableStateOf(FulfillmentMethod.NOVA_POSHTA) }
    var destination by remember { mutableStateOf("Відділення #42, вул. Січових Стрільців, 14") }
    var notes by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        repository.getCustomersPage(page = 1, size = 20).onSuccess { customers = it.items }
        repository.getCatalogProducts().onSuccess { products ->
            catalog = products
            if (lineItems.isEmpty() && products.isNotEmpty()) {
                val first = products.first()
                lineItems = listOf(
                    OrderLineItem(
                        productId = first.id,
                        sku = first.sku,
                        name = first.name,
                        variant = "In Stock (${first.stockCount})",
                        quantity = 1,
                        unitPrice = first.unitPrice
                    )
                )
            }
        }
    }

    val selectedCustomer = customers.getOrNull(selectedCustomerIndex)
    val subtotal = lineItems.sumOf { it.unitPrice * it.quantity }
    val vat = subtotal * 0.20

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
                    .clickable { onCancel() }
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
                    .clickable {
                        lineItems = emptyList()
                        notes = ""
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        HorizontalDivider(color = AppTheme.colors.cardBorder, thickness = 1.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                    Text(
                        text = "${if (isUk) "Нещодавні" else "Recent"} (${customers.size})",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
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
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = selectedCustomer.phone,
                                            style = AppTheme.typography.codeMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (customers.isNotEmpty()) {
                                            selectedCustomerIndex = (selectedCustomerIndex + 1) % customers.size
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    border = BorderStroke(1.dp, AppTheme.colors.cardBorder)
                                ) {
                                    Text(
                                        text = if (isUk) "Змінити" else "Change",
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
                                    text = "100% On-Time",
                                    style = AppTheme.typography.labelBadge,
                                    color = AppTheme.colors.badgeSuccessText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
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
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        IconQrScan(modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Scan SKU",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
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
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(AppTheme.colors.subCardBg),
                                        contentAlignment = Alignment.Center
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
                                        .clickable {
                                            lineItems = lineItems.toMutableList().apply { removeAt(index) }
                                        },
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
                                            .clickable {
                                                if (item.quantity > 1) {
                                                    lineItems = lineItems.toMutableList().apply {
                                                        this[index] = item.copy(quantity = item.quantity - 1)
                                                    }
                                                }
                                            }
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
                                            .clickable {
                                                lineItems = lineItems.toMutableList().apply {
                                                    this[index] = item.copy(quantity = item.quantity + 1)
                                                }
                                            }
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
                    onClick = {
                        if (catalog.isNotEmpty()) {
                            val nextProduct = catalog[lineItems.size % catalog.size]
                            lineItems = lineItems + OrderLineItem(
                                productId = nextProduct.id,
                                sku = nextProduct.sku,
                                name = nextProduct.name,
                                variant = "In Stock (${nextProduct.stockCount})",
                                quantity = 1,
                                unitPrice = nextProduct.unitPrice
                            )
                        }
                    },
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
                        IconPlus(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (isUk) "Додати товар з каталогу" else "Add Product from Catalog",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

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
                        onClick = { fulfillment = FulfillmentMethod.NOVA_POSHTA },
                        modifier = Modifier.weight(1f)
                    )
                    FulfillmentOptionCard(
                        label = if (isUk) "Кур'єр" else "Courier",
                        isSelected = fulfillment == FulfillmentMethod.COURIER,
                        onClick = { fulfillment = FulfillmentMethod.COURIER },
                        modifier = Modifier.weight(1f)
                    )
                    FulfillmentOptionCard(
                        label = if (isUk) "Самовивіз" else "Self-Pickup",
                        isSelected = fulfillment == FulfillmentMethod.SELF_PICKUP,
                        onClick = { fulfillment = FulfillmentMethod.SELF_PICKUP },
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
                        Text(
                            text = if (isUk) "Адреса / Відділення доставки" else "Delivery Destination",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = destination,
                            onValueChange = { destination = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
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
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                        text = if (isUk) "До сплати (${lineItems.sumOf { it.quantity }} шт.)" else "Total Payable (${lineItems.sumOf { it.quantity }} items)",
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

                Button(
                    onClick = {
                        val customer = selectedCustomer ?: return@Button
                        if (lineItems.isEmpty() || isSubmitting) return@Button
                        isSubmitting = true
                        coroutineScope.launch {
                            repository.createOrder(
                                customer = customer,
                                items = lineItems,
                                fulfillment = fulfillment,
                                destination = destination,
                                notes = notes
                            ).onSuccess { created ->
                                isSubmitting = false
                                onOrderCreated(created.id)
                            }.onFailure {
                                isSubmitting = false
                            }
                        }
                    },
                    enabled = lineItems.isNotEmpty() && selectedCustomer != null && !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.colors.primaryButton,
                        contentColor = Color.White
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconLightning(modifier = Modifier.size(16.dp), tint = Amber400)
                        Text(
                            text = if (isUk) "Створити замовлення →" else "Create Order (POST /api/orders) →",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
