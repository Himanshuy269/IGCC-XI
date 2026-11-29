package com.example.igccxi.screens.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.igccxi.data.repository.RepositoryProvider
import com.example.igccxi.domain.model.MatchStatus
import com.example.igccxi.domain.usecase.DeleteMatchUseCase
import com.example.igccxi.domain.usecase.GetCurrentUserIdUseCase
import com.example.igccxi.domain.usecase.GetMatchesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * ====================================================================================
 * PRESENTATION LAYER: MVVM / MVI VIEWMODEL
 * ====================================================================================
 *
 * [MatchHistoryViewModel] manages the match history, scorecard filtering, and search state.
 *
 * JUNIOR DEVELOPER NOTE ON REACTIVE COMBINE & STATEIN:
 * - Instead of manually updating UI state in separate callback listeners, we use [combine].
 * - Whenever ANY stream emits (new matches, new search text, filter changes), [combine]
 *   re-computes the single source of truth [MatchHistoryUiState].
 * - [.flowOn(Dispatchers.Default)] runs the filtering & distinct date calculation off the main thread.
 * - [.stateIn(SharingStarted.WhileSubscribed(5000))] automatically stops collecting 5 seconds
 *   after the user navigates away (e.g. screen rotation, going home), saving battery and memory!
 */
class MatchHistoryViewModel @JvmOverloads constructor(
    application: Application,
    private val getMatchesUseCase: GetMatchesUseCase = RepositoryProvider.provideGetMatchesUseCase(application),
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase = RepositoryProvider.provideGetCurrentUserIdUseCase(application),
    private val deleteMatchUseCase: DeleteMatchUseCase = RepositoryProvider.provideDeleteMatchUseCase(application)
) : AndroidViewModel(application) {

    private val _selectedDate = MutableStateFlow("")
    private val _searchQuery = MutableStateFlow("")
    private val _statusFilter = MutableStateFlow(ScorecardFilter.ALL)
    private val _userId = MutableStateFlow("")

    private val todayFormatted: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    private val yesterdayFormatted: String = run {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }

    init {
        viewModelScope.launch {
            try {
                _userId.value = getCurrentUserIdUseCase()
            } catch (_: Exception) {
            }
        }
    }

    val uiState: StateFlow<MatchHistoryUiState> = combine(
        getMatchesUseCase(),
        _selectedDate,
        _searchQuery,
        _statusFilter,
        _userId
    ) { allMatches, date, query, statusFilter, uid ->
        val dates = allMatches.map { it.date }.filter { it.isNotEmpty() }.distinct().sortedDescending()
        val dateCounts = allMatches
            .map { it.date.trim() }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()

        val liveCount = allMatches.count {
            it.status == MatchStatus.INNINGS_1 ||
            it.status == MatchStatus.INNINGS_BREAK ||
            it.status == MatchStatus.INNINGS_2
        }
        val completedCount = allMatches.count { it.status == MatchStatus.COMPLETED }
        val upcomingCount = allMatches.count { it.status == MatchStatus.NOT_STARTED }

        val filtered = allMatches.filter { match ->
            val matchesDate = date.isEmpty() || match.date == date
            val matchesSearch = query.trim().isEmpty() ||
                    match.teamA.contains(query.trim(), ignoreCase = true) ||
                    match.teamB.contains(query.trim(), ignoreCase = true) ||
                    match.id.contains(query.trim(), ignoreCase = true)
            val matchesStatus = when (statusFilter) {
                ScorecardFilter.ALL -> true
                ScorecardFilter.LIVE -> match.status == MatchStatus.INNINGS_1 ||
                        match.status == MatchStatus.INNINGS_BREAK ||
                        match.status == MatchStatus.INNINGS_2
                ScorecardFilter.COMPLETED -> match.status == MatchStatus.COMPLETED
                ScorecardFilter.UPCOMING -> match.status == MatchStatus.NOT_STARTED
            }
            matchesDate && matchesSearch && matchesStatus
        }

        MatchHistoryUiState(
            matches = filtered,
            totalMatchesCount = allMatches.size,
            liveMatchesCount = liveCount,
            completedMatchesCount = completedCount,
            upcomingMatchesCount = upcomingCount,
            selectedFilter = statusFilter,
            selectedDate = date,
            searchQuery = query,
            availableDates = dates,
            matchDatesWithCounts = dateCounts,
            todayDate = todayFormatted,
            yesterdayDate = yesterdayFormatted,
            currentUserId = uid,
            isLoading = false
        )
    }
        .flowOn(Dispatchers.Default) // Offload filtering and sorting away from the Android UI thread
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MatchHistoryUiState(
                todayDate = todayFormatted,
                yesterdayDate = yesterdayFormatted,
                isLoading = true
            )
        )

    fun onStatusFilterSelected(filter: ScorecardFilter) {
        _statusFilter.value = filter
    }

    fun onDateSelected(date: String) {
        _selectedDate.value = date
    }

    fun onClearDateFilter() {
        _selectedDate.value = ""
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onClearAllFilters() {
        _selectedDate.value = ""
        _searchQuery.value = ""
        _statusFilter.value = ScorecardFilter.ALL
    }

    fun deleteMatch(matchId: String) {
        viewModelScope.launch {
            try {
                deleteMatchUseCase(matchId)
            } catch (_: Exception) {
            }
        }
    }
}
