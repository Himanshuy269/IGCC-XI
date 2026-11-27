package com.example.igccxi.shared.repository

import com.example.igccxi.shared.model.Match
import com.example.igccxi.shared.model.RankingsContainer
import kotlinx.coroutines.flow.Flow

/**
 * Shared repository contract for reading, writing, and observing match data.
 * Both Android and Web clients connect to the same Cloud Firestore database.
 */
interface MatchRepository {
    fun getMatches(): Flow<List<Match>>
    fun getMatchById(matchId: String): Flow<Match?>
    fun getRankings(): Flow<RankingsContainer>
    suspend fun createMatch(match: Match): Result<String>
    suspend fun updateMatch(match: Match): Result<Unit>
    suspend fun deleteMatch(matchId: String): Result<Unit>
}

interface PresenceRepository {
    fun observeActiveUsersCount(): Flow<Int>
}
