package com.example.merchant_hub.ui.orders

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.ui.auth.components.IconArrowBack
import com.example.merchant_hub.ui.auth.components.IconLock
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.dashboard.OrderStatusPill
import com.example.merchant_hub.ui.onboarding.components.IconHeadphones
import com.example.merchant_hub.ui.onboarding.components.IconPhone
import com.example.merchant_hub.ui.onboarding.components.IconPrinter
import com.example.merchant_hub.ui.theme.*

@Composable
fun OrderDetailsPane(
    order: OrderItem?,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onConfirmOrder: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onShipOrder: (String) -> Unit = {},
    showActions: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA

    if (order == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconOrdersDoc(modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = if (isUk) "Оберіть замовлення зі списку" else "Select an order from the list",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppTheme.colors.cardBg)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showBackButton) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        IconArrowBack(modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
                Column {
                    Text(
                        text = if (isUk) "Деталі замовлення" else "Order Details",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = order.orderNumber,
                        style = AppTheme.typography.codeMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AppTheme.colors.subCardBg)
                        .border(1.dp, AppTheme.colors.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconPrinter(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AppTheme.colors.primaryButton),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = order.customerInitials,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        HorizontalDivider(color = AppTheme.colors.cardBorder, thickness = 1.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StatusBannerCard(order = order, isUk = isUk)
            CustomerDeliveryCard(order = order, isUk = isUk)
            OrderItemsCard(order = order, isUk = isUk)
            FinancialSummaryCard(order = order, isUk = isUk)
        }

        if (showActions) {
            HorizontalDivider(color = AppTheme.colors.cardBorder, thickness = 1.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.cardBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (order.status == OrderStatus.PENDING) {
                    Button(
                        onClick = { onConfirmOrder(order.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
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
                            IconCheckCircle(modifier = Modifier.size(17.dp), tint = Color.White)
                            Text(
                                text = if (isUk) "Підтвердити і зарезервувати" else "Confirm Order & Reserve Stock",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (order.status == OrderStatus.CONFIRMED) {
                    Button(
                        onClick = { onShipOrder(order.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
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
                            IconCheckCircle(modifier = Modifier.size(17.dp), tint = Color.White)
                            Text(
                                text = if (isUk) "Позначити як відправлено" else "Mark as Shipped",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (order.status != OrderStatus.CANCELLED) {
                        OutlinedButton(
                            onClick = { onCancelOrder(order.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Red400.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (isUk) "Скасувати" else "Cancel Order",
                                color = if (AppTheme.colors.isDark) Red400 else Red500,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AppTheme.colors.cardBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconPrinter(modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = if (isUk) "Етикетка ТТН" else "Label",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBannerCard(order: OrderItem, isUk: Boolean) {
    val bg = when (order.status) {
        OrderStatus.PENDING -> AppTheme.colors.badgeWarningBg
        OrderStatus.CONFIRMED -> AppTheme.colors.badgeSuccessBg
        OrderStatus.SHIPPED -> AppTheme.colors.badgeBrandBg
        OrderStatus.CANCELLED -> Red100.copy(alpha = if (AppTheme.colors.isDark) 0.16f else 1f)
    }
    val border = when (order.status) {
        OrderStatus.PENDING -> AppTheme.colors.badgeWarningBorder
        OrderStatus.CONFIRMED -> AppTheme.colors.badgeSuccessBorder
        OrderStatus.SHIPPED -> AppTheme.colors.badgeBrandBorder
        OrderStatus.CANCELLED -> Red400.copy(alpha = 0.45f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OrderStatusPill(status = order.status, isUk = isUk)
                Text(
                    text = order.timeAgo,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            Text(
                text = when (order.status) {
                    OrderStatus.PENDING -> if (isUk) "Очікує підтвердження менеджера для резерву товару та створення ТТН." else "Awaiting merchant confirmation to reserve stock and generate courier label."
                    OrderStatus.CONFIRMED -> if (isUk) "Замовлення підтверджено, товар зарезервовано на складі." else "Order confirmed and stock reserved at warehouse."
                    OrderStatus.SHIPPED -> if (isUk) "Посилку передано перевізнику. ТТН: ${order.trackingNumber ?: "—"}" else "Parcel handed to carrier. Tracking: ${order.trackingNumber ?: "—"}"
                    OrderStatus.CANCELLED -> order.cancelReason ?: if (isUk) "Замовлення скасовано." else "Order cancelled."
                },
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Text(
                text = "Merchant Hub • Live Terminal",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun CustomerDeliveryCard(order: OrderItem, isUk: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppTheme.colors.cardBg)
            .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = order.customerInitials,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = order.customerName,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (order.isVip) {
                                Text(
                                    text = "★ VIP",
                                    color = Color(0xFF92400E),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Amber100)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = order.customerPhone,
                            style = AppTheme.typography.codeMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.badgeBrandBg),
                        contentAlignment = Alignment.Center
                    ) {
                        IconPhone(modifier = Modifier.size(16.dp), tint = AppTheme.colors.badgeBrandText)
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.badgeTealBg),
                        contentAlignment = Alignment.Center
                    ) {
                        IconChat(modifier = Modifier.size(16.dp), tint = AppTheme.colors.badgeTealText)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppTheme.colors.subCardBg)
                    .border(1.dp, AppTheme.colors.subCardBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFED1C24)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("NP", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = order.deliveryProvider,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${order.deliveryBranch} • ${order.deliveryAddress}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                        Text(
                            text = if (isUk) "✓ Експрес-накладна готова до реєстрації" else "✓ Express Waybill ready to register",
                            color = Emerald500,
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
private fun OrderItemsCard(order: OrderItem, isUk: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppTheme.colors.cardBg)
            .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconLock(modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "${if (isUk) "Товари" else "Items"} (${order.items.size}) • Price Locked",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "FX Hedged",
                    color = AppTheme.colors.badgeBrandText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppTheme.colors.badgeBrandBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            order.items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AppTheme.colors.subCardBg)
                        .border(1.dp, AppTheme.colors.subCardBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AppTheme.colors.cardBg)
                                .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            IconHeadphones(modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = item.name,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "SKU: ${item.sku} • ${item.variant}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Qty: ${item.quantity}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AppTheme.colors.cardBg)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                                if (item.fxRateLabel != null) {
                                    Text(
                                        text = "Rate: ${item.fxRateLabel}",
                                        color = AppTheme.colors.badgeBrandText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(AppTheme.colors.badgeBrandBg)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = formatUah(item.unitPrice * item.quantity),
                        style = AppTheme.typography.codeMedium,
                        color = if (item.isPromoReward) Emerald500 else MaterialTheme.colorScheme.onBackground,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FinancialSummaryCard(order: OrderItem, isUk: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppTheme.colors.cardBg)
            .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUk) "Фінансовий підсумок" else "Financial Summary",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (order.isPaid) "✓ ${order.paymentBadge}" else order.paymentBadge,
                    color = AppTheme.colors.badgeSuccessText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppTheme.colors.badgeSuccessBg)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }

            SummaryLine(
                label = if (isUk) "Сума товарів" else "Order Subtotal",
                value = formatUah(order.totalAmount)
            )
            SummaryLine(
                label = if (isUk) "Доставка Нова Пошта" else "Nova Poshta Shipping",
                value = if (isUk) "Безкоштовно (Промо)" else "Free (Store Promo)",
                valueColor = Emerald500
            )
            SummaryLine(
                label = "USD Hedged Equiv.",
                value = order.usdEquivalent
            )

            HorizontalDivider(color = AppTheme.colors.cardBorder, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isUk) "До сплати" else "Total Payable",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isUk) "ПДВ (20%) включено" else "VAT (20%) included",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = formatUah(order.totalAmount),
                    style = AppTheme.typography.codeLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppTheme.colors.subCardBg)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.paymentMethod,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = order.paymentAuthCode,
                    style = AppTheme.typography.labelBadge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onBackground
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Text(
            text = value,
            style = AppTheme.typography.codeMedium,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
