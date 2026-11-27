package com.example.igccxi.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.igccxi.data.repository.RepositoryProvider
import com.example.igccxi.screens.home.components.ActiveUsersInfoDialog
import com.example.igccxi.screens.home.components.CricketRulesFeaturesCard
import com.example.igccxi.screens.home.components.HowItWorksCard
import com.example.igccxi.screens.home.components.ModernHomeGreeting
import com.example.igccxi.screens.home.components.ModernHomeMetricCards
import com.example.igccxi.screens.home.components.ModernHomeOnThePitchSection
import com.example.igccxi.screens.home.components.ModernHomeRecentResultsSection
import com.example.igccxi.screens.updater.AppUpdateDialog
import com.example.igccxi.screens.updater.AppUpdateViewModel
import com.example.igccxi.screens.updater.InstallPermissionDialog
import com.example.igccxi.ui.components.AddProfilePhotoDialog
import com.example.igccxi.ui.components.IgccAppHeader
import com.example.igccxi.ui.components.PlayerProfilesDirectoryDialog
import com.example.igccxi.ui.theme.igccAppBackground
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onNavigateToCreateMatch: () -> Unit,
    onNavigateToScoring: (String) -> Unit,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToScorecards: () -> Unit,
    onNavigateToRankings: () -> Unit,
    viewModel: HomeViewModel = viewModel(),
    updateViewModel: AppUpdateViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val updateState by updateViewModel.uiState.collectAsState()

    var showActiveUsersDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val playerProfileRepo = remember { RepositoryProvider.getPlayerProfileRepository(context) }
    val allProfiles by playerProfileRepo.observeProfiles().collectAsState(initial = emptyList())
    var showPlayerProfilesDialog by remember { mutableStateOf(false) }
    var editingProfileForPlayer by remember { mutableStateOf<String?>(null) }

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
                    val totalMatches = uiState.liveMatches.size + uiState.recentMatches.size + uiState.upcomingMatches.size

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = if (isWideScreen) 24.dp else 16.dp,
                            vertical = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // 1. Top Greeting & Action bar
                        item(key = "home_greeting") {
                            ModernHomeGreeting(
                                activeUsersCount = uiState.activeUsersCount,
                                isWideScreen = isWideScreen,
                                onCreateMatchClick = onNavigateToCreateMatch,
                                onActiveScorersClick = { showActiveUsersDialog = true }
                            )
                        }

                        // 2. Summary Metric Cards (4 cards)
                        item(key = "home_metric_cards") {
                            ModernHomeMetricCards(
                                totalMatches = totalMatches,
                                liveMatches = uiState.liveMatches.size,
                                completedMatches = uiState.recentMatches.size,
                                upcomingMatches = uiState.upcomingMatches.size,
                                isWideScreen = isWideScreen
                            )
                        }

                        // 3. "On the pitch" Section
                        item(key = "home_on_the_pitch") {
                            ModernHomeOnThePitchSection(
                                liveMatches = uiState.liveMatches,
                                isWideScreen = isWideScreen,
                                currentUserId = uiState.currentUserId,
                                onViewAllMatchesClick = onNavigateToScorecards,
                                onOpenMatch = { match ->
                                    if (match.scorerId == uiState.currentUserId && match.isScorable) {
                                        onNavigateToScoring(match.id)
                                    } else {
                                        onNavigateToDetails(match.id)
                                    }
                                }
                            )
                        }

                        // 4. "Recent results" Section
                        item(key = "home_recent_results") {
                            ModernHomeRecentResultsSection(
                                recentMatches = uiState.recentMatches,
                                isWideScreen = isWideScreen,
                                onSeeScorecardsClick = onNavigateToScorecards,
                                onOpenMatchDetails = { matchId -> onNavigateToDetails(matchId) }
                            )
                        }

                        // 5. Help / Rules guide if no matches exist
                        if (totalMatches == 0) {
                            item(key = "home_how_it_works") {
                                HowItWorksCard(onCreateMatchClick = onNavigateToCreateMatch)
                            }
                        }

                        // Bottom Spacer
                        item(key = "bottom_spacer") {
                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }

    // --- Active Users Presence Info Dialog ---
    if (showActiveUsersDialog) {
        ActiveUsersInfoDialog(
            activeUsersCount = uiState.activeUsersCount,
            onDismiss = { showActiveUsersDialog = false }
        )
    }

    // --- In-App Auto-Updater Dialogs ---
    val availableUpdateInfo = updateState.updateInfo
    if (updateState.showUpdateDialog && availableUpdateInfo != null) {
        AppUpdateDialog(
            updateInfo = availableUpdateInfo,
            currentVersionName = updateState.currentVersionName,
            isMandatory = updateState.isMandatory,
            downloadState = updateState.downloadState,
            onStartDownload = { updateViewModel.startDownload() },
            onInstallApk = { apkFile -> updateViewModel.installDownloadedApk(apkFile) },
            onDismiss = { updateViewModel.dismissUpdateDialog() }
        )
    }

    if (updateState.showPermissionDialog) {
        InstallPermissionDialog(
            onOpenSettings = { updateViewModel.openInstallPermissionSettings() },
            onDismiss = { updateViewModel.dismissPermissionDialog() }
        )
    }

    // --- Player Profiles Directory Dialog ---
    PlayerProfilesDirectoryDialog(
        isOpen = showPlayerProfilesDialog,
        onDismiss = { showPlayerProfilesDialog = false },
        profiles = allProfiles,
        onRequestAddProfile = { editingProfileForPlayer = it },
        onAddNewPlayer = { name ->
            coroutineScope.launch { playerProfileRepo.registerPlayerName(name) }
        }
    )

    // --- Add / Edit Profile Photo Dialog ---
    if (editingProfileForPlayer != null) {
        val editingName = editingProfileForPlayer ?: ""
        val currentProf = allProfiles.find { it.name.equals(editingName, ignoreCase = true) }
        AddProfilePhotoDialog(
            playerName = editingName,
            currentProfile = currentProf,
            onDismiss = { editingProfileForPlayer = null },
            onPhotoSelected = { uri ->
                coroutineScope.launch {
                    val saved = playerProfileRepo.saveImageFromUri(editingName, uri)
                    if (saved != null) playerProfileRepo.updateProfilePhoto(editingName, saved, null)
                    editingProfileForPlayer = null
                }
            },
            onAvatarPresetSelected = { icon ->
                coroutineScope.launch {
                    playerProfileRepo.updateProfilePhoto(editingName, null, icon)
                    editingProfileForPlayer = null
                }
            },
            onRemovePhoto = {
                coroutineScope.launch {
                    playerProfileRepo.updateProfilePhoto(editingName, null, null)
                    editingProfileForPlayer = null
                }
            }
        )
    }
}
