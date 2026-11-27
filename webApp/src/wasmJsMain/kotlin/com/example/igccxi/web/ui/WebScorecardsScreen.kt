package com.example.igccxi.web.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.shared.model.Match
import com.example.igccxi.web.theme.*

enum class MatchFilterStatus {
    ALL,
    LIVE,
    COMPLETED,
    UPCOMING
}

@Composable
fun WebScorecardsScreen(
    matches: List<Match>,
    onViewScorecard: (Match) -> Unit,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf(MatchFilterStatus.ALL) }
    var selectedDateFilter by remember { mutableStateOf("all") }

    val liveCount = matches.count { it.isLive }
    val completedCount = matches.count { it.isCompleted }
    val upcomingCount = matches.count { it.isUpcoming }

    val filteredMatches = matches.filter { match ->
        val statusMatches = when (selectedStatus) {
            MatchFilterStatus.ALL -> true
            MatchFilterStatus.LIVE -> match.isLive
            MatchFilterStatus.COMPLETED -> match.isCompleted
            MatchFilterStatus.UPCOMING -> match.isUpcoming
        }
        val searchMatches = searchQuery.isEmpty() ||
                match.teamA.contains(searchQuery, ignoreCase = true) ||
                match.teamB.contains(searchQuery, ignoreCase = true) ||
                match.tournament.contains(searchQuery, ignoreCase = true)

        val dateMatches = when (selectedDateFilter) {
            "today" -> match.date.equals("Today", ignoreCase = true)
            "tomorrow" -> match.date.equals("Tomorrow", ignoreCase = true)
            else -> true
        }

        statusMatches && searchMatches && dateMatches
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 16.dp else 20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "The scorebook",
                    fontSize = if (isCompact) 22.sp else 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateDark,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Find a match. Relive every moment.",
                    fontSize = if (isCompact) 13.sp else 14.sp,
                    color = SlateMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Text(
                text = "${matches.size} matches",
                fontSize = 12.sp,
                color = SlateMuted
            )
        }

        // Search & Date Filter Bar
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search teams, tournaments or matches", fontSize = 13.sp, color = SlateMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestPrimary,
                        unfocusedBorderColor = SlateBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateButton(label = "All dates", isSelected = selectedDateFilter == "all", onClick = { selectedDateFilter = "all" })
                    DateButton(label = "Today", isSelected = selectedDateFilter == "today", onClick = { selectedDateFilter = "today" })
                    DateButton(label = "Tomorrow", isSelected = selectedDateFilter == "tomorrow", onClick = { selectedDateFilter = "tomorrow" })
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search teams, tournaments or matches", fontSize = 13.sp, color = SlateMuted) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestPrimary,
                        unfocusedBorderColor = SlateBorder
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DateButton(label = "All dates", isSelected = selectedDateFilter == "all", onClick = { selectedDateFilter = "all" })
                    DateButton(label = "Today", isSelected = selectedDateFilter == "today", onClick = { selectedDateFilter = "today" })
                    DateButton(label = "Tomorrow", isSelected = selectedDateFilter == "tomorrow", onClick = { selectedDateFilter = "tomorrow" })
                }
            }
        }

        // Status Filter Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .border(width = 1.dp, color = Color(0xFFF1F5F9))
                .padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 18.dp else 28.dp)
        ) {
            StatusTab(label = "All matches", count = matches.size, isSelected = selectedStatus == MatchFilterStatus.ALL, onClick = { selectedStatus = MatchFilterStatus.ALL })
            StatusTab(label = "Live", count = liveCount, isSelected = selectedStatus == MatchFilterStatus.LIVE, onClick = { selectedStatus = MatchFilterStatus.LIVE })
            StatusTab(label = "Completed", count = completedCount, isSelected = selectedStatus == MatchFilterStatus.COMPLETED, onClick = { selectedStatus = MatchFilterStatus.COMPLETED })
            StatusTab(label = "Upcoming", count = upcomingCount, isSelected = selectedStatus == MatchFilterStatus.UPCOMING, onClick = { selectedStatus = MatchFilterStatus.UPCOMING })
        }

        // Matches Grid (1 column on mobile, 2 columns on PC)
        if (filteredMatches.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(text = "No matches found.", fontSize = 13.sp, color = SlateMuted)
                }
            }
        } else if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (match in filteredMatches) {
                    ScorecardMatchCard(
                        match = match,
                        onViewScorecard = onViewScorecard,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val chunkedMatches = filteredMatches.chunked(2)
                for (pair in chunkedMatches) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ScorecardMatchCard(
                            match = pair[0],
                            onViewScorecard = onViewScorecard,
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            ScorecardMatchCard(
                                match = pair[1],
                                onViewScorecard = onViewScorecard,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Text(
            text = "Showing ${filteredMatches.size} of ${matches.size} matches",
            fontSize = 12.sp,
            color = SlateMuted,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun ScorecardMatchCard(
    match: Match,
    onViewScorecard: (Match) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onViewScorecard(match) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when {
                        match.isLive -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(LiveGreenBg)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = "• LIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = LiveGreenText)
                            }
                        }
                        match.isCompleted -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = "COMPLETED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = "UPCOMING", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                            }
                        }
                    }
                    Text(text = match.format, fontSize = 11.sp, color = SlateMuted)
                }

                Text(
                    text = if (match.time.isNotEmpty()) "${match.date} • ${match.time}" else match.date,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SlateMuted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = match.teamA,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    if (match.isUpcoming) {
                        Text(text = "—", fontSize = 14.sp, color = SlateMuted)
                    } else {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "${match.innings1.totalRuns}/${match.innings1.wickets}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = SlateDark)
                            Text(text = "${match.innings1.oversFormatted} ov", fontSize = 11.sp, color = SlateMuted)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = match.teamB,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    if (match.isUpcoming) {
                        Text(text = "—", fontSize = 14.sp, color = SlateMuted)
                    } else {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val runs = match.innings2?.totalRuns ?: 0
                            val wkts = match.innings2?.wickets ?: 0
                            val ovs = match.innings2?.oversFormatted ?: "0.0"
                            Text(text = "$runs/$wkts", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = if (match.isLive) ForestPrimary else SlateDark)
                            Text(text = "$ovs ov", fontSize = 11.sp, color = SlateMuted)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.targetStatement,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (match.isLive || match.isCompleted) ForestPrimary else SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(text = "↗", fontSize = 14.sp, color = ForestPrimary)
            }
        }
    }
}

@Composable
private fun DateButton(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) ForestPrimary else Color.White)
            .border(1.dp, if (isSelected) ForestPrimary else SlateBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) Color.White else SlateDark
        )
    }
}

@Composable
private fun StatusTab(label: String, count: Int, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(bottom = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) ForestPrimary else SlateMuted
            )
            Text(
                text = count.toString().padStart(2, '0'),
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
            )
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .height(2.5.dp)
                    .width(40.dp)
                    .background(ForestPrimary)
            )
        }
    }
}
