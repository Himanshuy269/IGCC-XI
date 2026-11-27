package com.example.igccxi.shared.model

import kotlinx.serialization.Serializable

@Serializable
enum class BallType {
    NORMAL,
    WIDE,
    NO_BALL,
    WICKET,
    BYE,
    LEG_BYE
}

@Serializable
data class BallEvent(
    val id: String = "",
    val type: BallType = BallType.NORMAL,
    val runsOffBat: Int = 0,
    val extraRuns: Int = 0,
    val isLegalBall: Boolean = true,
    val isWicket: Boolean = false,
    val batterId: String = "",
    val bowlerId: String = "",
    val displayText: String = "",
    val timestamp: Long = 0L
)

@Serializable
data class FallOfWicket(
    val batterId: String = "",
    val batterName: String = "",
    val score: Int = 0,
    val wicketNumber: Int = 0,
    val oversFormatted: String = ""
)

@Serializable
data class Extras(
    val wides: Int = 0,
    val noBalls: Int = 0,
    val byes: Int = 0,
    val legByes: Int = 0
) {
    val total: Int get() = wides + noBalls + byes + legByes
}

@Serializable
data class BatterScore(
    val id: String = "",
    val name: String = "",
    val runs: Int = 0,
    val ballsFaced: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val isOut: Boolean = false,
    val dismissal: String = "",
    val dismissalText: String = "",
    val isCaptain: Boolean = false,
    val isCommonPlayer: Boolean = false
) {
    val effectiveDismissal: String
        get() = dismissal.ifEmpty { dismissalText }.ifEmpty { if (isOut) "out" else "not out" }

    val strikeRate: Double
        get() = if (ballsFaced > 0) (runs.toDouble() * 100.0) / ballsFaced else 0.0

    val strikeRateFormatted: String
        get() = ((strikeRate * 10.0).toInt() / 10.0).toString()
}

@Serializable
data class BowlerStats(
    val id: String = "",
    val name: String = "",
    val oversBowled: Int = 0,
    val ballsBowledInOver: Int = 0,
    val ballsBowled: Int = 0,
    val maidens: Int = 0,
    val runsConceded: Int = 0,
    val wickets: Int = 0,
    val isCurrentBowler: Boolean = false,
    val isCommonPlayer: Boolean = false
) {
    val totalBalls: Int
        get() = if (ballsBowled > 0) ballsBowled else (oversBowled * 6) + ballsBowledInOver

    val oversFormatted: String
        get() = "${totalBalls / 6}.${totalBalls % 6}"

    val economy: Double
        get() = if (totalBalls > 0) (runsConceded.toDouble() * 6.0) / totalBalls else 0.0

    val economyFormatted: String
        get() = ((economy * 100.0).toInt() / 100.0).toString()
}

@Serializable
data class Innings(
    val inningsNumber: Int = 1,
    val battingTeam: String = "",
    val bowlingTeam: String = "",
    val totalRuns: Int = 0,
    val wickets: Int = 0,
    val oversBowled: Int = 0,
    val ballsBowledInOver: Int = 0,
    val totalLegalBallsBowled: Int = 0,
    val isCompleted: Boolean = false,
    val batters: List<BatterScore> = emptyList(),
    val bowlers: List<BowlerStats> = emptyList(),
    val extras: Extras = Extras(),
    val fallOfWickets: List<FallOfWicket> = emptyList(),
    val recentBalls: List<BallEvent> = emptyList()
) {
    val effectiveLegalBalls: Int
        get() = if (totalLegalBallsBowled > 0) totalLegalBallsBowled else (oversBowled * 6) + ballsBowledInOver

    val oversFormatted: String
        get() = "${effectiveLegalBalls / 6}.${effectiveLegalBalls % 6}"

    val currentRunRate: Double
        get() = if (effectiveLegalBalls > 0) (totalRuns.toDouble() * 6.0) / effectiveLegalBalls else 0.0

    val currentRunRateFormatted: String
        get() = ((currentRunRate * 100.0).toInt() / 100.0).toString()
}

@Serializable
data class Match(
    val id: String = "",
    val teamA: String = "",
    val teamB: String = "",
    val date: String = "",
    val time: String = "",
    val venue: String = "",
    val format: String = "T20",
    val tournament: String = "IGCC Premier League",
    val totalOvers: Int = 20,
    val playersPerTeam: Int = 11,
    val status: MatchStatus = MatchStatus.NOT_STARTED,
    val scorerId: String = "",
    val currentInningsNumber: Int = 1,
    val innings1: Innings = Innings(),
    val innings2: Innings? = null,
    val target: Int? = null,
    val result: String = "",
    val tossWinner: String = "",
    val tossDecision: String = "",
    val hasCommonPlayer: Boolean = false,
    val commonPlayerName: String = "",
    val createdAt: Long = 0L
) {
    val currentInnings: Innings
        get() = if (currentInningsNumber == 2 && innings2 != null) innings2 else innings1

    val isLive: Boolean
        get() = status == MatchStatus.INNINGS_1 || status == MatchStatus.INNINGS_2 || status == MatchStatus.INNINGS_BREAK

    val isCompleted: Boolean
        get() = status == MatchStatus.COMPLETED

    val isUpcoming: Boolean
        get() = status == MatchStatus.NOT_STARTED

    val battingTeamName: String
        get() = currentInnings.battingTeam.ifEmpty { if (currentInningsNumber == 1) teamA else teamB }

    val bowlingTeamName: String
        get() = currentInnings.bowlingTeam.ifEmpty { if (currentInningsNumber == 1) teamB else teamA }

    val requiredRunRate: Double?
        get() {
            if (currentInningsNumber != 2 || target == null || innings2 == null) return null
            val runsNeeded = target - innings2.totalRuns
            val ballsRemaining = (totalOvers * 6) - innings2.effectiveLegalBalls
            if (ballsRemaining <= 0 || runsNeeded <= 0) return 0.0
            return (runsNeeded.toDouble() * 6.0) / ballsRemaining
        }

    val requiredRunRateFormatted: String?
        get() = requiredRunRate?.let { ((it * 100.0).toInt() / 100.0).toString() }

    val targetStatement: String
        get() {
            if (status == MatchStatus.COMPLETED) return result
            if (currentInningsNumber == 2 && target != null && innings2 != null) {
                val runsNeeded = target - innings2.totalRuns
                val ballsRemaining = (totalOvers * 6) - innings2.effectiveLegalBalls
                if (runsNeeded <= 0) return "$battingTeamName won"
                return "$battingTeamName need $runsNeeded runs in $ballsRemaining balls"
            }
            if (status == MatchStatus.NOT_STARTED) {
                return if (venue.isNotEmpty()) "$venue • Toss pending" else "Match scheduled"
            }
            return "1st Innings in progress"
        }
}
