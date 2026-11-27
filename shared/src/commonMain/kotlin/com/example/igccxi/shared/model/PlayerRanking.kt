package com.example.igccxi.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class PlayerBattingRanking(
    val rank: Int = 0,
    val name: String = "",
    val team: String = "",
    val inningsCount: Int = 0,
    val totalRuns: Int = 0,
    val ballsFaced: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val timesOut: Int = 0
) {
    val average: Double
        get() = if (timesOut > 0) totalRuns.toDouble() / timesOut else totalRuns.toDouble()

    val averageFormatted: String
        get() = ((average * 100.0).toInt() / 100.0).toString()

    val strikeRate: Double
        get() = if (ballsFaced > 0) (totalRuns.toDouble() * 100.0) / ballsFaced else 0.0

    val strikeRateFormatted: String
        get() = ((strikeRate * 100.0).toInt() / 100.0).toString()
}

@Serializable
data class PlayerBowlingRanking(
    val rank: Int = 0,
    val name: String = "",
    val team: String = "",
    val inningsCount: Int = 0,
    val totalBalls: Int = 0,
    val maidens: Int = 0,
    val runsConceded: Int = 0,
    val wickets: Int = 0
) {
    val oversFormatted: String
        get() = "${totalBalls / 6}.${totalBalls % 6}"

    val economy: Double
        get() = if (totalBalls > 0) (runsConceded.toDouble() * 6.0) / totalBalls else 0.0

    val economyFormatted: String
        get() = ((economy * 100.0).toInt() / 100.0).toString()

    val average: Double
        get() = if (wickets > 0) runsConceded.toDouble() / wickets else 0.0

    val averageFormatted: String
        get() = ((average * 100.0).toInt() / 100.0).toString()
}

@Serializable
data class RankingsContainer(
    val batsmen: List<PlayerBattingRanking> = emptyList(),
    val bowlers: List<PlayerBowlingRanking> = emptyList(),
    val season: String = "Season 2025",
    val completedMatchesCount: Int = 36
)
