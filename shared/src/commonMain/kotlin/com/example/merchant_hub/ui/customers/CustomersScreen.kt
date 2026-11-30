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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.CustomerItem
import com.example.merchant_hub.domain.model.CustomerTier
import com.example.merchant_hub.domain.repository.MerchantRepository
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.onboarding.components.IconTrendingUp
import com.example.merchant_hub.ui.onboarding.components.IconUser
import com.example.merchant_hub.ui.theme.*
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun CustomersScreen(
    repository: MerchantRepository = koinInject(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val coroutineScope = rememberCoroutineScope()
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val isWide = windowSizeClass.isWidthAtLeastBreakpoint(780)

    var customers by remember { mutableStateOf<List<CustomerItem>>(emptyList()) }
    var totalCustomersCount by remember { mutableStateOf(0) }
    var activeBuyersCount by remember { mutableStateOf(0) }
    var avgLtv by remember { mutableStateOf(0.0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf<CustomerTier?>(null) }
    var selectedCity by remember { mutableStateOf<String?>(null) }

    fun reload(
        query: String = searchQuery,
        tier: CustomerTier? = selectedTier,
        city: String? = selectedCity,
        updateStats: Boolean = false
    ) {
        coroutineScope.launch {
            repository.getCustomersPage(
                page = 1,
                size = 50,
                query = query,
                tierFilter = tier,
                cityFilter = city
            ).onSuccess { page ->
                customers = page.items
                if (updateStats) {
                    totalCustomersCount = page.totalCount
                    activeBuyersCount = page.items.count { it.ordersCount > 0 }
                    avgLtv = if (page.items.isNotEmpty()) {
                        page.items.sumOf { it.ltv } / page.items.size
                    } else {
                        0.0
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        reload(updateStats = true)
    }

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
                        onValueChange = {
                            searchQuery = it
                            reload(query = it)
                        },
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
                            onClick = {
                                selectedTier = null
                                reload(tier = null)
                            }
                        )
                        FilterPill(
                            label = "VIP",
                            isSelected = selectedTier == CustomerTier.VIP,
                            onClick = {
                                selectedTier = CustomerTier.VIP
                                reload(tier = CustomerTier.VIP)
                            }
                        )
                        FilterPill(
                            label = if (isUk) "Постійні" else "Regular",
                            isSelected = selectedTier == CustomerTier.REGULAR,
                            onClick = {
                                selectedTier = CustomerTier.REGULAR
                                reload(tier = CustomerTier.REGULAR)
                            }
                        )
                        FilterPill(
                            label = if (isUk) "Нові" else "New",
                            isSelected = selectedTier == CustomerTier.NEW,
                            onClick = {
                                selectedTier = CustomerTier.NEW
                                reload(tier = CustomerTier.NEW)
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val cities = listOf(null to if (isUk) "Всі міста" else "All Cities", "Київ" to "Київ", "Львів" to "Львів", "Одеса" to "Одеса", "Дніпро" to "Дніпро")
                        cities.forEach { (cityKey, label) ->
                            val isSelected = selectedCity == cityKey
                            Text(
                                text = label,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) AppTheme.colors.badgeBrandBg else AppTheme.colors.cardBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) AppTheme.colors.badgeBrandBorder else AppTheme.colors.cardBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        selectedCity = cityKey
                                        reload(city = cityKey)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            items(items = customers, key = { it.id }) { customer ->
                CustomerCard(customer = customer, isUk = isUk)
            }
        }

        FloatingActionButton(
            onClick = {},
            containerColor = AppTheme.colors.primaryButton,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
        ) {
            IconPlus(modifier = Modifier.size(22.dp), tint = Color.White)
        }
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
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.badgeBrandBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = customer.initials,
                            color = AppTheme.colors.badgeBrandText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = customer.fullName,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TierBadge(tier = customer.tier, isUk = isUk)
                        Text(
                            text = "${customer.city} • ${customer.ordersCount} ${if (isUk) "зам." else "orders"} • ${customer.joinedDate}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "LTV",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = formatUah(customer.ltv, showDecimals = false),
                        style = AppTheme.typography.codeMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            HorizontalDivider(color = AppTheme.colors.subCardBorder, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = customer.repeatRate ?: customer.statusNote,
                    color = if (customer.repeatRate != null) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = customer.lastOrderAgo ?: customer.statusActionLabel ?: "",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun TierBadge(tier: CustomerTier, isUk: Boolean) {
    val (bg, text, label) = when (tier) {
        CustomerTier.VIP -> Triple(Amber100, Color(0xFF92400E), "★ VIP Tier")
        CustomerTier.REGULAR -> Triple(AppTheme.colors.badgeBrandBg, AppTheme.colors.badgeBrandText, if (isUk) "Постійний" else "Regular")
        CustomerTier.NEW -> Triple(AppTheme.colors.badgeSuccessBg, AppTheme.colors.badgeSuccessText, if (isUk) "Новий покупець" else "New Buyer")
    }
    Text(
        text = label,
        color = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    )
}
