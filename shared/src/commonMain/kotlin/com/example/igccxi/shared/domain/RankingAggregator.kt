package com.example.igccxi.shared.domain

import com.example.igccxi.shared.model.*

object RankingAggregator {

    const val DATA_RESET_EPOCH_MS = 1793136000000L

    private val PURGED_MATCH_IDS = setOf(
        "F2A7oeEcJkZ6ZS2z4aoF",
        "BqSQumBqWYACyUNqUejC",
        "ByHqjCGGs6PIMoAJeMM8",
        "bas5xgJbDcttspMMANS6",
        "bs6wIYJzSaCKcbe2x0gt",
        "l2g2C6DZc4nkbqcqM2h2",
        "sRS9jGq0kh6jZpETkHTO",
        "zWfTJTNutdURFHKEmrjh"
    )

    fun isPurgedMatch(match: Match): Boolean {
        return match.createdAt < DATA_RESET_EPOCH_MS ||
            match.id in PURGED_MATCH_IDS ||
            (match.teamA.trim().equals("123", ignoreCase = true) && match.teamB.trim().equals("456", ignoreCase = true))
    }

    private data class MutableBatting(
        val name: String,
        var team: String,
        var inningsCount: Int = 0,
        var totalRuns: Int = 0,
        var ballsFaced: Int = 0,
        var fours: Int = 0,
        var sixes: Int = 0,
        var timesOut: Int = 0
    )

    private data class MutableBowling(
        val name: String,
        var team: String,
        var inningsCount: Int = 0,
        var totalBalls: Int = 0,
        var maidens: Int = 0,
        var runsConceded: Int = 0,
        var wickets: Int = 0
    )

    fun calculateRankings(matches: List<Match>): RankingsContainer {
        val battingMap = mutableMapOf<String, MutableBatting>()
        val bowlingMap = mutableMapOf<String, MutableBowling>()

        val validMatches = matches.filterNot { isPurgedMatch(it) }

        for (match in validMatches) {
            val inningsList = listOfNotNull(match.innings1, match.innings2)
            for (innings in inningsList) {
                for (batter in innings.batters) {
                    val key = batter.name.trim().lowercase()
                    if (key.isEmpty()) continue
                    if (batter.ballsFaced == 0 && batter.runs == 0 && !batter.isOut) continue

                    val entry = battingMap.getOrPut(key) {
                        MutableBatting(
                            name = batter.name.trim(),
                            team = innings.battingTeam.ifEmpty { match.teamA }
                        )
                    }
                    entry.inningsCount += 1
                    entry.totalRuns += batter.runs
                    entry.ballsFaced += batter.ballsFaced
                    entry.fours += batter.fours
                    entry.sixes += batter.sixes
                    if (batter.isOut) entry.timesOut += 1
                }

                for (bowler in innings.bowlers) {
                    val key = bowler.name.trim().lowercase()
                    if (key.isEmpty()) continue
                    if (bowler.totalBalls == 0 && bowler.runsConceded == 0 && bowler.wickets == 0) continue

                    val entry = bowlingMap.getOrPut(key) {
                        MutableBowling(
                            name = bowler.name.trim(),
                            team = innings.bowlingTeam.ifEmpty { match.teamB }
                        )
                    }
                    entry.inningsCount += 1
                    entry.totalBalls += bowler.totalBalls
                    entry.maidens += bowler.maidens
                    entry.runsConceded += bowler.runsConceded
                    entry.wickets += bowler.wickets
                }
            }
        }

        val sortedBatsmen = battingMap.values
            .sortedWith(compareByDescending<MutableBatting> { it.totalRuns }.thenBy { it.ballsFaced })
            .mapIndexed { idx, b ->
                PlayerBattingRanking(
                    rank = idx + 1,
                    name = b.name,
                    team = b.team,
                    inningsCount = b.inningsCount,
                    totalRuns = b.totalRuns,
                    ballsFaced = b.ballsFaced,
                    fours = b.fours,
                    sixes = b.sixes,
                    timesOut = b.timesOut
                )
            }

        val sortedBowlers = bowlingMap.values
            .sortedWith(compareByDescending<MutableBowling> { it.wickets }.thenBy { it.runsConceded })
            .mapIndexed { idx, bw ->
                PlayerBowlingRanking(
                    rank = idx + 1,
                    name = bw.name,
                    team = bw.team,
                    inningsCount = bw.inningsCount,
                    totalBalls = bw.totalBalls,
                    maidens = bw.maidens,
                    runsConceded = bw.runsConceded,
                    wickets = bw.wickets
                )
            }

        return RankingsContainer(
            batsmen = sortedBatsmen,
            bowlers = sortedBowlers,
            season = "Season 2025",
            completedMatchesCount = validMatches.count { it.isCompleted }
        )
    }
}
