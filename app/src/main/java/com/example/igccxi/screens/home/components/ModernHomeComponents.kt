package com.example.igccxi.screens.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.igccxi.ui.theme.CricketGold
import com.example.igccxi.ui.theme.CricketGreenPrimary
import com.example.igccxi.ui.theme.CricketSuccessGreen
import com.example.igccxi.ui.theme.IgccCardBorder
import com.example.igccxi.ui.theme.IgccCardWhite
import com.example.igccxi.ui.theme.IgccDivider
import com.example.igccxi.ui.theme.IgccTextMuted
import com.example.igccxi.ui.theme.IgccTextPrimary
import com.example.igccxi.ui.theme.IgccTextSecondary
import com.example.igccxi.ui.theme.StatusLiveBg
import com.example.igccxi.ui.theme.StatusLiveDot
import com.example.igccxi.ui.theme.StatusLiveText
import java.util.Calendar
import java.util.Locale

/**
 * Top Greeting section matching the design mockups.
 */
@Composable
fun ModernHomeGreeting(
    activeUsersCount: Int,
    isWideScreen: Boolean,
    onCreateMatchClick: () -> Unit,
    onActiveScorersClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = rememberTimeGreeting()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = greeting,
                    fontSize = if (isWideScreen) 30.sp else 24.sp,
                    fontWeight = FontWeight.Black,
                    color = IgccTextPrimary,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Every ball. Every run. All in one place.",
                    fontSize = 13.sp,
                    color = IgccTextSecondary
                )
            }

            if (isWideScreen) {
                // Season tag
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, IgccCardBorder)
                ) {
                    Text(
                        text = "SEASON 2025",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // On mobile: Show the "+ Create match" button and "128 active scorers" pill
        if (!isWideScreen) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // "+ Create match" button
                Button(
                    onClick = onCreateMatchClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CricketGreenPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Create match",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                // Active Scorers pill
                Surface(
                    onClick = onActiveScorersClick,
                    shape = RoundedCornerShape(50),
                    color = IgccCardWhite,
                    border = BorderStroke(1.dp, IgccCardBorder),
                    modifier = Modifier.height(42.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(CricketSuccessGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (activeUsersCount == 1) "1 active user" else "$activeUsersCount active users",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = IgccTextPrimary
                        )
                    }
                }
            }
        }
    }
}

/**
 * 4 Metrics Summary Cards.
 * Shows 4 cards in 1 row on wide screen, or 2x2 grid on mobile.
 */
@Composable
fun ModernHomeMetricCards(
    totalMatches: Int,
    liveMatches: Int,
    completedMatches: Int,
    upcomingMatches: Int,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier
) {
    if (isWideScreen) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MetricCard(
                title = "Total matches",
                value = "$totalMatches",
                subtitle = "This season",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Live ongoing",
                value = String.format(Locale.US, "%02d", liveMatches),
                subtitle = "On the field now",
                hasLiveBadge = true,
                valueColor = CricketGreenPrimary,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Completed",
                value = "$completedMatches",
                subtitle = "Stories in the scorebook",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Upcoming",
                value = "$upcomingMatches",
                subtitle = "More cricket, more moments",
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "Total matches",
                    value = "$totalMatches",
                    subtitle = "This season",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Live ongoing",
                    value = String.format(Locale.US, "%02d", liveMatches),
                    subtitle = "On the field now",
                    hasLiveBadge = true,
                    valueColor = CricketGreenPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "Completed",
                    value = "$completedMatches",
                    subtitle = "In the scorebook",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Upcoming",
                    value = "$upcomingMatches",
                    subtitle = "More moments ahead",
                    modifier = Modifier.weight(1f)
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
    hasLiveBadge: Boolean = false,
    valueColor: Color = IgccTextPrimary
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = IgccCardWhite,
        border = BorderStroke(1.dp, IgccCardBorder),
        shadowElevation = 0.5.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = IgccTextSecondary
                )
                if (hasLiveBadge) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = StatusLiveBg
                    ) {
                        Text(
                            text = "LIVE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = StatusLiveText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = valueColor,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = IgccTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * "On the pitch" Section with live match cards.
 */
@Composable
fun ModernHomeOnThePitchSection(
    liveMatches: List<Match>,
    isWideScreen: Boolean,
    currentUserId: String,
    onViewAllMatchesClick: () -> Unit,
    onOpenMatch: (Match) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header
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
                    fontWeight = FontWeight.Black,
                    color = IgccTextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, IgccCardBorder)
                ) {
                    Text(
                        text = if (liveMatches.size == 1) "1 match live" else "${liveMatches.size} matches live",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = IgccTextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "View all matches ↗",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CricketGreenPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onViewAllMatchesClick)
                    .padding(4.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (liveMatches.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = IgccCardWhite,
                border = BorderStroke(1.dp, IgccCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No matches on the pitch right now",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Create a match to start ball-by-ball scoring with live commentary",
                        fontSize = 12.sp,
                        color = IgccTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            if (isWideScreen) {
                // Wide screen: 2 live cards side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val first = liveMatches.first()
                    ModernLiveMatchCard(
                        match = first,
                        isPrimaryCard = true,
                        onOpenMatch = { onOpenMatch(first) },
                        modifier = Modifier.weight(1.2f)
                    )

                    val second = liveMatches.getOrNull(1)
                    if (second != null) {
                        ModernLiveMatchCard(
                            match = second,
                            isPrimaryCard = false,
                            onOpenMatch = { onOpenMatch(second) },
                            modifier = Modifier.weight(0.8f)
                        )
                    } else {
                        // Empty slot filler or summary
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFF9FBF9),
                            border = BorderStroke(1.dp, IgccCardBorder),
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Ready for the next match?",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IgccTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Add players and toss the coin to start scoring your community matches.",
                                    fontSize = 12.sp,
                                    color = IgccTextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                // Mobile screen: Stacked live cards
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    liveMatches.take(2).forEachIndexed { index, match ->
                        ModernLiveMatchCard(
                            match = match,
                            isPrimaryCard = index == 0,
                            onOpenMatch = { onOpenMatch(match) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual Live Match Card styled to match the mockups.
 */
@Composable
fun ModernLiveMatchCard(
    match: Match,
    isPrimaryCard: Boolean,
    onOpenMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inn1 = match.innings1
    val inn2 = match.innings2
    val currentInn = match.currentInnings

    val team1Name = match.teamA.ifBlank { "Team A" }
    val team2Name = match.teamB.ifBlank { "Team B" }

    // Calculate match situation
    val situationText = remember(match) {
        if (match.currentInningsNumber == 2 && match.target != null) {
            val needed = match.target - currentInn.totalRuns
            val legalBallsLeft = (match.totalOvers * 6) - currentInn.totalLegalBalls
            if (needed > 0 && legalBallsLeft > 0) {
                "${currentInn.battingTeam.ifBlank { team2Name }} need $needed runs in $legalBallsLeft balls"
            } else if (needed <= 0) {
                "${currentInn.battingTeam.ifBlank { team2Name }} reached the target"
            } else {
                "Innings 2 concluded"
            }
        } else {
            "${currentInn.battingTeam.ifBlank { team1Name }} batting • Overs ${currentInn.oversFormatted} / ${match.totalOvers}"
        }
    }

    // Required run rate
    val rrrFormatted = remember(match) {
        if (match.currentInningsNumber == 2 && match.target != null) {
            val needed = match.target - currentInn.totalRuns
            val legalBallsLeft = (match.totalOvers * 6) - currentInn.totalLegalBalls
            if (legalBallsLeft > 0 && needed > 0) {
                String.format(Locale.US, "%.2f", (needed.toDouble() * 6.0) / legalBallsLeft)
            } else "-"
        } else "-"
    }

    Surface(
        onClick = onOpenMatch,
        shape = RoundedCornerShape(18.dp),
        color = IgccCardWhite,
        border = BorderStroke(1.dp, IgccCardBorder),
        shadowElevation = 0.5.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Live badge + Match label + Format
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // LIVE chip
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StatusLiveBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(StatusLiveDot)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "LIVE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = StatusLiveText
                            )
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
                    text = if (match.totalOvers == 20) "T20" else if (match.totalOvers == 10) "T10" else "${match.totalOvers} Ov",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = IgccTextMuted
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Teams and Scores Row
            if (isPrimaryCard) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Team 1
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = team1Name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = IgccTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${inn1.totalRuns}/${inn1.wickets}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = IgccTextPrimary
                            )
                        }
                        Text(
                            text = "${inn1.oversFormatted} overs",
                            fontSize = 11.sp,
                            color = IgccTextSecondary
                        )
                    }

                    // VS divider
                    Text(
                        text = "vs",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = IgccTextMuted,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    // Team 2
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = team2Name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = IgccTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (match.currentInningsNumber >= 2 && inn2 != null) {
                                    "${inn2.totalRuns}/${inn2.wickets}"
                                } else {
                                    "—/—"
                                },
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = CricketGreenPrimary
                            )
                        }
                        Text(
                            text = if (match.currentInningsNumber >= 2 && inn2 != null) {
                                "${inn2.oversFormatted} overs"
                            } else {
                                "Yet to bat"
                            },
                            fontSize = 11.sp,
                            color = IgccTextSecondary
                        )
                    }
                }
            } else {
                // Secondary / Compact card score layout
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = team1Name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = IgccTextPrimary
                            )
                            Text(
                                text = "${inn1.oversFormatted} overs",
                                fontSize = 10.sp,
                                color = IgccTextSecondary
                            )
                        }
                        Text(
                            text = "${inn1.totalRuns}/${inn1.wickets}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = IgccTextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = team2Name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = IgccTextPrimary
                            )
                            Text(
                                text = if (inn2 != null) "${inn2.oversFormatted} overs" else "Yet to bat",
                                fontSize = 10.sp,
                                color = IgccTextSecondary
                            )
                        }
                        Text(
                            text = if (inn2 != null) "${inn2.totalRuns}/${inn2.wickets}" else "—",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = CricketGreenPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Situation note
            Text(
                text = situationText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CricketGreenPrimary
            )

            // Quick Striker & Bowler micro-pills
            val striker = currentInn.getStriker()
            val bowler = currentInn.getCurrentBowler()
            if (striker != null || bowler != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (striker != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF3F8F5),
                            border = BorderStroke(1.dp, IgccCardBorder)
                        ) {
                            Text(
                                text = "🏏 ${striker.name}: ${striker.runs} (${striker.ballsFaced})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IgccTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (bowler != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF3F8F5),
                            border = BorderStroke(1.dp, IgccCardBorder)
                        ) {
                            Text(
                                text = "⚾ ${bowler.name}: ${bowler.wickets}/${bowler.runsConceded}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IgccTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom action row / CRR / RRR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "CRR ${currentInn.currentRunRateFormatted}",
                        fontSize = 11.sp,
                        color = IgccTextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    if (rrrFormatted != "-") {
                        Text(
                            text = "RRR $rrrFormatted",
                            fontSize = 11.sp,
                            color = IgccTextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (isPrimaryCard) {
                    Button(
                        onClick = onOpenMatch,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CricketGreenPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = "Live scorecard ↗",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenMatch)
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Open scorecard ↗",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CricketGreenPrimary
                        )
                    }
                }
            }
        }
    }
}

/**
 * "Recent results" Section with modern table on wide screens, and list on mobile.
 */
@Composable
fun ModernHomeRecentResultsSection(
    recentMatches: List<Match>,
    isWideScreen: Boolean,
    onSeeScorecardsClick: () -> Unit,
    onOpenMatchDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent results",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = IgccTextPrimary
            )

            Text(
                text = if (isWideScreen) "See scorecards ↗" else "View all ↗",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CricketGreenPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onSeeScorecardsClick)
                    .padding(4.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (recentMatches.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = IgccCardWhite,
                border = BorderStroke(1.dp, IgccCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No completed matches yet this season",
                        fontSize = 13.sp,
                        color = IgccTextSecondary
                    )
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = IgccCardWhite,
                border = BorderStroke(1.dp, IgccCardBorder),
                shadowElevation = 0.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isWideScreen) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF9FBFA))
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MATCH",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IgccTextMuted,
                                modifier = Modifier.weight(1.8f)
                            )
                            Text(
                                text = "RESULT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IgccTextMuted,
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "DATE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IgccTextMuted,
                                modifier = Modifier.weight(1.2f)
                            )
                            Text(
                                text = "FORMAT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IgccTextMuted,
                                modifier = Modifier.weight(0.8f)
                            )
                        }

                        // Table Rows
                        recentMatches.take(5).forEachIndexed { index, match ->
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(IgccDivider)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenMatchDetails(match.id) }
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${match.teamA}  vs  ${match.teamB}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IgccTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.8f)
                                )
                                Text(
                                    text = match.result.ifBlank { "Completed" },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = CricketGreenPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(2f)
                                )
                                Text(
                                    text = match.formattedDateTime.ifBlank { match.date.ifBlank { "Recent" } },
                                    fontSize = 12.sp,
                                    color = IgccTextSecondary,
                                    modifier = Modifier.weight(1.2f)
                                )
                                Text(
                                    text = if (match.totalOvers == 20) "T20" else if (match.totalOvers == 10) "T10" else "${match.totalOvers} Ov",
                                    fontSize = 12.sp,
                                    color = IgccTextSecondary,
                                    modifier = Modifier.weight(0.8f)
                                )
                            }
                        }
                    } else {
                        // Mobile List Rows
                        recentMatches.take(3).forEachIndexed { index, match ->
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(IgccDivider)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenMatchDetails(match.id) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${match.teamA}  vs  ${match.teamB}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IgccTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = match.result.ifBlank { "Completed" },
                                        fontSize = 11.sp,
                                        color = CricketGreenPrimary,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = match.formattedDateTime.ifBlank { match.date.ifBlank { "Recent" } },
                                        fontSize = 11.sp,
                                        color = IgccTextSecondary
                                    )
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
        }
    }
}

/**
 * Returns a natural greeting based on local time.
 */
@Composable
private fun rememberTimeGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning, cricket lovers"
        hour < 17 -> "Good afternoon, cricket lovers"
        else -> "Good evening, cricket lovers"
    }
}
