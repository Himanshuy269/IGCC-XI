package com.example.igccxi.domain.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class BallType {
    NORMAL,
    WIDE,
    NO_BALL,
    WICKET,
    BYE,
    LEG_BYE
}

data class BallEvent(
    val id: String = "",
    val type: BallType = BallType.NORMAL,
    val runsOffBat: Int = 0,
    val extraRuns: Int = 0,
    @get:PropertyName("isLegalBall") @set:PropertyName("isLegalBall")
    var isLegalBall: Boolean = true,
    @get:PropertyName("isWicket") @set:PropertyName("isWicket")
    var isWicket: Boolean = false,
    val batterId: String = "",
    val bowlerId: String = "",
    val displayText: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    @get:Exclude
    val isActuallyLegalBall: Boolean
        get() = type != BallType.WIDE && type != BallType.NO_BALL
}

data class FallOfWicket(
    val batterId: String = "",
    val batterName: String = "",
    val score: Int = 0,
    val wicketNumber: Int = 0,
    val oversFormatted: String = ""
)

data class Extras(
    val wides: Int = 0,
    val noBalls: Int = 0,
    val byes: Int = 0,
    val legByes: Int = 0
) {
    @get:Exclude
    val total: Int
        get() = wides + noBalls + byes + legByes
}

data class BatterScore(
    val id: String = "",
    val name: String = "",
    val runs: Int = 0,
    val ballsFaced: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    @get:PropertyName("isOut") @set:PropertyName("isOut")
    var isOut: Boolean = false,
    val dismissal: String = "" // "b Bowler", "c Fielder b Bowler", "run out", "not out"
) {
    @get:Exclude
    val strikeRate: Double
        get() = if (ballsFaced > 0) (runs.toDouble() * 100.0) / ballsFaced else 0.0

    @get:Exclude
    val strikeRateFormatted: String
        get() = String.format(Locale.US, "%.1f", strikeRate)
}

data class BowlerScore(
    val id: String = "",
    val name: String = "",
    val oversBowled: Int = 0,
    val ballsBowledInOver: Int = 0, // 0..5
    val maidens: Int = 0,
    val runsConceded: Int = 0,
    val wickets: Int = 0
) {
    @get:Exclude
    val oversFormatted: String
        get() = "$oversBowled.$ballsBowledInOver"

    @get:Exclude
    val totalBalls: Int
        get() = (oversBowled * 6) + ballsBowledInOver

    @get:Exclude
    val economyRate: Double
        get() = if (totalBalls > 0) (runsConceded.toDouble() * 6.0) / totalBalls else 0.0

    @get:Exclude
    val economyFormatted: String
        get() = String.format(Locale.US, "%.2f", economyRate)
}

data class Innings(
    val inningsNumber: Int = 1,
    val battingTeam: String = "",
    val bowlingTeam: String = "",
    val totalRuns: Int = 0,
    val wickets: Int = 0,
    val oversBowled: Int = 0,
    val ballsBowledInOver: Int = 0, // 0 to 5
    @get:PropertyName("isCompleted") @set:PropertyName("isCompleted")
    var isCompleted: Boolean = false,
    val currentStrikerId: String = "",
    val currentNonStrikerId: String = "",
    val currentBowlerId: String = "",
    val batters: List<BatterScore> = emptyList(),
    val bowlers: List<BowlerScore> = emptyList(),
    val extras: Extras = Extras(),
    val recentBalls: List<BallEvent> = emptyList(), // recent balls for ticker & undo
    val fallOfWickets: List<FallOfWicket> = emptyList()
) {
    @get:Exclude
    val totalLegalBalls: Int
        get() = (oversBowled * 6) + ballsBowledInOver

    @get:Exclude
    val oversFormatted: String
        get() = "$oversBowled.$ballsBowledInOver"

    @get:Exclude
    val currentRunRate: Double
        get() = if (totalLegalBalls > 0) (totalRuns.toDouble() * 6.0) / totalLegalBalls else 0.0

    @get:Exclude
    val currentRunRateFormatted: String
        get() = String.format(Locale.US, "%.2f", currentRunRate)

    fun getStriker(): BatterScore? = batters.find { it.id == currentStrikerId }
    fun getNonStriker(): BatterScore? = batters.find { it.id == currentNonStrikerId }
    fun getCurrentBowler(): BowlerScore? = bowlers.find { it.id == currentBowlerId }

    /**
     * Returns fall of wickets recorded, or reconstructs from recent balls / out batters as fallback.
     */
    @Exclude
    fun getEffectiveFallOfWickets(): List<FallOfWicket> {
        if (fallOfWickets.isNotEmpty()) return fallOfWickets

        // Fallback reconstruction from recentBalls if match was scored prior to fallOfWickets tracking
        val reconstructed = mutableListOf<FallOfWicket>()
        var runningRuns = 0
        var wktCount = 0
        var legalBalls = 0

        for (ball in recentBalls) {
            runningRuns += ball.runsOffBat + ball.extraRuns
            if (ball.isActuallyLegalBall) legalBalls++
            if (ball.isWicket) {
                wktCount++
                val bName = batters.find { it.id == ball.batterId }?.name ?: "Batter $wktCount"
                val ov = legalBalls / 6
                val bl = legalBalls % 6
                val ovStr = if (bl == 0) "$ov.0" else "$ov.$bl"
                reconstructed.add(
                    FallOfWicket(
                        batterId = ball.batterId,
                        batterName = bName,
                        score = runningRuns,
                        wicketNumber = wktCount,
                        oversFormatted = ovStr
                    )
                )
            }
        }

        if (reconstructed.isNotEmpty()) return reconstructed

        // Secondary fallback from batters with isOut=true
        val outBatters = batters.filter { it.isOut }
        return outBatters.mapIndexed { idx, b ->
            FallOfWicket(
                batterId = b.id,
                batterName = b.name,
                score = b.runs,
                wicketNumber = idx + 1,
                oversFormatted = "-"
            )
        }
    }
}

data class Match(
    val id: String = "",
    val teamA: String = "",
    val teamB: String = "",
    val date: String = "", // Format: "YYYY-MM-DD" for easy filtering
    val time: String = "", // Format: "hh:mm a" (e.g. "07:30 PM")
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
    val tossDecision: String = "bat", // "bat" or "bowl"
    val commonPlayerName: String = "", // Gully Cricket: Common player who bats and bowls for both teams
    val createdAt: Long = System.currentTimeMillis()
) {
    @get:Exclude
    val formattedTime: String
        get() {
            if (time.isNotBlank()) return time
            return if (createdAt > 0L) {
                try {
                    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(createdAt))
                } catch (_: Exception) {
                    ""
                }
            } else ""
        }

    @get:Exclude
    val formattedDateTime: String
        get() {
            val t = formattedTime
            return when {
                date.isNotBlank() && t.isNotBlank() -> "$date • $t"
                date.isNotBlank() -> date
                t.isNotBlank() -> t
                else -> ""
            }
        }

    @get:Exclude
    val hasCommonPlayer: Boolean
        get() = commonPlayerName.trim().isNotEmpty()

    fun isCommonPlayer(name: String?): Boolean {
        if (name.isNullOrBlank()) return false
        val cleanName = name.trim()
        val cmn = commonPlayerName.trim()
        return (cmn.isNotEmpty() && cleanName.equals(cmn, ignoreCase = true)) ||
                cleanName.contains("(CMN)", ignoreCase = true) ||
                cleanName.contains("[CMN]", ignoreCase = true)
    }

    @get:Exclude
    val maxWickets: Int
        get() = maxOf(1, playersPerTeam)

    @get:Exclude
    val isScorable: Boolean
        get() = status == MatchStatus.INNINGS_1 || status == MatchStatus.INNINGS_2

    @get:Exclude
    val currentInnings: Innings
        get() = if (currentInningsNumber == 1) innings1 else (innings2 ?: innings1)

    @get:Exclude
    val currentBattingTeam: String
        get() = currentInnings.battingTeam

    @get:Exclude
    val currentBowlingTeam: String
        get() = currentInnings.bowlingTeam
}
