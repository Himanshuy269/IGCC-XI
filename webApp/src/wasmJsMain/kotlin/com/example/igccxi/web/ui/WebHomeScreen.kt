package com.example.igccxi.web.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.shared.model.Match
import com.example.igccxi.web.theme.*

@Composable
fun WebHomeScreen(
    matches: List<Match>,
    onViewScorecard: (Match) -> Unit,
    onNavigateToScorecards: () -> Unit,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val liveMatches = matches.filter { it.isLive }
    val completedMatches = matches.filter { it.isCompleted }
    val upcomingMatches = matches.filter { it.isUpcoming }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 18.dp else 24.dp)
    ) {
        // Top Greeting Banner
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Good evening, cricket lovers",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateDark,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Every ball. Every run. All in one place.",
                    fontSize = 13.sp,
                    color = SlateMuted
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9999.dp))
                        .background(Color.White)
                        .border(1.dp, SlateBorder, RoundedCornerShape(9999.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SEASON 2025",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Good evening, cricket lovers",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateDark,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Every ball. Every run. All in one place.",
                        fontSize = 14.sp,
                        color = SlateMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9999.dp))
                        .background(Color.White)
                        .border(1.dp, SlateBorder, RoundedCornerShape(9999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "SEASON 2025",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // 4 Metric Stat Cards (2x2 on mobile, 4-in-row on PC)
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "Total matches",
                        value = matches.size.toString().padStart(2, '0'),
                        subtitle = "This season",
                        isCompact = true,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Live ongoing",
                        value = liveMatches.size.toString().padStart(2, '0'),
                        subtitle = "On the field now",
                        badgeText = "LIVE",
                        isCompact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "Completed",
                        value = completedMatches.size.toString().padStart(2, '0'),
                        subtitle = "Scorebook",
                        isCompact = true,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Upcoming",
                        value = upcomingMatches.size.toString().padStart(2, '0'),
                        subtitle = "Scheduled",
                        isCompact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MetricCard(
                    title = "Total matches",
                    value = matches.size.toString().padStart(2, '0'),
                    subtitle = "This season",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Live ongoing",
                    value = liveMatches.size.toString().padStart(2, '0'),
                    subtitle = "On the field now",
                    badgeText = "LIVE",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Completed",
                    value = completedMatches.size.toString().padStart(2, '0'),
                    subtitle = "Stories in the scorebook",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Upcoming",
                    value = upcomingMatches.size.toString().padStart(2, '0'),
                    subtitle = "More cricket, more moments",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section: On the pitch
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "On the pitch",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark
                    )
                    Text(
                        text = "${liveMatches.size} live",
                        fontSize = 12.sp,
                        color = SlateMuted
                    )
                }

                Text(
                    text = "View all ↗",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestPrimary,
                    modifier = Modifier.clickable { onNavigateToScorecards() }
                )
            }

            val primaryLive = liveMatches.firstOrNull() ?: matches.firstOrNull()
            val secondaryLive = liveMatches.getOrNull(1)

            if (primaryLive == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No matches recorded yet. Create a match in the IGCC XI Android app!",
                            fontSize = 13.sp,
                            color = SlateMuted
                        )
                    }
                }
            } else if (isCompact) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeaturedLiveMatchCard(
                        match = primaryLive,
                        onViewScorecard = onViewScorecard,
                        isCompact = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    secondaryLive?.let { match ->
                        CompactLiveMatchCard(
                            match = match,
                            onViewScorecard = onViewScorecard,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FeaturedLiveMatchCard(
                        match = primaryLive,
                        onViewScorecard = onViewScorecard,
                        isCompact = false,
                        modifier = Modifier.weight(2f)
                    )
                    secondaryLive?.let { match ->
                        CompactLiveMatchCard(
                            match = match,
                            onViewScorecard = onViewScorecard,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Section: Recent Results
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent results",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateDark
                )
                Text(
                    text = "See scorecards ↗",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestPrimary,
                    modifier = Modifier.clickable { onNavigateToScorecards() }
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (completedMatches.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            Text(text = "No completed matches yet.", fontSize = 13.sp, color = SlateMuted)
                        }
                    } else if (isCompact) {
                        // Mobile-friendly stacked result items
                        completedMatches.take(5).forEach { match ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onViewScorecard(match) }
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${match.teamA} vs ${match.teamB}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SlateDark
                                    )
                                    Text(text = match.format, fontSize = 11.sp, color = SlateMuted)
                                }
                                Text(
                                    text = match.result.ifEmpty { "Match completed" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForestPrimary
                                )
                                Text(text = match.date, fontSize = 11.sp, color = SlateMuted)
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    } else {
                        // Desktop Table
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC))
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Text(text = "MATCH", modifier = Modifier.weight(2f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                            Text(text = "RESULT", modifier = Modifier.weight(2f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                            Text(text = "DATE", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                            Text(text = "FORMAT", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        completedMatches.take(5).forEach { match ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onViewScorecard(match) }
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${match.teamA} vs ${match.teamB}",
                                    modifier = Modifier.weight(2f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateDark
                                )
                                Text(
                                    text = match.result.ifEmpty { "Match completed" },
                                    modifier = Modifier.weight(2f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForestPrimary
                                )
                                Text(
                                    text = match.date,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 12.sp,
                                    color = SlateMuted
                                )
                                Text(
                                    text = match.format,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 12.sp,
                                    color = SlateMuted
                                )
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedLiveMatchCard(
    match: Match,
    onViewScorecard: (Match) -> Unit,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(if (isCompact) 16.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9999.dp))
                            .background(LiveGreenBg)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(LiveGreen))
                            Text(
                                text = if (match.isLive) "LIVE" else match.status.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = LiveGreenText
                            )
                        }
                    }
                    Text(
                        text = match.tournament,
                        fontSize = 11.sp,
                        color = SlateMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = match.format,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.teamA,
                        fontSize = if (isCompact) 13.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "${match.innings1.totalRuns}/${match.innings1.wickets}",
                            fontSize = if (isCompact) 22.sp else 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SlateDark
                        )
                        Text(
                            text = "${match.innings1.oversFormatted} ov",
                            fontSize = 11.sp,
                            color = SlateMuted,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                Text(
                    text = "VS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFCBD5E1),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = match.teamB,
                        fontSize = if (isCompact) 13.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "${match.innings2?.totalRuns ?: 0}/${match.innings2?.wickets ?: 0}",
                            fontSize = if (isCompact) 22.sp else 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ForestPrimary
                        )
                        Text(
                            text = "${match.innings2?.oversFormatted ?: "0.0"} ov",
                            fontSize = 11.sp,
                            color = SlateMuted,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFF1F5F9))

            if (isCompact) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text(
                            text = match.targetStatement,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestPrimary
                        )
                        Text(
                            text = "CRR ${match.currentInnings.currentRunRateFormatted}" +
                                (match.requiredRunRateFormatted?.let { " • RRR $it" } ?: ""),
                            fontSize = 11.sp,
                            color = SlateMuted,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Button(
                        onClick = { onViewScorecard(match) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Live scorecard ↗",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = match.targetStatement,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestPrimary
                        )
                        Text(
                            text = "CRR ${match.currentInnings.currentRunRateFormatted}" +
                                (match.requiredRunRateFormatted?.let { " • RRR $it" } ?: ""),
                            fontSize = 11.sp,
                            color = SlateMuted,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Button(
                        onClick = { onViewScorecard(match) },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Live scorecard ↗",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactLiveMatchCard(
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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9999.dp))
                            .background(LiveGreenBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = "• LIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = LiveGreenText)
                    }
                    Text(text = match.format, fontSize = 11.sp, color = SlateMuted)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = match.teamA, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        Text(text = "${match.innings1.oversFormatted} ov", fontSize = 11.sp, color = SlateMuted)
                    }
                    Text(
                        text = "${match.innings1.totalRuns}/${match.innings1.wickets}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateDark
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = match.teamB, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        Text(text = "${match.innings2?.oversFormatted ?: "0.0"} ov", fontSize = 11.sp, color = SlateMuted)
                    }
                    Text(
                        text = "${match.innings2?.totalRuns ?: 0}/${match.innings2?.wickets ?: 0}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestPrimary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.targetStatement,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = "Open ↗",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestPrimary
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    badgeText: String? = null
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(if (isCompact) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(LiveGreenBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = badgeText, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = LiveGreenText)
                    }
                }
            }

            if (isCompact) {
                Text(
                    text = value,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateDark
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = value,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateDark
                    )
                    Text(
                        text = subtitle,
                        fontSize = 10.sp,
                        color = SlateMuted,
                        modifier = Modifier.padding(bottom = 4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
