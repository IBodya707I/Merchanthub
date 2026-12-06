package com.example.merchant_hub.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.domain.model.DashboardPeriod
import com.example.merchant_hub.domain.model.DashboardSummary
import com.example.merchant_hub.domain.model.OrderItem
import com.example.merchant_hub.domain.model.OrderStatus
import com.example.merchant_hub.ui.auth.components.IconLightning
import com.example.merchant_hub.ui.auth.components.IconMoon
import com.example.merchant_hub.ui.auth.components.IconSun
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.onboarding.components.IconBell
import com.example.merchant_hub.ui.onboarding.components.IconRefresh
import com.example.merchant_hub.ui.dashboard.mvi.DashboardIntent
import com.example.merchant_hub.ui.dashboard.mvi.DashboardViewModel
import com.example.merchant_hub.ui.onboarding.components.IconShoppingBag
import com.example.merchant_hub.ui.onboarding.components.IconTrendingUp
import com.example.merchant_hub.ui.onboarding.components.PulsingStatusDot
import com.example.merchant_hub.ui.theme.*
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardScreen(
    onNewOrderClick: () -> Unit,
    onOpenOrders: () -> Unit,
    onOrderClick: (String) -> Unit,
    isDarkMode: Boolean = AppTheme.colors.isDark,
    onToggleDarkMode: (Boolean) -> Unit = {},
    viewModel: DashboardViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val isUk = LocalAppLanguage.current == AppLanguage.UA
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val summary = uiState.summary
    val recentOrders = uiState.recentOrders
    val isLoading = uiState.isLoading

    LaunchedEffect(Unit) {
        viewModel.handleIntent(DashboardIntent.Refresh)
    }

    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val isWide = windowSizeClass.isWidthAtLeastBreakpoint(840)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isWide) 28.dp else 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DashboardHeader(
            storeName = summary?.storeName ?: "Kyiv Flagship Store",
            dateLabel = summary?.dateLabel ?: if (isUk) "Останні 30 дн." else "Last 30d",
            updatedAgo = summary?.updatedAgo ?: if (isUk) "Synced now" else "Synced now",
            selectedPeriod = uiState.selectedPeriod,
            isUk = isUk,
            onPeriodSelected = { viewModel.handleIntent(DashboardIntent.PeriodSelected(it)) },
            showThemeToggle = !isWide,
            isDarkMode = isDarkMode,
            onToggleDarkMode = onToggleDarkMode,
            onRefresh = { viewModel.handleIntent(DashboardIntent.Refresh) }
        )

        val currentSummary = summary
        if (currentSummary == null && isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 80.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = AppTheme.colors.primaryButton,
                    strokeWidth = 3.dp
                )
            }
        } else if (currentSummary != null) {
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1.15f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        RevenueHeroCard(
                            summary = currentSummary,
                            selectedPeriod = uiState.selectedPeriod,
                            isUk = isUk
                        )
                        KpiRow(summary = currentSummary, isUk = isUk)
                        OperationalMetricsStrip(summary = currentSummary, isUk = isUk)
                        QuickActionsRow(onNewOrderClick = onNewOrderClick, isUk = isUk)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiveFeedSection(
                            orders = recentOrders,
                            totalCount = currentSummary.ordersCount,
                            onSeeAll = onOpenOrders,
                            onOrderClick = onOrderClick,
                            isUk = isUk
                        )
                        CourierPickupCard(
                            subtitle = currentSummary.courierPickupInfo,
                            onClick = onOpenOrders
                        )
                    }
                }
            } else {
                RevenueHeroCard(
                    summary = currentSummary,
                    selectedPeriod = uiState.selectedPeriod,
                    isUk = isUk
                )
                KpiRow(summary = currentSummary, isUk = isUk)
                OperationalMetricsStrip(summary = currentSummary, isUk = isUk)
                QuickActionsRow(onNewOrderClick = onNewOrderClick, isUk = isUk)
                LiveFeedSection(
                    orders = recentOrders,
                    totalCount = currentSummary.ordersCount,
                    onSeeAll = onOpenOrders,
                    onOrderClick = onOrderClick,
                    isUk = isUk
                )
                CourierPickupCard(
                    subtitle = currentSummary.courierPickupInfo,
                    onClick = onOpenOrders
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(AppTheme.colors.cardBg)
                    .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = uiState.errorMessage ?: if (isUk) "Не вдалося завантажити дані дашборду" else "Failed to load dashboard data",
                        color = if (AppTheme.colors.isDark) Red400 else Red500,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Button(
                        onClick = { viewModel.handleIntent(DashboardIntent.Refresh) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.colors.primaryButton,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (isUk) "Повторити" else "Retry",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    storeName: String,
    dateLabel: String,
    updatedAgo: String,
    selectedPeriod: DashboardPeriod,
    isUk: Boolean,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    showThemeToggle: Boolean,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onRefresh: () -> Unit
) {
    var periodMenuExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PulsingStatusDot()
                    Text(
                        text = "SYNCED",
                        color = Emerald500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
                Text(
                    text = storeName,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showThemeToggle) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.cardBg)
                            .border(1.dp, AppTheme.colors.cardBorder, CircleShape)
                            .clickable { onToggleDarkMode(!isDarkMode) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDarkMode) {
                            IconSun(modifier = Modifier.size(17.dp), tint = Color(0xFFF59E0B))
                        } else {
                            IconMoon(modifier = Modifier.size(16.dp), tint = Color(0xFF6366F1))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AppTheme.colors.cardBg)
                        .border(1.dp, AppTheme.colors.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconBell(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-8).dp, y = 8.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Red500)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AppTheme.colors.primaryButton),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MH",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppTheme.colors.cardBg)
                        .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(50))
                        .clickable { periodMenuExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${periodShortLabel(selectedPeriod, isUk)} • $dateLabel ▾",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                DropdownMenu(
                    expanded = periodMenuExpanded,
                    onDismissRequest = { periodMenuExpanded = false },
                    modifier = Modifier.background(AppTheme.colors.cardBg)
                ) {
                    DashboardPeriod.entries.forEach { period ->
                        val isSelected = period == selectedPeriod
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = periodFullLabel(period, isUk),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            },
                            onClick = {
                                periodMenuExpanded = false
                                onPeriodSelected(period)
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onRefresh() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                IconRefresh(modifier = Modifier.size(13.dp), tint = Emerald500)
                Text(
                    text = updatedAgo,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private fun periodShortLabel(period: DashboardPeriod, isUk: Boolean): String {
    return when (period) {
        DashboardPeriod.LAST_7_DAYS -> if (isUk) "7 дн." else "7d"
        DashboardPeriod.LAST_30_DAYS -> if (isUk) "30 дн." else "30d"
        DashboardPeriod.LAST_90_DAYS -> if (isUk) "90 дн." else "90d"
        DashboardPeriod.ALL_TIME -> if (isUk) "Весь час" else "All time"
    }
}

private fun periodFullLabel(period: DashboardPeriod, isUk: Boolean): String {
    return when (period) {
        DashboardPeriod.LAST_7_DAYS -> if (isUk) "Останні 7 днів" else "Last 7 days"
        DashboardPeriod.LAST_30_DAYS -> if (isUk) "Останні 30 днів" else "Last 30 days"
        DashboardPeriod.LAST_90_DAYS -> if (isUk) "Останні 90 днів" else "Last 90 days"
        DashboardPeriod.ALL_TIME -> if (isUk) "За весь час" else "All time"
    }
}

@Composable
private fun RevenueHeroCard(
    summary: DashboardSummary,
    selectedPeriod: DashboardPeriod,
    isUk: Boolean
) {
    val heroTitle = when (selectedPeriod) {
        DashboardPeriod.LAST_7_DAYS -> if (isUk) "ВИРУЧКА ЗА 7 ДНІВ" else "7-DAY REVENUE"
        DashboardPeriod.LAST_30_DAYS -> if (isUk) "ВИРУЧКА ЗА 30 ДНІВ" else "30-DAY REVENUE"
        DashboardPeriod.LAST_90_DAYS -> if (isUk) "ВИРУЧКА ЗА 90 ДНІВ" else "90-DAY REVENUE"
        DashboardPeriod.ALL_TIME -> if (isUk) "ЗАГАЛЬНА ВИРУЧКА" else "ALL-TIME REVENUE"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp), spotColor = AppTheme.colors.cardShadow)
            .clip(RoundedCornerShape(22.dp))
            .background(AppTheme.colors.cardBg)
            .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = heroTitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    )
                    PulsingStatusDot()
                }

                val growthBg = if (summary.isGrowthPositive) {
                    AppTheme.colors.badgeSuccessBg
                } else {
                    Red100.copy(alpha = if (AppTheme.colors.isDark) 0.16f else 1f)
                }
                val growthBorder = if (summary.isGrowthPositive) {
                    AppTheme.colors.badgeSuccessBorder
                } else {
                    Red400.copy(alpha = 0.45f)
                }
                val growthTextColor = if (summary.isGrowthPositive) {
                    AppTheme.colors.badgeSuccessText
                } else if (AppTheme.colors.isDark) {
                    Red400
                } else {
                    Red500
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(growthBg)
                        .border(1.dp, growthBorder, RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconTrendingUp(modifier = Modifier.size(12.dp), tint = growthTextColor)
                    Text(
                        text = summary.growthPercent,
                        color = growthTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = formatUah(summary.todayRevenue),
                style = AppTheme.typography.codeLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            val diffText = if (summary.revenueDiff >= 0.0) {
                "+${formatUah(summary.revenueDiff, showDecimals = false)}"
            } else {
                "-${formatUah(-summary.revenueDiff, showDecimals = false)}"
            }
            val diffColor = if (summary.isGrowthPositive) {
                Emerald500
            } else if (AppTheme.colors.isDark) {
                Red400
            } else {
                Red500
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedPeriod == DashboardPeriod.ALL_TIME) {
                    Text(
                        text = if (isUk) {
                            "Усі підтверджені замовлення (${summary.ordersCount})"
                        } else {
                            "All active orders (${summary.ordersCount})"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                } else {
                    val prevLabel = when (selectedPeriod) {
                        DashboardPeriod.LAST_7_DAYS -> if (isUk) "поперед. 7 дн." else "prev. 7d"
                        DashboardPeriod.LAST_30_DAYS -> if (isUk) "поперед. 30 дн." else "prev. 30d"
                        DashboardPeriod.LAST_90_DAYS -> if (isUk) "поперед. 90 дн." else "prev. 90d"
                        DashboardPeriod.ALL_TIME -> ""
                    }
                    Text(
                        text = "$prevLabel ${formatUah(summary.yesterdayRevenue)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                    Text(
                        text = diffText,
                        color = diffColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            var isCumulative by remember { mutableStateOf(false) }

            val displayedPoints = remember(summary.chartPoints, isCumulative) {
                if (!isCumulative) {
                    summary.chartPoints
                } else {
                    var running = 0.0
                    summary.chartPoints.map { pt ->
                        running += pt.amount
                        pt.copy(amount = running)
                    }
                }
            }
            var selectedPointIndex by remember(summary.chartPoints, isCumulative) {
                mutableStateOf<Int?>(null)
            }
            val activePointIndex = if (displayedPoints.isEmpty()) {
                0
            } else {
                selectedPointIndex?.coerceIn(0, displayedPoints.lastIndex)
                    ?: if (isCumulative) {
                        displayedPoints.lastIndex
                    } else {
                        summary.peakPointIndex.coerceIn(0, displayedPoints.lastIndex)
                    }
            }
            val activePoint = displayedPoints.getOrNull(activePointIndex)
            val activePointLabel = activePoint?.label ?: summary.peakTime
            val activePointAmount = activePoint?.amount ?: summary.todayRevenue

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppTheme.colors.subCardBg)
                        .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(50))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ChartModeChip(
                        label = if (isUk) "Динаміка" else "Trend",
                        isSelected = !isCumulative,
                        onClick = { isCumulative = false }
                    )
                    ChartModeChip(
                        label = if (isUk) "Накопичення" else "Total",
                        isSelected = isCumulative,
                        onClick = { isCumulative = true }
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF14182B))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Emerald500)
                    )
                    Text(
                        text = when {
                            selectedPointIndex != null ->
                                "$activePointLabel • ${formatUah(activePointAmount, showDecimals = false)}"
                            isCumulative ->
                                "${if (isUk) "Разом" else "Total"} $activePointLabel • ${formatUah(activePointAmount, showDecimals = false)}"
                            else ->
                                "${if (isUk) "Пік" else "Peak"} $activePointLabel • ${formatUah(activePointAmount, showDecimals = false)}"
                        },
                        style = AppTheme.typography.labelBadge,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val chartStroke = AppTheme.colors.chartStroke
            val gradTop = AppTheme.colors.chartGradientTop
            val gridLineColor = AppTheme.colors.cardBorder.copy(alpha = 0.55f)
            val rawMax = remember(displayedPoints) {
                displayedPoints.maxOfOrNull { it.amount } ?: 0.0
            }
            val maxVal = if (rawMax > 0.0) rawMax else 1.0

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = formatCompactUah(rawMax),
                        style = AppTheme.typography.labelBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                    Text(
                        text = formatCompactUah(rawMax / 2.0),
                        style = AppTheme.typography.labelBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "₴ 0",
                        style = AppTheme.typography.labelBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = 6.dp)
                        .pointerInput(displayedPoints) {
                            detectTapGestures { offset ->
                                if (displayedPoints.size >= 2) {
                                    val sidePadPx = 10.dp.toPx()
                                    val usableWPx = (size.width - sidePadPx * 2f).coerceAtLeast(1f)
                                    val fraction = ((offset.x - sidePadPx) / usableWPx).coerceIn(0f, 1f)
                                    selectedPointIndex = (fraction * (displayedPoints.size - 1)).roundToInt()
                                }
                            }
                        }
                        .pointerInput(displayedPoints) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                if (displayedPoints.size >= 2) {
                                    val sidePadPx = 10.dp.toPx()
                                    val usableWPx = (size.width - sidePadPx * 2f).coerceAtLeast(1f)
                                    val fraction = ((change.position.x - sidePadPx) / usableWPx).coerceIn(0f, 1f)
                                    selectedPointIndex = (fraction * (displayedPoints.size - 1)).roundToInt()
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val sidePad = 10.dp.toPx()
                    val usableW = (w - sidePad * 2f).coerceAtLeast(1f)
                    val topPad = h * 0.14f
                    val bottomPad = h * 0.12f
                    val usableH = h - topPad - bottomPad

                    listOf(topPad, topPad + usableH * 0.5f, topPad + usableH).forEach { yLine ->
                        drawLine(
                            color = gridLineColor,
                            start = Offset(sidePad, yLine),
                            end = Offset(w - sidePad, yLine),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    if (displayedPoints.size >= 2) {
                        val coords = displayedPoints.mapIndexed { index, point ->
                            val x = sidePad + (index.toFloat() / (displayedPoints.size - 1)) * usableW
                            val y = topPad + usableH * (1f - (point.amount / maxVal).toFloat())
                            Offset(x, y)
                        }

                        val path = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 0 until coords.size - 1) {
                                val p0 = coords[(i - 1).coerceAtLeast(0)]
                                val p1 = coords[i]
                                val p2 = coords[i + 1]
                                val p3 = coords[(i + 2).coerceAtMost(coords.lastIndex)]
                                val cp1x = p1.x + (p2.x - p0.x) / 6f
                                val cp1y = (p1.y + (p2.y - p0.y) / 6f).coerceIn(topPad, topPad + usableH)
                                val cp2x = p2.x - (p3.x - p1.x) / 6f
                                val cp2y = (p2.y - (p3.y - p1.y) / 6f).coerceIn(topPad, topPad + usableH)
                                cubicTo(cp1x, cp1y, cp2x, cp2y, p2.x, p2.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(path)
                            lineTo(coords.last().x, topPad + usableH)
                            lineTo(coords.first().x, topPad + usableH)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(listOf(gradTop, Color.Transparent))
                        )
                        drawPath(
                            path = path,
                            color = chartStroke,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )

                        if (coords.size <= 10) {
                            coords.forEachIndexed { idx, pt ->
                                if (idx != activePointIndex) {
                                    drawCircle(chartStroke.copy(alpha = 0.65f), radius = 2.5.dp.toPx(), center = pt)
                                }
                            }
                        }

                        val peakOffset = coords[activePointIndex.coerceIn(0, coords.lastIndex)]
                        drawLine(
                            color = chartStroke.copy(alpha = 0.28f),
                            start = Offset(peakOffset.x, topPad),
                            end = Offset(peakOffset.x, topPad + usableH),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawCircle(chartStroke.copy(alpha = 0.22f), radius = 9.dp.toPx(), center = peakOffset)
                        drawCircle(Color.White, radius = 5.dp.toPx(), center = peakOffset)
                        drawCircle(chartStroke, radius = 3.dp.toPx(), center = peakOffset)
                    } else {
                        drawLine(
                            color = chartStroke.copy(alpha = 0.35f),
                            start = Offset(sidePad, topPad + usableH),
                            end = Offset(w - sidePad, topPad + usableH),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            val axisLabels = remember(displayedPoints) {
                when {
                    displayedPoints.isEmpty() -> emptyList()
                    displayedPoints.size <= 7 -> displayedPoints.map { it.label }.distinct()
                    else -> (0 until 5).map { step ->
                        val idx = (step * (displayedPoints.size - 1)) / 4
                        displayedPoints[idx].label
                    }.distinct()
                }
            }

            if (axisLabels.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 44.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    axisLabels.forEach { label ->
                        val isPeakLabel = label == activePointLabel
                        Text(
                            text = label,
                            style = AppTheme.typography.labelBadge,
                            color = if (isPeakLabel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = if (isPeakLabel) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val targetPrefix = when (selectedPeriod) {
                DashboardPeriod.LAST_7_DAYS -> if (isUk) "План на 7 дн.:" else "7-day target:"
                DashboardPeriod.LAST_30_DAYS -> if (isUk) "План на 30 дн.:" else "30-day target:"
                DashboardPeriod.LAST_90_DAYS -> if (isUk) "План на 90 дн.:" else "90-day target:"
                DashboardPeriod.ALL_TIME -> if (isUk) "Загальна ціль:" else "All-time goal:"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$targetPrefix ${formatUah(summary.dailyPlan, showDecimals = false)}",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${(summary.planPercent * 1000).toInt() / 10.0}%",
                    style = AppTheme.typography.codeMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AppTheme.colors.trackNeutral)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(summary.planPercent)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(listOf(Indigo600, Emerald500))
                        )
                )
            }
        }
    }
}

@Composable
private fun ChartModeChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = label,
        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 10.sp,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) AppTheme.colors.primaryButton else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 4.dp)
    )
}

private fun formatCompactUah(amount: Double): String {
    return if (amount >= 1000.0) {
        val kTenths = (amount / 100.0).roundToInt()
        val whole = kTenths / 10
        val frac = kTenths % 10
        if (frac == 0) "₴ ${whole}k" else "₴ ${whole}.${frac}k"
    } else {
        "₴ ${amount.roundToInt()}"
    }
}

@Composable
private fun KpiRow(
    summary: DashboardSummary,
    isUk: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(AppTheme.colors.cardBg)
                .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppTheme.colors.badgeBrandBg),
                        contentAlignment = Alignment.Center
                    ) {
                        IconShoppingBag(modifier = Modifier.size(16.dp), tint = AppTheme.colors.badgeBrandText)
                    }
                    Text(
                        text = summary.ordersPerHour,
                        color = AppTheme.colors.badgeSuccessText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AppTheme.colors.badgeSuccessBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = if (isUk) "Замовлення" else "Orders",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Text(
                    text = summary.ordersCount.toString(),
                    style = AppTheme.typography.codeLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "• ${summary.completedRatePercent}% ${if (isUk) "виконано" else "completed"}",
                    color = Emerald500,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(AppTheme.colors.cardBg)
                .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppTheme.colors.badgeTealBg),
                        contentAlignment = Alignment.Center
                    ) {
                        IconTrendingUp(modifier = Modifier.size(16.dp), tint = AppTheme.colors.badgeTealText)
                    }
                    Text(
                        text = summary.avgCheckGrowth,
                        color = AppTheme.colors.badgeSuccessText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AppTheme.colors.badgeSuccessBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = if (isUk) "Середній чек" else "Avg Check",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Text(
                    text = formatUah(summary.avgCheck, showDecimals = false),
                    style = AppTheme.typography.codeLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${if (isUk) "Ціль" else "Goal"} ${formatUah(summary.avgCheckTarget, showDecimals = false)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun OperationalMetricsStrip(
    summary: DashboardSummary,
    isUk: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppTheme.colors.cardBg)
            .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.badgeWarningBg),
                contentAlignment = Alignment.Center
            ) {
                IconLightning(modifier = Modifier.size(14.dp), tint = Amber500)
            }
            Column {
                Text(
                    text = if (isUk) "Швидкість збору" else "Pack speed",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = summary.packSpeedMin,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = summary.packSpeedDelta,
                        color = Emerald500,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.badgeSuccessBg),
                contentAlignment = Alignment.Center
            ) {
                IconCheckCircle(modifier = Modifier.size(15.dp), tint = Emerald500)
            }
            Column {
                Text(
                    text = if (isUk) "Конверсія вітрини" else "Conversion",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = summary.conversionRate,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = summary.conversionDelta,
                        color = Emerald500,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onNewOrderClick: () -> Unit,
    isUk: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onNewOrderClick,
            modifier = Modifier
                .weight(1.2f)
                .height(46.dp),
            shape = RoundedCornerShape(50),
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
                    text = if (isUk) "Нове замовлення" else "New Order",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        OutlinedButton(
            onClick = {},
            modifier = Modifier
                .weight(1f)
                .height(46.dp),
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.dp, AppTheme.colors.cardBorder)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconQrScan(modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (isUk) "Сканувати чек" else "Scan Receipt",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun LiveFeedSection(
    orders: List<OrderItem>,
    totalCount: Int,
    onSeeAll: () -> Unit,
    onOrderClick: (String) -> Unit,
    isUk: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    text = if (isUk) "Жива стрічка замовлень" else "Live Order Feed",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                PulsingStatusDot()
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSeeAll() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${if (isUk) "Всі" else "All"} ($totalCount)",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                IconChevronRight(modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }

        orders.forEach { order ->
            DashboardOrderCard(
                order = order,
                isUk = isUk,
                onClick = { onOrderClick(order.id) }
            )
        }
    }
}

@Composable
private fun DashboardOrderCard(
    order: OrderItem,
    isUk: Boolean,
    onClick: () -> Unit
) {
    val isPending = order.status == OrderStatus.PENDING
    val borderColor = if (isPending) AppTheme.colors.badgeWarningBorder else AppTheme.colors.cardBorder
    val bgColor = if (isPending && !AppTheme.colors.isDark) Color(0xFFFFFDF5) else AppTheme.colors.cardBg

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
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
                        fontSize = 13.sp,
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.badgeBrandBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = order.customerInitials,
                            color = AppTheme.colors.badgeBrandText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = order.customerName,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = order.paymentBadge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AppTheme.colors.subCardBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = order.deliveryProvider.split(" ").take(2).joinToString(" "),
                                color = AppTheme.colors.badgeSuccessText,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AppTheme.colors.badgeSuccessBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Text(
                    text = formatUah(order.totalAmount),
                    style = AppTheme.typography.codeMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun OrderStatusPill(
    status: OrderStatus,
    isUk: Boolean
) {
    val (bg, border, textColor, label) = when (status) {
        OrderStatus.PENDING -> Quad(
            AppTheme.colors.badgeWarningBg,
            AppTheme.colors.badgeWarningBorder,
            AppTheme.colors.badgeWarningText,
            if (isUk) "Очікує" else "Pending"
        )
        OrderStatus.CONFIRMED -> Quad(
            AppTheme.colors.badgeSuccessBg,
            AppTheme.colors.badgeSuccessBorder,
            AppTheme.colors.badgeSuccessText,
            if (isUk) "Підтверджено" else "Confirmed"
        )
        OrderStatus.SHIPPED -> Quad(
            AppTheme.colors.badgeBrandBg,
            AppTheme.colors.badgeBrandBorder,
            AppTheme.colors.badgeBrandText,
            if (isUk) "Відправлено" else "Shipped"
        )
        OrderStatus.CANCELLED -> Quad(
            Red100.copy(alpha = if (AppTheme.colors.isDark) 0.16f else 1f),
            Red400.copy(alpha = 0.45f),
            if (AppTheme.colors.isDark) Red400 else Red500,
            if (isUk) "Скасовано" else "Cancelled"
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(textColor)
        )
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun CourierPickupCard(
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppTheme.colors.cardBg)
            .border(1.dp, AppTheme.colors.cardBorder, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp),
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
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F3D3E)),
                contentAlignment = Alignment.Center
            ) {
                IconTruck(modifier = Modifier.size(20.dp), tint = Color.White)
            }
            Column {
                Text(
                    text = "Nova Poshta Courier",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
        IconChevronRight(modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
