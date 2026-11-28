package com.example.igccxi.web.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.igccxi.shared.model.Match
import com.example.igccxi.web.theme.*

@Composable
fun WebScorecardDialog(
    match: Match,
    onDismiss: () -> Unit
) {
    var selectedInnings by remember(match.id) {
        mutableStateOf(if (match.currentInningsNumber == 2 && match.innings2 != null) 2 else 1)
    }

    val activeInnings = if (selectedInnings == 2 && match.innings2 != null) {
        match.innings2!!
    } else {
        match.innings1
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val isSmall = maxWidth < 460.dp

            Card(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxWidth()
                    .heightIn(max = maxHeight * 0.95f),
                shape = RoundedCornerShape(if (isSmall) 20.dp else 24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (isSmall) 16.dp else 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (match.isLive) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9999.dp))
                                            .background(LiveGreenBg)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "• LIVE",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = LiveGreenText
                                        )
                                    }
                                }
                                Text(
                                    text = "${match.teamA} vs ${match.teamB}",
                                    fontSize = if (isSmall) 15.sp else 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SlateDark,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val dateTimeStr = match.formattedDateTime.ifBlank { match.date }
                            Text(
                                text = "$dateTimeStr • ${match.totalOvers} ov • Read-Only Scorecard",
                                fontSize = 11.sp,
                                color = SlateMuted,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF8FAFC))
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✕", fontSize = 15.sp, color = SlateMuted, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Match Result Banner (Team A & Team B scores are already on the 1st/2nd Innings buttons)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ForestLight)
                            .padding(horizontal = if (isSmall) 12.dp else 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = match.targetStatement,
                            fontSize = if (isSmall) 12.sp else 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestDark,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Row-wise 1st Innings & 2nd Innings Toggle Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InningsToggleButton(
                            title = "1st Innings",
                            subtitle = "${match.innings1.battingTeam.ifEmpty { match.teamA }} • ${match.innings1.totalRuns}/${match.innings1.wickets}",
                            isSelected = selectedInnings == 1,
                            enabled = true,
                            onClick = { selectedInnings = 1 },
                            modifier = Modifier.weight(1f)
                        )
                        InningsToggleButton(
                            title = "2nd Innings",
                            subtitle = match.innings2?.let { inn2 ->
                                "${inn2.battingTeam.ifEmpty { match.teamB }} • ${inn2.totalRuns}/${inn2.wickets}"
                            } ?: "Yet to bat",
                            isSelected = selectedInnings == 2,
                            enabled = match.innings2 != null,
                            onClick = { if (match.innings2 != null) selectedInnings = 2 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Scrollable Selected Innings Details
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Selected Innings Summary Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${activeInnings.battingTeam.ifEmpty { if (selectedInnings == 1) match.teamA else match.teamB }} Innings",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateDark
                            )
                            Text(
                                text = "${activeInnings.totalRuns}/${activeInnings.wickets} (${activeInnings.oversFormatted} ov) • CRR ${activeInnings.currentRunRateFormatted}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ForestPrimary
                            )
                        }

                        // Batters Table
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "BATTERS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateMuted,
                                letterSpacing = 1.sp
                            )

                            val batters = activeInnings.batters
                            if (batters.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text("Batter", modifier = Modifier.weight(2.2f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                                        Text("R (B)", modifier = Modifier.weight(1.1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                                        Text("4s/6s", modifier = Modifier.weight(0.9f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                                        Text("SR", modifier = Modifier.weight(0.9f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                                    }
                                    HorizontalDivider(color = Color(0xFFF1F5F9))
                                    batters.forEach { b ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(2.2f).padding(end = 6.dp)) {
                                                Text(
                                                    text = b.name,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SlateDark,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = b.effectiveDismissal,
                                                    fontSize = 10.sp,
                                                    color = SlateMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "${b.runs} (${b.ballsFaced})",
                                                modifier = Modifier.weight(1.1f),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ForestPrimary,
                                                textAlign = TextAlign.End,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${b.fours}/${b.sixes}",
                                                modifier = Modifier.weight(0.9f),
                                                fontSize = 11.sp,
                                                color = SlateMuted,
                                                textAlign = TextAlign.End,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = b.strikeRateFormatted,
                                                modifier = Modifier.weight(0.9f),
                                                fontSize = 11.sp,
                                                color = SlateDark,
                                                textAlign = TextAlign.End,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Color(0xFFF1F5F9))
                                    // Extras & Total
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Extras: ${activeInnings.extras.total} (w ${activeInnings.extras.wides}, nb ${activeInnings.extras.noBalls}, b ${activeInnings.extras.byes}, lb ${activeInnings.extras.legByes})",
                                            fontSize = 11.sp,
                                            color = SlateMuted
                                        )
                                        Text(
                                            text = "Total: ${activeInnings.totalRuns}/${activeInnings.wickets}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SlateDark
                                        )
                                    }
                                }
                            } else {
                                Text(text = "No batter details recorded yet.", fontSize = 12.sp, color = SlateMuted)
                            }
                        }

                        // Bowlers Table
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "BOWLERS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateMuted,
                                letterSpacing = 1.sp
                            )

                            val bowlers = activeInnings.bowlers
                            if (bowlers.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text("Bowler", modifier = Modifier.weight(2f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                                        Text("O", modifier = Modifier.weight(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                                        Text("M", modifier = Modifier.weight(0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                                        Text("R", modifier = Modifier.weight(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                                        Text("W", modifier = Modifier.weight(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                                        Text("Econ", modifier = Modifier.weight(0.9f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                                    }
                                    HorizontalDivider(color = Color(0xFFF1F5F9))
                                    bowlers.forEach { bw ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = bw.name,
                                                modifier = Modifier.weight(2f).padding(end = 6.dp),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SlateDark,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(text = bw.oversFormatted, modifier = Modifier.weight(0.7f), fontSize = 11.sp, color = SlateMuted, textAlign = TextAlign.End, maxLines = 1)
                                            Text(text = "${bw.maidens}", modifier = Modifier.weight(0.6f), fontSize = 11.sp, color = SlateMuted, textAlign = TextAlign.End, maxLines = 1)
                                            Text(text = "${bw.runsConceded}", modifier = Modifier.weight(0.7f), fontSize = 11.sp, color = SlateMuted, textAlign = TextAlign.End, maxLines = 1)
                                            Text(text = "${bw.wickets}", modifier = Modifier.weight(0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestPrimary, textAlign = TextAlign.End, maxLines = 1)
                                            Text(text = bw.economyFormatted, modifier = Modifier.weight(0.9f), fontSize = 11.sp, color = SlateDark, textAlign = TextAlign.End, maxLines = 1)
                                        }
                                    }
                                }
                            } else {
                                Text(text = "No bowler details recorded yet.", fontSize = 12.sp, color = SlateMuted)
                            }
                        }

                        // Fall of Wickets
                        if (activeInnings.fallOfWickets.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "FALL OF WICKETS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateMuted,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = activeInnings.fallOfWickets.joinToString("  •  ") {
                                        "${it.wicketNumber}-${it.score} (${it.batterName}, ${it.oversFormatted} ov)"
                                    },
                                    fontSize = 11.sp,
                                    color = SlateDark,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                )
                            }
                        }

                        // Recent Deliveries
                        if (activeInnings.recentBalls.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "RECENT BALLS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateMuted,
                                    letterSpacing = 1.sp
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    activeInnings.recentBalls.takeLast(12).forEach { ball ->
                                        val label = ball.displayText.ifEmpty {
                                            if (ball.isWicket) "W" else "${ball.runsOffBat + ball.extraRuns}"
                                        }
                                        val bg = when {
                                            ball.isWicket -> Color(0xFFFEE2E2)
                                            ball.runsOffBat == 6 -> ForestPrimary
                                            ball.runsOffBat == 4 -> LiveGreenBg
                                            else -> Color(0xFFF1F5F9)
                                        }
                                        val fg = when {
                                            ball.isWicket -> Color(0xFFDC2626)
                                            ball.runsOffBat == 6 -> Color.White
                                            ball.runsOffBat == 4 -> LiveGreenText
                                            else -> SlateDark
                                        }
                                        Box(
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = 28.dp, minHeight = 28.dp)
                                                .clip(CircleShape)
                                                .background(bg)
                                                .padding(horizontal = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .then(if (isSmall) Modifier.fillMaxWidth() else Modifier.align(Alignment.End))
                            .heightIn(min = 42.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = SlateDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Close Scorecard", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun InningsToggleButton(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isSelected -> ForestPrimary
        enabled -> Color(0xFFF8FAFC)
        else -> Color(0xFFF1F5F9).copy(alpha = 0.6f)
    }
    val border = when {
        isSelected -> ForestPrimary
        else -> SlateBorder
    }
    val titleColor = when {
        isSelected -> Color.White
        enabled -> SlateDark
        else -> SlateMuted
    }
    val subColor = when {
        isSelected -> Color.White.copy(alpha = 0.85f)
        else -> SlateMuted
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = titleColor,
            maxLines = 1
        )
        Text(
            text = subtitle,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = subColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
