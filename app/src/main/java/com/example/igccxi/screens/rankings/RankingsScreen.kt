package com.example.igccxi.screens.rankings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.igccxi.screens.rankings.components.ModernBatsmenRankingsTable
import com.example.igccxi.screens.rankings.components.ModernBattingLeaderCard
import com.example.igccxi.screens.rankings.components.ModernBowlerRankingsTable
import com.example.igccxi.screens.rankings.components.ModernBowlingLeaderCard
import com.example.igccxi.screens.rankings.components.ModernRankingCategoryToggleRow
import com.example.igccxi.screens.rankings.components.ModernRankingSearchAndSortBar
import com.example.igccxi.screens.rankings.components.ModernRankingsFilterBar
import com.example.igccxi.screens.updater.AppUpdateViewModel
import com.example.igccxi.ui.components.AddProfilePhotoDialog
import com.example.igccxi.ui.components.IgccAppHeader
import com.example.igccxi.ui.components.PlayerProfilesDirectoryDialog
import com.example.igccxi.ui.theme.IgccTextMuted
import com.example.igccxi.ui.theme.IgccTextPrimary
import com.example.igccxi.ui.theme.IgccTextSecondary
import com.example.igccxi.ui.theme.igccAppBackground

@Composable
fun RankingsScreen(
    canNavigateBack: Boolean = false,
    onNavigateBack: (() -> Unit)? = null,
    viewModel: RankingsViewModel = viewModel(),
    updateViewModel: AppUpdateViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPlayerProfilesDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .igccAppBackground()
    ) {
        val isWideScreen = maxWidth >= 768.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = Color.Transparent,
            topBar = {
                IgccAppHeader(
                    isWideScreen = isWideScreen,
                    onPlayerProfileClick = { showPlayerProfilesDialog = true },
                    updateViewModel = updateViewModel
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    val battingLeader = uiState.allBatsmen.firstOrNull()
                    val bowlingLeader = uiState.allBowlers.firstOrNull()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = if (isWideScreen) 24.dp else 16.dp,
                            vertical = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Header Title & Filter Bar
                        item(key = "rankings_header") {
                            if (isWideScreen) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "The game changers",
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Black,
                                            color = IgccTextPrimary,
                                            letterSpacing = (-0.5).sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Big innings. Brilliant spells. Meet the season's best.",
                                            fontSize = 13.sp,
                                            color = IgccTextSecondary
                                        )
                                    }

                                    ModernRankingsFilterBar()
                                }
                            } else {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "The game changers",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = IgccTextPrimary,
                                        letterSpacing = (-0.5).sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Big innings. Brilliant spells. Meet the season's best.",
                                        fontSize = 13.sp,
                                        color = IgccTextSecondary
                                    )
                                }
                            }
                        }

                        // 2. Two Buttons in a Row: Batting Ranking & Bowling Ranking
                        item(key = "rankings_category_toggle") {
                            ModernRankingCategoryToggleRow(
                                selectedTab = uiState.selectedTab,
                                batsmenCount = uiState.allBatsmen.size,
                                bowlersCount = uiState.allBowlers.size,
                                onTabSelected = { tab -> viewModel.onTabSelected(tab) }
                            )
                        }

                        // 3. Search & Sort Bar
                        item(key = "rankings_search_sort") {
                            ModernRankingSearchAndSortBar(
                                selectedTab = uiState.selectedTab,
                                searchQuery = uiState.searchQuery,
                                batsmenSort = uiState.sortByBatsmen,
                                bowlersSort = uiState.sortByBowlers,
                                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                                onBatsmenSortChanged = viewModel::onBatsmenSortChanged,
                                onBowlersSortChanged = viewModel::onBowlersSortChanged
                            )
                        }

                        // 4. Selected Ranking Content (Batting OR Bowling)
                        item(key = "rankings_content") {
                            AnimatedContent(
                                targetState = uiState.selectedTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "ranking_tab_transition"
                            ) { activeTab ->
                                if (activeTab == RankingTab.BATSMEN) {
                                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        val leaderProfile = battingLeader?.let { l ->
                                            uiState.allProfiles.find { it.name.equals(l.name, ignoreCase = true) }
                                        }
                                        ModernBattingLeaderCard(
                                            leader = battingLeader,
                                            profile = leaderProfile,
                                            onCardClick = { battingLeader?.let { viewModel.onRequestAddProfile(it.name) } }
                                        )

                                        val sortLabel = when (uiState.sortByBatsmen) {
                                            BatsmenSort.RUNS -> "Sorted by runs ↓"
                                            BatsmenSort.SIXES -> "Sorted by 6s ↓"
                                            BatsmenSort.STRIKE_RATE -> "Sorted by strike rate ↓"
                                            BatsmenSort.HIGHEST_SCORE -> "Sorted by highest score ↓"
                                        }

                                        ModernBatsmenRankingsTable(
                                            batsmen = uiState.filteredBatsmen,
                                            allProfiles = uiState.allProfiles,
                                            sortLabel = sortLabel,
                                            onPlayerClick = { name -> viewModel.onRequestAddProfile(name) }
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        val leaderProfile = bowlingLeader?.let { l ->
                                            uiState.allProfiles.find { it.name.equals(l.name, ignoreCase = true) }
                                        }
                                        ModernBowlingLeaderCard(
                                            leader = bowlingLeader,
                                            profile = leaderProfile,
                                            onCardClick = { bowlingLeader?.let { viewModel.onRequestAddProfile(it.name) } }
                                        )

                                        val sortLabel = when (uiState.sortByBowlers) {
                                            BowlersSort.WICKETS -> "Sorted by wickets ↓"
                                            BowlersSort.ECONOMY -> "Sorted by economy ↑"
                                            BowlersSort.MAIDENS -> "Sorted by maidens ↓"
                                        }

                                        ModernBowlerRankingsTable(
                                            bowlers = uiState.filteredBowlers,
                                            allProfiles = uiState.allProfiles,
                                            sortLabel = sortLabel,
                                            onPlayerClick = { name -> viewModel.onRequestAddProfile(name) }
                                        )
                                    }
                                }
                            }
                        }

                        // 5. Footer
                        item(key = "rankings_footer") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Rankings update after each completed match.",
                                    fontSize = 11.sp,
                                    color = IgccTextMuted
                                )
                                Text(
                                    text = "Season 2025 • ${uiState.totalMatchesAnalyzed} completed matches",
                                    fontSize = 11.sp,
                                    color = IgccTextMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }

    // --- Player Profile Photo Dialog ---
    if (uiState.editingProfileForPlayer != null) {
        val editingName = uiState.editingProfileForPlayer ?: ""
        val currentProf = uiState.allProfiles.find { it.name.equals(editingName, ignoreCase = true) }
        AddProfilePhotoDialog(
            playerName = editingName,
            currentProfile = currentProf,
            onDismiss = { viewModel.dismissAddProfileDialog() },
            onPhotoSelected = { uri -> viewModel.onPhotoSelected(editingName, uri) },
            onAvatarPresetSelected = { icon -> viewModel.onAvatarPresetSelected(editingName, icon) },
            onRemovePhoto = { viewModel.onRemovePhoto(editingName) }
        )
    }

    // --- Player Profiles Directory Dialog ---
    PlayerProfilesDirectoryDialog(
        isOpen = showPlayerProfilesDialog,
        onDismiss = { showPlayerProfilesDialog = false },
        profiles = uiState.allProfiles,
        onRequestAddProfile = { playerName -> viewModel.onRequestAddProfile(playerName) },
        onAddNewPlayer = { name -> viewModel.onRequestAddProfile(name) }
    )
}
