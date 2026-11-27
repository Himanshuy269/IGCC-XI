package com.example.igccxi.screens.rankings.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsCricket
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.domain.model.PlayerBattingRanking
import com.example.igccxi.domain.model.PlayerBowlingRanking
import com.example.igccxi.domain.model.PlayerProfile
import com.example.igccxi.screens.rankings.BatsmenSort
import com.example.igccxi.screens.rankings.BowlersSort
import com.example.igccxi.screens.rankings.RankingTab
import com.example.igccxi.ui.components.PlayerAvatar
import com.example.igccxi.ui.theme.BattingLeaderCardBg
import com.example.igccxi.ui.theme.BattingLeaderGhost
import com.example.igccxi.ui.theme.BattingLeaderText
import com.example.igccxi.ui.theme.BowlingLeaderCardBg
import com.example.igccxi.ui.theme.BowlingLeaderGhost
import com.example.igccxi.ui.theme.BowlingLeaderText
import com.example.igccxi.ui.theme.CricketGreenPrimary
import com.example.igccxi.ui.theme.IgccCardBorder
import com.example.igccxi.ui.theme.IgccCardWhite
import com.example.igccxi.ui.theme.IgccDivider
import com.example.igccxi.ui.theme.IgccTextMuted
import com.example.igccxi.ui.theme.IgccTextPrimary
import com.example.igccxi.ui.theme.IgccTextSecondary

/**
 * Two-button row for switching between Batting Ranking and Bowling Ranking.
 */
@Composable
fun ModernRankingCategoryToggleRow(
    selectedTab: RankingTab,
    batsmenCount: Int,
    bowlersCount: Int,
    onTabSelected: (RankingTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RankingCategoryButton(
            title = "Batting Ranking",
            count = batsmenCount,
            icon = Icons.Default.SportsCricket,
            isSelected = selectedTab == RankingTab.BATSMEN,
            selectedColor = CricketGreenPrimary,
            onClick = { onTabSelected(RankingTab.BATSMEN) },
            modifier = Modifier.weight(1f)
        )

        RankingCategoryButton(
            title = "Bowling Ranking",
            count = bowlersCount,
            icon = Icons.Default.SportsBaseball,
            isSelected = selectedTab == RankingTab.BOWLERS,
            selectedColor = BowlingLeaderText,
            onClick = { onTabSelected(RankingTab.BOWLERS) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RankingCategoryButton(
    title: String,
    count: Int,
    icon: ImageVector,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) selectedColor else IgccCardWhite,
        border = BorderStroke(1.dp, if (isSelected) selectedColor else IgccCardBorder),
        shadowElevation = if (isSelected) 2.dp else 0.5.dp,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else selectedColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) Color.White else IgccTextPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (count > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) Color.White.copy(alpha = 0.2f) else Color(0xFFF1F5F9)
                ) {
                    Text(
                        text = "$count",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else IgccTextSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * Search bar + Sort filter pills for Rankings.
 */
@Composable
fun ModernRankingSearchAndSortBar(
    selectedTab: RankingTab,
    searchQuery: String,
    batsmenSort: BatsmenSort,
    bowlersSort: BowlersSort,
    onSearchQueryChanged: (String) -> Unit,
    onBatsmenSortChanged: (BatsmenSort) -> Unit,
    onBowlersSortChanged: (BowlersSort) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = {
                Text(
                    text = if (selectedTab == RankingTab.BATSMEN) "Search batsmen by name..." else "Search bowlers by name...",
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
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChanged("") }) {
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
                focusedBorderColor = if (selectedTab == RankingTab.BATSMEN) CricketGreenPrimary else BowlingLeaderText,
                unfocusedBorderColor = IgccCardBorder,
                focusedTextColor = IgccTextPrimary,
                unfocusedTextColor = IgccTextPrimary
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )

        val scrollState = rememberScrollState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sort by:",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = IgccTextSecondary
            )

            if (selectedTab == RankingTab.BATSMEN) {
                SortChip(
                    label = "Runs",
                    isSelected = batsmenSort == BatsmenSort.RUNS,
                    selectedColor = CricketGreenPrimary,
                    onClick = { onBatsmenSortChanged(BatsmenSort.RUNS) }
                )
                SortChip(
                    label = "Sixes (6s)",
                    isSelected = batsmenSort == BatsmenSort.SIXES,
                    selectedColor = CricketGreenPrimary,
                    onClick = { onBatsmenSortChanged(BatsmenSort.SIXES) }
                )
                SortChip(
                    label = "Strike Rate",
                    isSelected = batsmenSort == BatsmenSort.STRIKE_RATE,
                    selectedColor = CricketGreenPrimary,
                    onClick = { onBatsmenSortChanged(BatsmenSort.STRIKE_RATE) }
                )
                SortChip(
                    label = "Highest",
                    isSelected = batsmenSort == BatsmenSort.HIGHEST_SCORE,
                    selectedColor = CricketGreenPrimary,
                    onClick = { onBatsmenSortChanged(BatsmenSort.HIGHEST_SCORE) }
                )
            } else {
                SortChip(
                    label = "Wickets",
                    isSelected = bowlersSort == BowlersSort.WICKETS,
                    selectedColor = BowlingLeaderText,
                    onClick = { onBowlersSortChanged(BowlersSort.WICKETS) }
                )
                SortChip(
                    label = "Economy",
                    isSelected = bowlersSort == BowlersSort.ECONOMY,
                    selectedColor = BowlingLeaderText,
                    onClick = { onBowlersSortChanged(BowlersSort.ECONOMY) }
                )
                SortChip(
                    label = "Maidens",
                    isSelected = bowlersSort == BowlersSort.MAIDENS,
                    selectedColor = BowlingLeaderText,
                    onClick = { onBowlersSortChanged(BowlersSort.MAIDENS) }
                )
            }
        }
    }
}

@Composable
private fun SortChip(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (isSelected) selectedColor else IgccCardWhite,
        border = BorderStroke(1.dp, if (isSelected) selectedColor else IgccCardBorder)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else IgccTextPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/**
 * Filter Dropdown Pills for Rankings: "Season 2025 ▾", "T20 ▾"
 */
@Composable
fun ModernRankingsFilterBar(
    selectedSeason: String = "Season 2025",
    selectedFormat: String = "All Formats",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = IgccCardWhite,
            border = BorderStroke(1.dp, IgccCardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedSeason,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IgccTextPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = IgccTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = IgccCardWhite,
            border = BorderStroke(1.dp, IgccCardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedFormat,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IgccTextPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = IgccTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Modern Batting Leader Highlight Card (soft green tint, giant ghost 01, includes 4s & 6s).
 */
@Composable
fun ModernBattingLeaderCard(
    leader: PlayerBattingRanking?,
    profile: PlayerProfile? = null,
    onCardClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = BattingLeaderCardBg,
        border = BorderStroke(1.dp, Color(0xFFD3EFE1)),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onCardClick != null) Modifier.clickable(onClick = onCardClick) else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Ghost "01" on top right
            Text(
                text = "01",
                fontSize = 54.sp,
                fontWeight = FontWeight.Black,
                color = BattingLeaderGhost,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp, top = 8.dp)
            )

            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = BattingLeaderText,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "BATTING LEADER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BattingLeaderText,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Avatar + Player Name
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (leader != null) {
                        PlayerAvatar(
                            profile = profile,
                            name = leader.name,
                            size = 42.dp,
                            showCameraBadge = true,
                            onClick = onCardClick
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(
                            text = leader?.name?.ifBlank { "No players yet" } ?: "No players yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = IgccTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (leader != null) "${leader.inningsCount} innings • HS ${leader.highestScoreFormatted}" else "IGCC XI",
                            fontSize = 12.sp,
                            color = IgccTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Metric value
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${leader?.totalRuns ?: 0}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = BattingLeaderText,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RUNS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BattingLeaderText,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Stats footer including 4s and 6s
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LeaderStatPill("4s", "${leader?.fours ?: 0}", BattingLeaderText)
                    LeaderStatPill("6s", "${leader?.sixes ?: 0}", BattingLeaderText)
                    LeaderStatPill("AVG", leader?.averageFormatted ?: "0.0", IgccTextPrimary)
                    LeaderStatPill("SR", leader?.strikeRateFormatted ?: "0.0", IgccTextPrimary)
                }
            }
        }
    }
}

/**
 * Modern Bowling Leader Highlight Card (soft lavender tint, giant ghost 01, includes Maidens).
 */
@Composable
fun ModernBowlingLeaderCard(
    leader: PlayerBowlingRanking?,
    profile: PlayerProfile? = null,
    onCardClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = BowlingLeaderCardBg,
        border = BorderStroke(1.dp, Color(0xFFE5DBFA)),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onCardClick != null) Modifier.clickable(onClick = onCardClick) else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Ghost "01" on top right
            Text(
                text = "01",
                fontSize = 54.sp,
                fontWeight = FontWeight.Black,
                color = BowlingLeaderGhost,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp, top = 8.dp)
            )

            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = BowlingLeaderText,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "BOWLING LEADER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BowlingLeaderText,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Avatar + Player Name
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (leader != null) {
                        PlayerAvatar(
                            profile = profile,
                            name = leader.name,
                            size = 42.dp,
                            showCameraBadge = true,
                            onClick = onCardClick
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(
                            text = leader?.name?.ifBlank { "No bowlers yet" } ?: "No bowlers yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = IgccTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (leader != null) "${leader.inningsCount} innings • Best ${leader.bestBowlingFormatted}" else "IGCC XI",
                            fontSize = 12.sp,
                            color = IgccTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Metric value
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${leader?.wickets ?: 0}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = BowlingLeaderText,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WICKETS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BowlingLeaderText,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Stats footer including Maidens
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LeaderStatPill("MDN", "${leader?.maidens ?: 0}", BowlingLeaderText)
                    LeaderStatPill("OV", leader?.oversFormatted ?: "0.0", IgccTextPrimary)
                    LeaderStatPill("ECON", leader?.economyFormatted ?: "0.00", IgccTextPrimary)
                    LeaderStatPill("AVG", leader?.bowlingAverageFormatted ?: "-", IgccTextPrimary)
                }
            }
        }
    }
}

@Composable
private fun LeaderStatPill(
    label: String,
    value: String,
    valueColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.72f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label ",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = IgccTextSecondary
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

/**
 * Modern Batsmen Rankings Table Card including Runs, 4s, 6s, Avg, and SR.
 */
@Composable
fun ModernBatsmenRankingsTable(
    batsmen: List<PlayerBattingRanking>,
    allProfiles: List<PlayerProfile>,
    sortLabel: String,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Batsmen rankings",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = IgccTextPrimary
            )
            Text(
                text = sortLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = IgccTextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = IgccCardWhite,
            border = BorderStroke(1.dp, IgccCardBorder),
            shadowElevation = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Table Columns Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF9FBFA))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        modifier = Modifier.width(26.dp)
                    )
                    Text(
                        text = "PLAYER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        modifier = Modifier.weight(2.0f)
                    )
                    Text(
                        text = "RUNS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.75f)
                    )
                    Text(
                        text = "4s",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.55f)
                    )
                    Text(
                        text = "6s",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.55f)
                    )
                    Text(
                        text = "AVG",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.75f)
                    )
                    Text(
                        text = "SR",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                if (batsmen.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No batting stats match your search",
                            fontSize = 12.sp,
                            color = IgccTextSecondary
                        )
                    }
                } else {
                    batsmen.forEachIndexed { index, player ->
                        if (index > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(IgccDivider)
                            )
                        }
                        val rankNum = player.rank.takeIf { it > 0 } ?: (index + 1)
                        val rankFormatted = if (rankNum < 10) "0$rankNum" else "$rankNum"
                        val isFirst = rankNum == 1
                        val profile = allProfiles.find { it.name.equals(player.name, ignoreCase = true) }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayerClick(player.name) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rank badge
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isFirst) BattingLeaderCardBg else Color(0xFFF1F5F9),
                                modifier = Modifier.size(width = 22.dp, height = 20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = rankFormatted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFirst) BattingLeaderText else IgccTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Avatar + Player Name & Innings
                            Row(
                                modifier = Modifier.weight(2.0f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlayerAvatar(
                                    profile = profile,
                                    name = player.name,
                                    size = 28.dp,
                                    onClick = { onPlayerClick(player.name) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = player.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IgccTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${player.inningsCount} inn • HS ${player.highestScoreFormatted}",
                                        fontSize = 10.sp,
                                        color = IgccTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Runs
                            Text(
                                text = "${player.totalRuns}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isFirst) CricketGreenPrimary else IgccTextPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.75f)
                            )

                            // 4s
                            Text(
                                text = "${player.fours}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IgccTextSecondary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.55f)
                            )

                            // 6s
                            Text(
                                text = "${player.sixes}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CricketGreenPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.55f)
                            )

                            // Avg
                            Text(
                                text = player.averageFormatted,
                                fontSize = 11.sp,
                                color = IgccTextPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.75f)
                            )

                            // Strike Rate
                            Text(
                                text = player.strikeRateFormatted,
                                fontSize = 11.sp,
                                color = IgccTextPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modern Bowler Rankings Table Card including Wickets, Maidens (MDN), Economy, and Avg.
 */
@Composable
fun ModernBowlerRankingsTable(
    bowlers: List<PlayerBowlingRanking>,
    allProfiles: List<PlayerProfile>,
    sortLabel: String,
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Bowler rankings",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = IgccTextPrimary
            )
            Text(
                text = sortLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = IgccTextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = IgccCardWhite,
            border = BorderStroke(1.dp, IgccCardBorder),
            shadowElevation = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Table Columns Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF9FBFA))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        modifier = Modifier.width(26.dp)
                    )
                    Text(
                        text = "PLAYER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        modifier = Modifier.weight(2.0f)
                    )
                    Text(
                        text = "WKTS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.75f)
                    )
                    Text(
                        text = "MDN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.65f)
                    )
                    Text(
                        text = "ECON",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.8f)
                    )
                    Text(
                        text = "AVG",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IgccTextMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.75f)
                    )
                }

                if (bowlers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No bowling stats match your search",
                            fontSize = 12.sp,
                            color = IgccTextSecondary
                        )
                    }
                } else {
                    bowlers.forEachIndexed { index, player ->
                        if (index > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(IgccDivider)
                            )
                        }
                        val rankNum = player.rank.takeIf { it > 0 } ?: (index + 1)
                        val rankFormatted = if (rankNum < 10) "0$rankNum" else "$rankNum"
                        val isFirst = rankNum == 1
                        val profile = allProfiles.find { it.name.equals(player.name, ignoreCase = true) }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayerClick(player.name) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rank badge
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isFirst) BowlingLeaderCardBg else Color(0xFFF1F5F9),
                                modifier = Modifier.size(width = 22.dp, height = 20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = rankFormatted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFirst) BowlingLeaderText else IgccTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Avatar + Player Name & Overs
                            Row(
                                modifier = Modifier.weight(2.0f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlayerAvatar(
                                    profile = profile,
                                    name = player.name,
                                    size = 28.dp,
                                    onClick = { onPlayerClick(player.name) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = player.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IgccTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${player.oversFormatted} ov • Best ${player.bestBowlingFormatted}",
                                        fontSize = 10.sp,
                                        color = IgccTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Wickets
                            Text(
                                text = "${player.wickets}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isFirst) BowlingLeaderText else IgccTextPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.75f)
                            )

                            // Maidens
                            Text(
                                text = "${player.maidens}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (player.maidens > 0) BowlingLeaderText else IgccTextSecondary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.65f)
                            )

                            // Economy
                            Text(
                                text = player.economyFormatted,
                                fontSize = 11.sp,
                                color = IgccTextPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.8f)
                            )

                            // Average
                            Text(
                                text = player.bowlingAverageFormatted,
                                fontSize = 11.sp,
                                color = IgccTextPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}
