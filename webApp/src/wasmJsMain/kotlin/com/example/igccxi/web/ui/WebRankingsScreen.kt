package com.example.igccxi.web.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.igccxi.shared.model.PlayerBattingRanking
import com.example.igccxi.shared.model.PlayerBowlingRanking
import com.example.igccxi.shared.model.RankingsContainer
import com.example.igccxi.web.theme.*

@Composable
fun WebRankingsScreen(
    rankings: RankingsContainer,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val topBatter = rankings.batsmen.firstOrNull()
    val topBowler = rankings.bowlers.firstOrNull()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 18.dp else 24.dp)
    ) {
        // Header & Dropdown Filters
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "The game changers",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SlateDark,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Big innings. Brilliant spells. Meet the season's best.",
                    fontSize = 13.sp,
                    color = SlateMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownPill(text = rankings.season)
                    DropdownPill(text = "All Formats")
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
                        text = "The game changers",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateDark,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Big innings. Brilliant spells. Meet the season's best.",
                        fontSize = 14.sp,
                        color = SlateMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownPill(text = rankings.season)
                    DropdownPill(text = "All Formats")
                }
            }
        }

        // Top 2 Hero Stat Cards (Stacked on mobile, Side-by-side on PC)
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                topBatter?.let { batter ->
                    BattingLeaderHeroCard(batter = batter, isCompact = true, modifier = Modifier.fillMaxWidth())
                }
                topBowler?.let { bowler ->
                    BowlingLeaderHeroCard(bowler = bowler, isCompact = true, modifier = Modifier.fillMaxWidth())
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                topBatter?.let { batter ->
                    BattingLeaderHeroCard(batter = batter, isCompact = false, modifier = Modifier.weight(1f))
                }
                topBowler?.let { bowler ->
                    BowlingLeaderHeroCard(bowler = bowler, isCompact = false, modifier = Modifier.weight(1f))
                }
            }
        }

        // Leaderboards (Stacked on mobile, Side-by-side on PC)
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BatsmenRankingsTable(batsmen = rankings.batsmen, modifier = Modifier.fillMaxWidth())
                BowlersRankingsTable(bowlers = rankings.bowlers, modifier = Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BatsmenRankingsTable(batsmen = rankings.batsmen, modifier = Modifier.weight(1f))
                BowlersRankingsTable(bowlers = rankings.bowlers, modifier = Modifier.weight(1f))
            }
        }

        // Footer note
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Rankings update after each match.", fontSize = 11.sp, color = SlateMuted)
            Text(text = "${rankings.season} • ${rankings.completedMatchesCount} completed", fontSize = 11.sp, color = SlateMuted)
        }
    }
}

@Composable
private fun BattingLeaderHeroCard(
    batter: PlayerBattingRanking,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MintHero),
        border = BorderStroke(1.dp, Color(0xFFD1FAE5))
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(if (isCompact) 18.dp else 24.dp)) {
            Text(
                text = "01",
                fontSize = if (isCompact) 52.sp else 68.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFA7F3D0).copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.TopEnd)
            )

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column {
                    Text(
                        text = "BATTING LEADER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF065F46),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = batter.name,
                        fontSize = if (isCompact) 20.sp else 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateDark,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = batter.team,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SlateMuted
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${batter.totalRuns}",
                            fontSize = if (isCompact) 30.sp else 36.sp,
                            fontWeight = FontWeight.Black,
                            color = ForestPrimary
                        )
                        Text(
                            text = "RUNS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestPrimary,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Text(
                        text = "${batter.inningsCount} inn • ${batter.averageFormatted} avg • ${batter.strikeRateFormatted} SR",
                        fontSize = 11.sp,
                        color = SlateMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun BowlingLeaderHeroCard(
    bowler: PlayerBowlingRanking,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LilacHero),
        border = BorderStroke(1.dp, Color(0xFFEDE9FE))
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(if (isCompact) 18.dp else 24.dp)) {
            Text(
                text = "01",
                fontSize = if (isCompact) 52.sp else 68.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFDDD6FE).copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.TopEnd)
            )

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column {
                    Text(
                        text = "BOWLING LEADER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5B21B6),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = bowler.name,
                        fontSize = if (isCompact) 20.sp else 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateDark,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = bowler.team,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SlateMuted
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${bowler.wickets}",
                            fontSize = if (isCompact) 30.sp else 36.sp,
                            fontWeight = FontWeight.Black,
                            color = SlateDark
                        )
                        Text(
                            text = "WICKETS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5B21B6),
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Text(
                        text = "${bowler.inningsCount} inn • ${bowler.economyFormatted} econ • ${bowler.averageFormatted} avg",
                        fontSize = 11.sp,
                        color = SlateMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun BatsmenRankingsTable(
    batsmen: List<PlayerBattingRanking>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Batsmen rankings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                Text(text = "Sorted by runs ↓", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SlateMuted)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "#", modifier = Modifier.width(28.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                Text(text = "PLAYER", modifier = Modifier.weight(2f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                Text(text = "RUNS", modifier = Modifier.weight(0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                Text(text = "AVG", modifier = Modifier.weight(0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                Text(text = "SR", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
            }

            HorizontalDivider(color = Color(0xFFF1F5F9))

            if (batsmen.isEmpty()) {
                Text(
                    text = "No batting stats recorded yet.",
                    fontSize = 12.sp,
                    color = SlateMuted,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                batsmen.forEach { b ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = b.rank.toString().padStart(2, '0'),
                            modifier = Modifier.width(28.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (b.rank == 1) ForestPrimary else Color(0xFF94A3B8)
                        )
                        Column(modifier = Modifier.weight(2f).padding(end = 4.dp)) {
                            Text(text = b.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(text = b.team, fontSize = 10.sp, color = SlateMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(
                            text = "${b.totalRuns}",
                            modifier = Modifier.weight(0.9f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (b.rank == 1) ForestPrimary else SlateDark,
                            textAlign = TextAlign.End,
                            maxLines = 1
                        )
                        Text(text = b.averageFormatted, modifier = Modifier.weight(0.9f), fontSize = 11.sp, color = SlateMuted, textAlign = TextAlign.End, maxLines = 1)
                        Text(text = b.strikeRateFormatted, modifier = Modifier.weight(1f), fontSize = 11.sp, color = SlateMuted, textAlign = TextAlign.End, maxLines = 1)
                    }
                    HorizontalDivider(color = Color(0xFFF8FAFC))
                }
            }
        }
    }
}

@Composable
private fun BowlersRankingsTable(
    bowlers: List<PlayerBowlingRanking>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Bowler rankings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                Text(text = "Sorted by wickets ↓", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SlateMuted)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "#", modifier = Modifier.width(28.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                Text(text = "PLAYER", modifier = Modifier.weight(2f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                Text(text = "WKTS", modifier = Modifier.weight(0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                Text(text = "ECON", modifier = Modifier.weight(0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
                Text(text = "AVG", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateMuted, textAlign = TextAlign.End)
            }

            HorizontalDivider(color = Color(0xFFF1F5F9))

            if (bowlers.isEmpty()) {
                Text(
                    text = "No bowling stats recorded yet.",
                    fontSize = 12.sp,
                    color = SlateMuted,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                bowlers.forEach { b ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = b.rank.toString().padStart(2, '0'),
                            modifier = Modifier.width(28.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (b.rank == 1) Color(0xFF7C3AED) else Color(0xFF94A3B8)
                        )
                        Column(modifier = Modifier.weight(2f).padding(end = 4.dp)) {
                            Text(text = b.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(text = b.team, fontSize = 10.sp, color = SlateMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(
                            text = "${b.wickets}",
                            modifier = Modifier.weight(0.9f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SlateDark,
                            textAlign = TextAlign.End,
                            maxLines = 1
                        )
                        Text(text = b.economyFormatted, modifier = Modifier.weight(0.9f), fontSize = 11.sp, color = SlateMuted, textAlign = TextAlign.End, maxLines = 1)
                        Text(text = b.averageFormatted, modifier = Modifier.weight(1f), fontSize = 11.sp, color = SlateMuted, textAlign = TextAlign.End, maxLines = 1)
                    }
                    HorizontalDivider(color = Color(0xFFF8FAFC))
                }
            }
        }
    }
}

@Composable
private fun DropdownPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlateDark)
            Text(text = "∨", fontSize = 10.sp, color = SlateMuted)
        }
    }
}
