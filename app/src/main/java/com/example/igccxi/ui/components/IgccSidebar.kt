package com.example.igccxi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.navigation.Screen
import com.example.igccxi.ui.theme.CricketGreenPrimary
import com.example.igccxi.ui.theme.CricketSuccessGreen
import com.example.igccxi.ui.theme.IgccCardBorder
import com.example.igccxi.ui.theme.IgccCardWhite
import com.example.igccxi.ui.theme.IgccTextMuted
import com.example.igccxi.ui.theme.IgccTextPrimary
import com.example.igccxi.ui.theme.IgccTextSecondary

/**
 * Modern Left Sidebar for Wide Screens (Tablet / Desktop / Landscape),
 * replicating the layout shown in Images 1, 2, 3.
 */
@Composable
fun IgccSidebar(
    currentRoute: String?,
    activeUsersCount: Int,
    onCreateMatchClick: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToScorecards: () -> Unit,
    onNavigateToRankings: () -> Unit,
    onActiveUsersClick: () -> Unit,
    onHelpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(240.dp)
            .fillMaxHeight(),
        color = IgccCardWhite,
        border = BorderStroke(1.dp, IgccCardBorder),
        shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section (Branding, Create Button, Workspace Nav)
            Column(modifier = Modifier.fillMaxWidth()) {
                // Brand Header
                Text(
                    text = "IGCC XI",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = IgccTextPrimary,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "CRICKET",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CricketGreenPrimary,
                    letterSpacing = 2.5.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // "+ Create match" Button
                Button(
                    onClick = onCreateMatchClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CricketGreenPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Create match",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Workspace section title
                Text(
                    text = "WORKSPACE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = IgccTextMuted,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
                )

                // Navigation items
                SidebarNavItem(
                    title = "Home",
                    isSelected = currentRoute == Screen.Home.route,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    onClick = onNavigateToHome
                )

                Spacer(modifier = Modifier.height(6.dp))

                SidebarNavItem(
                    title = "Scorecards",
                    isSelected = currentRoute == Screen.Scorecards.route,
                    selectedIcon = Icons.Filled.SportsCricket,
                    unselectedIcon = Icons.Outlined.SportsCricket,
                    onClick = onNavigateToScorecards
                )

                Spacer(modifier = Modifier.height(6.dp))

                SidebarNavItem(
                    title = "Rankings",
                    isSelected = currentRoute == Screen.Rankings.route,
                    selectedIcon = Icons.Filled.EmojiEvents,
                    unselectedIcon = Icons.Outlined.EmojiEvents,
                    onClick = onNavigateToRankings
                )
            }

            // Bottom Section (Active Scorers Card, Help, Version)
            Column(modifier = Modifier.fillMaxWidth()) {
                // Active Scorers Card
                Surface(
                    onClick = onActiveUsersClick,
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF9FBFA),
                    border = BorderStroke(1.dp, IgccCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                tint = CricketGreenPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "$activeUsersCount",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = IgccTextPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(CricketSuccessGreen)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Active scorers",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = IgccTextPrimary
                        )
                        Text(
                            text = "The game is better together.",
                            fontSize = 10.sp,
                            color = IgccTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Help & Support
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onHelpClick)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = "Help",
                        tint = IgccTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Help & support",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = IgccTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Version string
                Text(
                    text = "IGCC XI / v2.4.0",
                    fontSize = 10.sp,
                    color = IgccTextMuted,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    title: String,
    isSelected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFFE8F6F0) else Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isSelected) selectedIcon else unselectedIcon,
                    contentDescription = title,
                    tint = if (isSelected) CricketGreenPrimary else IgccTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) CricketGreenPrimary else IgccTextSecondary
                )
            }

            // Right pill indicator when selected
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 12.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(CricketGreenPrimary)
                )
            }
        }
    }
}
