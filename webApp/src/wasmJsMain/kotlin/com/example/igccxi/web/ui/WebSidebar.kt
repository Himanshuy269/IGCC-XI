package com.example.igccxi.web.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.web.theme.*

enum class WebNavTab {
    HOME,
    SCORECARDS,
    RANKINGS
}

@Composable
fun WebSidebar(
    selectedTab: WebNavTab,
    onTabSelected: (WebNavTab) -> Unit,
    activeUsersCount: Int = 128,
    sidebarWidth: androidx.compose.ui.unit.Dp = 260.dp,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(sidebarWidth)
            .fillMaxHeight(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: Brand + Read-only notice + Workspace navigation
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                // Brand Header
                Column {
                    Text(
                        text = "IGCC XI",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateDark,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "CRICKET",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateMuted,
                        letterSpacing = 2.sp
                    )
                }

                // Read-Only Status Indicator (Website is read-only spectator dashboard)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ForestLight)
                        .border(1.dp, ForestSurface, RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp, horizontal = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ForestPrimary)
                        )
                        Column {
                            Text(
                                text = "Live Spectator Hub",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestPrimary
                            )
                            Text(
                                text = "Read-only • Live Firestore sync",
                                fontSize = 10.sp,
                                color = ForestDark
                            )
                        }
                    }
                }

                // Workspace Section
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "WORKSPACE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateMuted,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )

                    SidebarNavItem(
                        title = "Home",
                        iconText = "🏠",
                        isSelected = selectedTab == WebNavTab.HOME,
                        onClick = { onTabSelected(WebNavTab.HOME) }
                    )

                    SidebarNavItem(
                        title = "Scorecards",
                        iconText = "📋",
                        isSelected = selectedTab == WebNavTab.SCORECARDS,
                        onClick = { onTabSelected(WebNavTab.SCORECARDS) }
                    )

                    SidebarNavItem(
                        title = "Rankings",
                        iconText = "🏆",
                        isSelected = selectedTab == WebNavTab.RANKINGS,
                        onClick = { onTabSelected(WebNavTab.RANKINGS) }
                    )
                }
            }

            // Bottom Section: Active Scorers Pill & Version
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Active Scorers Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = "👥", fontSize = 14.sp)
                                Text(
                                    text = "$activeUsersCount",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateDark
                                )
                            }
                            // Pulsing Green Live Dot
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(LiveGreen)
                            )
                        }
                        Text(
                            text = "Active scorers",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlateDark
                        )
                        Text(
                            text = "The game is better together.",
                            fontSize = 11.sp,
                            color = SlateMuted
                        )
                    }
                }

                // Help & Support and Version
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "❓", fontSize = 13.sp)
                        Text(
                            text = "Help & support",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = SlateMuted
                        )
                    }
                    Text(
                        text = "IGCC XI / v2.4.0",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    title: String,
    iconText: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) ForestLight else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = iconText, fontSize = 15.sp)
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) ForestPrimary else SlateMuted
                )
            }

            // Green Right-Hand Active Indicator Bar
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(ForestPrimary)
                )
            }
        }
    }
}
