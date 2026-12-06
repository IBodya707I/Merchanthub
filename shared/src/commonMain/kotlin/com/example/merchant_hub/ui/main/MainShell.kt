package com.example.merchant_hub.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.merchant_hub.core.localization.AppLanguage
import com.example.merchant_hub.core.localization.LocalAppLanguage
import com.example.merchant_hub.ui.auth.components.IconMoon
import com.example.merchant_hub.ui.auth.components.IconSun
import com.example.merchant_hub.ui.common.*
import com.example.merchant_hub.ui.theme.AppTheme

@Composable
fun MainShell(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onNewOrderClick: () -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    hideBottomBarOnCompact: Boolean = false,
    content: @Composable (Modifier) -> Unit
) {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val isWide = windowSizeClass.isWidthAtLeastBreakpoint(680)
    val isUk = LocalAppLanguage.current == AppLanguage.UA

    if (isWide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MerchantNavigationRail(
                selectedTab = selectedTab,
                onSelectTab = onSelectTab,
                onNewOrderClick = onNewOrderClick,
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                isUk = isUk
            )
            VerticalDivider(color = AppTheme.colors.cardBorder, thickness = 1.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                content(Modifier.fillMaxSize())
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content(Modifier.fillMaxSize())
            }
            if (!hideBottomBarOnCompact) {
                HorizontalDivider(color = AppTheme.colors.cardBorder, thickness = 1.dp)
                MerchantBottomBar(
                    selectedTab = selectedTab,
                    onSelectTab = onSelectTab,
                    isUk = isUk
                )
            }
        }
    }
}

@Composable
private fun MerchantNavigationRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onNewOrderClick: () -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    isUk: Boolean
) {
    Column(
        modifier = Modifier
            .width(86.dp)
            .fillMaxHeight()
            .background(AppTheme.colors.cardBg)
            .padding(vertical = 18.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF3525CD), Color(0xFF6366F1))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppTheme.colors.primaryButton)
                    .clickable { onNewOrderClick() },
                contentAlignment = Alignment.Center
            ) {
                IconPlus(modifier = Modifier.size(20.dp), tint = Color.White)
            }

            Spacer(modifier = Modifier.height(6.dp))

            MainTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                val bg = if (isSelected) AppTheme.colors.badgeBrandBg else Color.Transparent

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabIcon(tab = tab, tint = tint, sizeDp = 21)
                    Text(
                        text = tabLabel(tab, isUk),
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.subCardBg)
                    .border(1.dp, AppTheme.colors.cardBorder, CircleShape)
                    .clickable { onToggleDarkMode(!isDarkMode) },
                contentAlignment = Alignment.Center
            ) {
                if (isDarkMode) {
                    IconSun(modifier = Modifier.size(18.dp), tint = Color(0xFFF59E0B))
                } else {
                    IconMoon(modifier = Modifier.size(17.dp), tint = Color(0xFF6366F1))
                }
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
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
}

@Composable
private fun MerchantBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    isUk: Boolean
) {
    Surface(
        color = AppTheme.colors.cardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    TabIcon(tab = tab, tint = tint, sizeDp = 20)
                    Text(
                        text = tabLabel(tab, isUk),
                        color = tint,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: MainTab, tint: Color, sizeDp: Int) {
    val mod = Modifier.size(sizeDp.dp)
    when (tab) {
        MainTab.DASHBOARD -> IconDashboardGrid(mod, tint)
        MainTab.ORDERS -> IconOrdersDoc(mod, tint)
        MainTab.SAVED -> IconBookmark(mod, tint, filled = false)
        MainTab.CUSTOMERS -> IconCustomersGroup(mod, tint)
        MainTab.SETTINGS -> IconSettingsGear(mod, tint)
    }
}

private fun tabLabel(tab: MainTab, isUk: Boolean): String {
    return when (tab) {
        MainTab.DASHBOARD -> if (isUk) "Огляд" else "Dashboard"
        MainTab.ORDERS -> if (isUk) "Замовлення" else "Orders"
        MainTab.SAVED -> if (isUk) "Закріплені" else "Pinned"
        MainTab.CUSTOMERS -> if (isUk) "Клієнти" else "Customers"
        MainTab.SETTINGS -> if (isUk) "Налашт." else "Settings"
    }
}
