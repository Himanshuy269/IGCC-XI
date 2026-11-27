package com.example.igccxi.screens.history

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.igccxi.data.repository.RepositoryProvider
import com.example.igccxi.domain.PdfScorecardExporter
import com.example.igccxi.domain.model.Match
import com.example.igccxi.screens.history.components.ModernDateFilterPills
import com.example.igccxi.screens.history.components.ModernScorecardMatchCard
import com.example.igccxi.screens.history.components.ModernScorecardSearchBar
import com.example.igccxi.screens.history.components.ModernStatusSegmentBar
import com.example.igccxi.screens.updater.AppUpdateViewModel
import com.example.igccxi.ui.components.AddProfilePhotoDialog
import com.example.igccxi.ui.components.IgccAppHeader
import com.example.igccxi.ui.components.PlayerProfilesDirectoryDialog
import com.example.igccxi.ui.theme.IgccTextMuted
import com.example.igccxi.ui.theme.IgccTextPrimary
import com.example.igccxi.ui.theme.IgccTextSecondary
import com.example.igccxi.ui.theme.igccAppBackground
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchHistoryScreen(
    canNavigateBack: Boolean = false,
    onNavigateBack: (() -> Unit)? = null,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToScoring: ((String) -> Unit)? = null,
    viewModel: MatchHistoryViewModel = viewModel(),
    updateViewModel: AppUpdateViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    var matchToDelete by remember { mutableStateOf<Match?>(null) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val playerProfileRepo = remember { RepositoryProvider.getPlayerProfileRepository(context) }
    val allProfiles by playerProfileRepo.observeProfiles().collectAsState(initial = emptyList())
    var showPlayerProfilesDialog by remember { mutableStateOf(false) }
    var editingProfileForPlayer by remember { mutableStateOf<String?>(null) }

    // Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                            calendar.timeInMillis = utcMillis
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            val formattedDate = sdf.format(calendar.time)
                            viewModel.onDateSelected(formattedDate)
                        }
                    }
                ) {
                    Text("Select Date", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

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
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = if (isWideScreen) 24.dp else 16.dp,
                            vertical = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Header Title & Subtitle
                        item(key = "scorecards_header") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Text(
                                        text = "The scorebook",
                                        fontSize = if (isWideScreen) 28.sp else 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = IgccTextPrimary,
                                        letterSpacing = (-0.5).sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Find a match. Relive every moment.",
                                        fontSize = 13.sp,
                                        color = IgccTextSecondary
                                    )
                                }

                                Text(
                                    text = "${uiState.totalMatchesCount} matches this season",
                                    fontSize = 11.sp,
                                    color = IgccTextSecondary,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

                        // 2. Search Bar
                        item(key = "scorecards_search") {
                            ModernScorecardSearchBar(
                                query = uiState.searchQuery,
                                onQueryChanged = viewModel::onSearchQueryChanged
                            )
                        }

                        // 3. Date Filter Pills
                        item(key = "scorecards_date_pills") {
                            ModernDateFilterPills(
                                selectedDate = uiState.selectedDate,
                                todayDate = uiState.todayDate,
                                tomorrowDate = uiState.tomorrowDate,
                                onDateSelected = viewModel::onDateSelected,
                                onCalendarClick = { showDatePicker = true }
                            )
                        }

                        // 4. Status Segment Bar
                        item(key = "scorecards_status_bar") {
                            ModernStatusSegmentBar(
                                selectedFilter = uiState.selectedFilter,
                                totalCount = uiState.totalMatchesCount,
                                liveCount = uiState.liveMatchesCount,
                                completedCount = uiState.completedMatchesCount,
                                upcomingCount = uiState.upcomingMatchesCount,
                                onFilterSelected = viewModel::onStatusFilterSelected
                            )
                        }

                        // 5. Match Cards List / Grid
                        if (uiState.matches.isEmpty()) {
                            item(key = "empty_matches") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "No matches found",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = IgccTextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Try clearing search filters or selecting all dates",
                                            fontSize = 12.sp,
                                            color = IgccTextSecondary
                                        )
                                    }
                                }
                            }
                        } else {
                            if (isWideScreen) {
                                // 2 items per row in wide layout
                                val chunkedMatches = uiState.matches.chunked(2)
                                items(chunkedMatches, key = { row -> row.first().id }) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        val match1 = pair[0]
                                        ModernScorecardMatchCard(
                                            match = match1,
                                            onClick = {
                                                if (match1.isScorable && match1.scorerId == uiState.currentUserId && onNavigateToScoring != null) {
                                                    onNavigateToScoring(match1.id)
                                                } else {
                                                    onNavigateToDetails(match1.id)
                                                }
                                            },
                                            onSharePdf = { PdfScorecardExporter.generateAndSharePdf(context, match1) },
                                            onDeleteMatch = if (match1.scorerId == uiState.currentUserId) {
                                                { matchToDelete = match1 }
                                            } else null,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (pair.size > 1) {
                                            val match2 = pair[1]
                                            ModernScorecardMatchCard(
                                                match = match2,
                                                onClick = {
                                                    if (match2.isScorable && match2.scorerId == uiState.currentUserId && onNavigateToScoring != null) {
                                                        onNavigateToScoring(match2.id)
                                                    } else {
                                                        onNavigateToDetails(match2.id)
                                                    }
                                                },
                                                onSharePdf = { PdfScorecardExporter.generateAndSharePdf(context, match2) },
                                                onDeleteMatch = if (match2.scorerId == uiState.currentUserId) {
                                                    { matchToDelete = match2 }
                                                } else null,
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                // Single item per row on mobile
                                items(uiState.matches, key = { it.id }) { match ->
                                    ModernScorecardMatchCard(
                                        match = match,
                                        onClick = {
                                            if (match.isScorable && match.scorerId == uiState.currentUserId && onNavigateToScoring != null) {
                                                onNavigateToScoring(match.id)
                                            } else {
                                                onNavigateToDetails(match.id)
                                            }
                                        },
                                        onSharePdf = { PdfScorecardExporter.generateAndSharePdf(context, match) },
                                        onDeleteMatch = if (match.scorerId == uiState.currentUserId) {
                                            { matchToDelete = match }
                                        } else null
                                    )
                                }
                            }
                        }

                        // 6. Footer Note: "Showing X of Y matches"
                        item(key = "scorecards_footer") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Showing ${uiState.matches.size} of ${uiState.totalMatchesCount} matches",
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

    // --- Delete Match Confirmation Dialog ---
    matchToDelete?.let { targetMatch ->
        AlertDialog(
            onDismissRequest = { matchToDelete = null },
            title = {
                Text(
                    text = "Delete Match?",
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete ${targetMatch.teamA} vs ${targetMatch.teamB}? This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMatch(targetMatch.id)
                        matchToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { matchToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
