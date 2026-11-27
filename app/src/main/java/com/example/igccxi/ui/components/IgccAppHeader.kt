package com.example.igccxi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.screens.updater.AppUpdateViewModel
import com.example.igccxi.ui.theme.CricketGold
import com.example.igccxi.ui.theme.CricketGreenPrimary
import com.example.igccxi.ui.theme.IgccCardBorder
import com.example.igccxi.ui.theme.IgccCardWhite
import com.example.igccxi.ui.theme.IgccTextMuted
import com.example.igccxi.ui.theme.IgccTextPrimary
import com.example.igccxi.ui.theme.IgccTextSecondary

/**
 * Modern header matching the updated IGCC XI design aesthetic across all screens.
 * Responsive: displays community subtitle on wide screens, and brand title on mobile.
 */
@Composable
fun IgccAppHeader(
    isWideScreen: Boolean,
    onPlayerProfileClick: () -> Unit,
    updateViewModel: AppUpdateViewModel,
    modifier: Modifier = Modifier
) {
    val updateState by updateViewModel.uiState.collectAsState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = if (isWideScreen) 24.dp else 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (isWideScreen) {
            // Wide screen top bar subtitle
            Text(
                text = "YOUR CRICKET. YOUR COMMUNITY.",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = IgccTextSecondary
            )
        } else {
            // Mobile brand header
            Column {
                Text(
                    text = "IGCC XI",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = IgccTextPrimary,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "CRICKET",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CricketGreenPrimary,
                    letterSpacing = 2.sp
                )
            }
        }

        // Action Buttons Row (Update app + Player profile)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // "Update app" button
            Surface(
                onClick = {
                    if (updateState.isUpdateAvailable && updateState.updateInfo != null) {
                        updateViewModel.openUpdateDialog()
                    } else {
                        updateViewModel.checkForUpdate(isManual = true)
                    }
                },
                shape = RoundedCornerShape(50),
                color = IgccCardWhite,
                border = BorderStroke(1.dp, if (updateState.isUpdateAvailable) CricketGold else IgccCardBorder),
                shadowElevation = 0.5.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BadgedBox(
                        badge = {
                            if (updateState.isUpdateAvailable) {
                                Badge(
                                    containerColor = CricketGold,
                                    modifier = Modifier.size(7.dp)
                                ) {}
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (updateState.isChecking) Icons.Default.Refresh else Icons.Default.SystemUpdate,
                            contentDescription = "Update app",
                            tint = if (updateState.isUpdateAvailable) CricketGold else CricketGreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (updateState.isChecking) "Checking..." else "Update app",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = IgccTextPrimary
                    )
                }
            }

            // "Player profile" button
            Surface(
                onClick = onPlayerProfileClick,
                shape = RoundedCornerShape(50),
                color = IgccCardWhite,
                border = BorderStroke(1.dp, IgccCardBorder),
                shadowElevation = 0.5.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Player profile",
                        tint = CricketGreenPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Player profile",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = IgccTextPrimary
                    )
                    if (isWideScreen) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = IgccTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
