package com.example.igccxi.screens.history.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.domain.model.Match
import com.example.igccxi.domain.model.MatchStatus
import com.example.igccxi.screens.history.ScorecardFilter
import com.example.igccxi.ui.theme.CricketGreenPrimary
import com.example.igccxi.ui.theme.IgccCardBorder
import com.example.igccxi.ui.theme.IgccCardWhite
import com.example.igccxi.ui.theme.IgccTextMuted
import com.example.igccxi.ui.theme.IgccTextPrimary
import com.example.igccxi.ui.theme.IgccTextSecondary
import com.example.igccxi.ui.theme.StatusCompletedBg
import com.example.igccxi.ui.theme.StatusCompletedText
import com.example.igccxi.ui.theme.StatusLiveBg
import com.example.igccxi.ui.theme.StatusLiveDot
import com.example.igccxi.ui.theme.StatusLiveText
import com.example.igccxi.ui.theme.StatusUpcomingBg
import com.example.igccxi.ui.theme.StatusUpcomingText

/**
 * Modern Search bar with rounded shape matching the mockups.
 */
@Composable
fun ModernScorecardSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        placeholder = {
            Text(
                text = "Search teams, tournaments or matches",
                fontSize = 13.sp,
                color = IgccTextMuted
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = IgccTextSecondary,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChanged("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear",
                        tint = IgccTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = IgccCardWhite,
            unfocusedContainerColor = IgccCardWhite,
            focusedBorderColor = CricketGreenPrimary,
            unfocusedBorderColor = IgccCardBorder,
            focusedTextColor = IgccTextPrimary,
            unfocusedTextColor = IgccTextPrimary
        ),
        singleLine = true,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
    )
}

/**
 * Date Filter Pills: "All dates", "Today", "Tomorrow", "📅 Calendar ▾"
 */
@Composable
fun ModernDateFilterPills(
    selectedDate: String,
    todayDate: String,
    tomorrowDate: String,
    onDateSelected: (String) -> Unit,
    onCalendarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // "All dates" pill
        val isAllDates = selectedDate.isEmpty()
        DatePill(
            label = "All dates",
            isSelected = isAllDates,
            onClick = { onDateSelected("") }
        )

        // "Today" pill
        val isToday = selectedDate == todayDate && selectedDate.isNotEmpty()
        DatePill(
            label = "Today",
            isSelected = isToday,
            onClick = { onDateSelected(todayDate) }
        )

        // "Tomorrow" pill
        val isTomorrow = selectedDate == tomorrowDate && selectedDate.isNotEmpty()
        DatePill(
            label = "Tomorrow",
            isSelected = isTomorrow,
            onClick = { onDateSelected(tomorrowDate) }
        )

        // "Calendar" pill with icon
        val isOtherCustomDate = !isAllDates && !isToday && !isTomorrow
        Surface(
            onClick = onCalendarClick,
            shape = RoundedCornerShape(50),
            color = if (isOtherCustomDate) CricketGreenPrimary else IgccCardWhite,
            border = BorderStroke(1.dp, if (isOtherCustomDate) CricketGreenPrimary else IgccCardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Calendar",
                    tint = if (isOtherCustomDate) Color.White else IgccTextSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isOtherCustomDate) selectedDate else "Calendar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOtherCustomDate) Color.White else IgccTextPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isOtherCustomDate) Color.White else IgccTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DatePill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (isSelected) CricketGreenPrimary else IgccCardWhite,
        border = BorderStroke(1.dp, if (isSelected) CricketGreenPrimary else IgccCardBorder)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else IgccTextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

/**
 * Status Filter Segmented Bar: "All matches 48", "Live 02", "Completed 36", "Upcoming 10"
 */
@Composable
fun ModernStatusSegmentBar(
    selectedFilter: ScorecardFilter,
    totalCount: Int,
    liveCount: Int,
    completedCount: Int,
    upcomingCount: Int,
    onFilterSelected: (ScorecardFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFFF3F7F5),
        border = BorderStroke(1.dp, IgccCardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusSegmentItem(
                title = "All",
                count = totalCount,
                isSelected = selectedFilter == ScorecardFilter.ALL,
                onClick = { onFilterSelected(ScorecardFilter.ALL) },
                modifier = Modifier.weight(0.85f)
            )
            StatusSegmentItem(
                title = "Live",
                count = liveCount,
                isSelected = selectedFilter == ScorecardFilter.LIVE,
                onClick = { onFilterSelected(ScorecardFilter.LIVE) },
                modifier = Modifier.weight(0.85f)
            )
            StatusSegmentItem(
                title = "Completed",
                count = completedCount,
                isSelected = selectedFilter == ScorecardFilter.COMPLETED,
                onClick = { onFilterSelected(ScorecardFilter.COMPLETED) },
                modifier = Modifier.weight(1.15f)
            )
            StatusSegmentItem(
                title = "Upcoming",
                count = upcomingCount,
                isSelected = selectedFilter == ScorecardFilter.UPCOMING,
                onClick = { onFilterSelected(ScorecardFilter.UPCOMING) },
                modifier = Modifier.weight(1.15f)
            )
        }
    }
}

@Composable
private fun StatusSegmentItem(
    title: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (isSelected) IgccCardWhite else Color.Transparent,
        shadowElevation = if (isSelected) 1.dp else 0.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) CricketGreenPrimary else IgccTextSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (count < 10) "0$count" else "$count",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) CricketGreenPrimary else IgccTextMuted
            )
        }
    }
}

/**
 * Modern Unified Match Card for the Scorebook.
 * Renders Live, Completed, and Upcoming states seamlessly.
 */
@Composable
fun ModernScorecardMatchCard(
    match: Match,
    onClick: () -> Unit,
    onSharePdf: (() -> Unit)? = null,
    onDeleteMatch: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isLive = match.status == MatchStatus.INNINGS_1 ||
            match.status == MatchStatus.INNINGS_BREAK ||
            match.status == MatchStatus.INNINGS_2
    val isCompleted = match.status == MatchStatus.COMPLETED
    val isUpcoming = match.status == MatchStatus.NOT_STARTED

    val inn1 = match.innings1
    val inn2 = match.innings2

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = IgccCardWhite,
        border = BorderStroke(1.dp, IgccCardBorder),
        shadowElevation = 0.5.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Status Chip + Tournament Tag + Date/Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        isLive -> {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StatusLiveBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(StatusLiveDot)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "LIVE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = StatusLiveText
                                    )
                                }
                            }
                        }
                        isCompleted -> {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StatusCompletedBg
                            ) {
                                Text(
                                    text = "COMPLETED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusCompletedText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        isUpcoming -> {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StatusUpcomingBg
                            ) {
                                Text(
                                    text = "UPCOMING",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusUpcomingText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Premier League • Match ${match.id.takeLast(2).ifBlank { "01" }}",
                        fontSize = 11.sp,
                        color = IgccTextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = if (isLive) "Today • 4:30 PM" else match.date.ifBlank { "Recent" },
                    fontSize = 11.sp,
                    color = IgccTextMuted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scores Display
            // Team A Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.teamA.ifBlank { "Team A" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IgccTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isUpcoming) {
                    Text(
                        text = "—",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted
                    )
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${inn1.totalRuns}/${inn1.wickets}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = IgccTextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${inn1.oversFormatted} ov",
                            fontSize = 11.sp,
                            color = IgccTextSecondary,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Team B Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.teamB.ifBlank { "Team B" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IgccTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isUpcoming) {
                    Text(
                        text = "—",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted
                    )
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (inn2 != null && match.currentInningsNumber >= 2) "${inn2.totalRuns}/${inn2.wickets}" else if (isCompleted && inn2 != null) "${inn2.totalRuns}/${inn2.wickets}" else "—",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isLive) CricketGreenPrimary else IgccTextPrimary
                        )
                        if (inn2 != null && (match.currentInningsNumber >= 2 || isCompleted)) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${inn2.oversFormatted} ov",
                                fontSize = 11.sp,
                                color = IgccTextSecondary,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Row: Result / Situation / Venue + Arrow ↗
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val footerText = when {
                    isLive -> {
                        if (match.currentInningsNumber == 2 && match.target != null && inn2 != null) {
                            val needed = match.target - inn2.totalRuns
                            val ballsLeft = (match.totalOvers * 6) - inn2.totalLegalBalls
                            if (needed > 0 && ballsLeft > 0) "${match.teamB} need $needed runs in $ballsLeft balls" else "Innings 2 underway"
                        } else {
                            "${match.teamA} batting • Overs ${inn1.oversFormatted}"
                        }
                    }
                    isCompleted -> match.result.ifBlank { "Match completed" }
                    else -> "Greenfield Ground • Toss at 4:00 PM"
                }

                Text(
                    text = footerText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isLive) CricketGreenPrimary else IgccTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onSharePdf != null && !isUpcoming) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = "Share PDF",
                            tint = IgccTextSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable(onClick = onSharePdf)
                        )
                    }
                    if (onDeleteMatch != null) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Match",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable(onClick = onDeleteMatch)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.NorthEast,
                        contentDescription = "Open",
                        tint = CricketGreenPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
