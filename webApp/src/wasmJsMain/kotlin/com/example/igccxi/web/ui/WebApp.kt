package com.example.igccxi.web.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.shared.domain.RankingAggregator
import com.example.igccxi.shared.model.Match
import com.example.igccxi.web.data.WebFirestoreBridge
import com.example.igccxi.web.theme.*
import kotlinx.coroutines.delay

@Composable
fun WebApp() {
    IgccWebTheme {
        var selectedTab by remember { mutableStateOf(WebNavTab.HOME) }
        var inspectedMatch by remember { mutableStateOf<Match?>(null) }

        var matches by remember { mutableStateOf(WebFirestoreBridge.getCurrentMatches()) }
        var activeScorers by remember { mutableStateOf(WebFirestoreBridge.getActiveUsersCount()) }
        var isLoaded by remember { mutableStateOf(WebFirestoreBridge.isLoaded()) }
        var loadError by remember { mutableStateOf(WebFirestoreBridge.getError()) }

        // Subscribe to real-time Firestore updates
        LaunchedEffect(Unit) {
            WebFirestoreBridge.observeMatchesCallback { updatedMatches ->
                matches = updatedMatches
                isLoaded = true
                loadError = WebFirestoreBridge.getError()
            }
            WebFirestoreBridge.observeActiveUsersCallback { count ->
                activeScorers = count
            }
            while (!isLoaded) {
                delay(250)
                if (WebFirestoreBridge.isLoaded()) {
                    matches = WebFirestoreBridge.getCurrentMatches()
                    activeScorers = WebFirestoreBridge.getActiveUsersCount()
                    loadError = WebFirestoreBridge.getError()
                    isLoaded = true
                }
            }
        }

        val rankings = remember(matches) {
            RankingAggregator.calculateRankings(matches)
        }

        val liveInspectedMatch = remember(inspectedMatch, matches) {
            inspectedMatch?.let { current ->
                matches.find { it.id == current.id } ?: current
            }
        }

        val backgroundGradient = Brush.radialGradient(
            colors = listOf(
                Color(0xFFD6F5E9),
                Color(0xFFEDF8F4),
                Color(0xFFF1F6FB)
            ),
            radius = 1600f
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
        ) {
            val isSmallMobile = maxWidth < 375.dp
            val isMobile = maxWidth < 768.dp
            val isTablet = maxWidth in 768.dp..1023.dp
            val isCompactContent = maxWidth < 1024.dp

            if (isMobile) {
                // ==================== MOBILE LAYOUT (320px - 767px) ====================
                Column(modifier = Modifier.fillMaxSize()) {
                    // Mobile Top Header
                    MobileTopHeader(activeScorers = activeScorers)

                    // Scrollable Content
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = if (isSmallMobile) 12.dp else 16.dp, vertical = 12.dp)
                    ) {
                        MainScreenContent(
                            isLoaded = isLoaded,
                            loadError = loadError,
                            matches = matches,
                            rankings = rankings,
                            selectedTab = selectedTab,
                            isCompact = true,
                            onViewScorecard = { inspectedMatch = it },
                            onNavigateToScorecards = { selectedTab = WebNavTab.SCORECARDS }
                        )
                    }

                    // Mobile Bottom Navigation Bar
                    MobileBottomNavBar(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                }
            } else {
                // ==================== TABLET (768px-1023px) & DESKTOP (1024px+) LAYOUT ====================
                val outerPad = if (isTablet) 16.dp else 24.dp
                val sidebarW = if (isTablet) 210.dp else 260.dp

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(outerPad),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1520.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (isTablet) 16.dp else 24.dp)
                    ) {
                        WebSidebar(
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it },
                            activeUsersCount = activeScorers,
                            sidebarWidth = sidebarW
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                        ) {
                            MainScreenContent(
                                isLoaded = isLoaded,
                                loadError = loadError,
                                matches = matches,
                                rankings = rankings,
                                selectedTab = selectedTab,
                                isCompact = isCompactContent,
                                onViewScorecard = { inspectedMatch = it },
                                onNavigateToScorecards = { selectedTab = WebNavTab.SCORECARDS }
                            )
                        }
                    }
                }
            }

            liveInspectedMatch?.let { match ->
                WebScorecardDialog(
                    match = match,
                    onDismiss = { inspectedMatch = null }
                )
            }
        }
    }
}

@Composable
private fun MainScreenContent(
    isLoaded: Boolean,
    loadError: String,
    matches: List<Match>,
    rankings: com.example.igccxi.shared.model.RankingsContainer,
    selectedTab: WebNavTab,
    isCompact: Boolean,
    onViewScorecard: (Match) -> Unit,
    onNavigateToScorecards: () -> Unit
) {
    if (!isLoaded) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 120.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = ForestPrimary)
                Text(
                    text = "Connecting to IGCC XI live database...",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = SlateMuted
                )
            }
        }
    } else if (loadError.isNotEmpty() && matches.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Unable to load live data: $loadError",
                fontSize = 14.sp,
                color = Color(0xFFDC2626)
            )
        }
    } else {
        when (selectedTab) {
            WebNavTab.HOME -> {
                WebHomeScreen(
                    matches = matches,
                    onViewScorecard = onViewScorecard,
                    onNavigateToScorecards = onNavigateToScorecards,
                    isCompact = isCompact
                )
            }
            WebNavTab.SCORECARDS -> {
                WebScorecardsScreen(
                    matches = matches,
                    onViewScorecard = onViewScorecard,
                    isCompact = isCompact
                )
            }
            WebNavTab.RANKINGS -> {
                WebRankingsScreen(
                    rankings = rankings,
                    isCompact = isCompact
                )
            }
        }
    }
}

@Composable
private fun MobileTopHeader(activeScorers: Int) {
    Surface(
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "IGCC XI",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateDark
                )
                Text(
                    text = "LIVE SPECTATOR HUB",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestPrimary,
                    letterSpacing = 1.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(9999.dp))
                    .background(ForestLight)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(LiveGreen))
                Text(
                    text = if (activeScorers == 1) "1 active user" else "$activeScorers active users",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestPrimary
                )
            }
        }
    }
}

@Composable
private fun MobileBottomNavBar(
    selectedTab: WebNavTab,
    onTabSelected: (WebNavTab) -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MobileNavItem(
                label = "Home",
                icon = "🏠",
                isSelected = selectedTab == WebNavTab.HOME,
                onClick = { onTabSelected(WebNavTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            MobileNavItem(
                label = "Scorecards",
                icon = "📋",
                isSelected = selectedTab == WebNavTab.SCORECARDS,
                onClick = { onTabSelected(WebNavTab.SCORECARDS) },
                modifier = Modifier.weight(1f)
            )
            MobileNavItem(
                label = "Rankings",
                icon = "🏆",
                isSelected = selectedTab == WebNavTab.RANKINGS,
                onClick = { onTabSelected(WebNavTab.RANKINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MobileNavItem(
    label: String,
    icon: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) ForestLight else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = icon, fontSize = 16.sp)
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) ForestPrimary else SlateMuted
        )
    }
}
