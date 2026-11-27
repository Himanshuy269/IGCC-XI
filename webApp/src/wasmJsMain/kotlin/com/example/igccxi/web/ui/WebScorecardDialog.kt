package com.example.igccxi.web.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.igccxi.shared.model.Match
import com.example.igccxi.web.theme.*

@Composable
fun WebScorecardDialog(
    match: Match,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val isSmall = maxWidth < 460.dp

            Card(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .heightIn(max = maxHeight * 0.9f),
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
                            Text(
                                text = "${match.date} • ${match.totalOvers} ov • Read-Only",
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

                    // Scrollable Body
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Match Status Hero Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ForestLight)
                                .padding(if (isSmall) 12.dp else 16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${match.teamA}: ${match.innings1.totalRuns}/${match.innings1.wickets} (${match.innings1.oversFormatted} ov)",
                                    fontSize = if (isSmall) 13.sp else 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateDark
                                )
                                match.innings2?.let { inn2 ->
                                    Text(
                                        text = "${match.teamB}: ${inn2.totalRuns}/${inn2.wickets} (${inn2.oversFormatted} ov)",
                                        fontSize = if (isSmall) 14.sp else 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ForestPrimary
                                    )
                                }
                                Text(
                                    text = match.targetStatement,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForestDark
                                )
                            }
                        }

                        // Batters Table
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "BATTERS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateMuted,
                                letterSpacing = 1.sp
                            )

                            val batters = match.currentInnings.batters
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
                                }
                            } else {
                                Text(text = "No batter details recorded yet.", fontSize = 12.sp, color = SlateMuted)
                            }
                        }

                        // Bowlers Table
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "BOWLERS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlateMuted,
                                letterSpacing = 1.sp
                            )

                            val bowlers = match.currentInnings.bowlers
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
