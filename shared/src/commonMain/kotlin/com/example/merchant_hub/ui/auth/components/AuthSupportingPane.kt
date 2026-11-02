package com.example.merchant_hub.ui.auth.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.merchant_hub.ui.theme.AppTheme
import merchanthub.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun AuthSupportingPane(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (AppTheme.colors.isDark) Color(0xFF141414) else AppTheme.colors.previewBg
        ),
        border = BorderStroke(1.dp, if (AppTheme.colors.isDark) Color(0xFF262626) else AppTheme.colors.previewBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppTheme.colors.badgeBrandBg)
                    .border(1.dp, AppTheme.colors.badgeBrandBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.badgeBrandText)
                    )
                    Text(
                        text = stringResource(Res.string.auth_portal_badge),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.badgeBrandText,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Text(
                text = stringResource(Res.string.auth_hero_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 28.sp
            )

            Text(
                text = stringResource(Res.string.auth_hero_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuthFeatureRow(
                    title = stringResource(Res.string.auth_feature_orders_title),
                    badge = stringResource(Res.string.auth_feature_orders_badge),
                    description = stringResource(Res.string.auth_feature_orders_desc),
                    badgeBg = AppTheme.colors.badgeBrandBg,
                    badgeBorder = AppTheme.colors.badgeBrandBorder,
                    badgeText = AppTheme.colors.badgeBrandText,
                    icon = {
                        IconLightning(
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF6366F1)
                        )
                    },
                    iconBg = Color(0xFF6366F1).copy(alpha = 0.12f)
                )

                AuthFeatureRow(
                    title = stringResource(Res.string.auth_feature_logistics_title),
                    badge = stringResource(Res.string.auth_feature_logistics_badge),
                    description = stringResource(Res.string.auth_feature_logistics_desc),
                    badgeBg = AppTheme.colors.badgeTealBg,
                    badgeBorder = AppTheme.colors.badgeTealBorder,
                    badgeText = AppTheme.colors.badgeTealText,
                    icon = {
                        IconTruck(
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF0D9488)
                        )
                    },
                    iconBg = Color(0xFF0D9488).copy(alpha = 0.12f)
                )

                AuthFeatureRow(
                    title = stringResource(Res.string.auth_feature_analytics_title),
                    badge = stringResource(Res.string.auth_feature_analytics_badge),
                    description = stringResource(Res.string.auth_feature_analytics_desc),
                    badgeBg = AppTheme.colors.badgeWarningBg,
                    badgeBorder = AppTheme.colors.badgeWarningBorder,
                    badgeText = AppTheme.colors.badgeWarningText,
                    icon = {
                        IconAnalyticsChart(
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFF59E0B)
                        )
                    },
                    iconBg = Color(0xFFF59E0B).copy(alpha = 0.12f)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 2.dp),
                color = if (AppTheme.colors.isDark) Color(0xFF262626) else AppTheme.colors.cardBorder
            )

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
                            .clip(RoundedCornerShape(6.dp))
                            .background(AppTheme.colors.badgeBrandBg)
                            .border(1.dp, AppTheme.colors.badgeBrandBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "UA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppTheme.colors.badgeBrandText
                        )
                    }
                    Text(
                        text = stringResource(Res.string.auth_stat_stores),
                        style = MaterialTheme.typography.bodySmall,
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
                    IconShieldCheck(
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(Res.string.auth_stat_security),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    title: String,
    badge: String,
    description: String,
    badgeBg: Color,
    badgeBorder: Color,
    badgeText: Color,
    icon: @Composable () -> Unit,
    iconBg: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (AppTheme.colors.isDark) Color(0xFF1C1C1C) else Color.White)
            .border(1.dp, if (AppTheme.colors.isDark) Color(0xFF2B2B2B) else AppTheme.colors.cardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .border(1.dp, badgeBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeText
                    )
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
    }
}
