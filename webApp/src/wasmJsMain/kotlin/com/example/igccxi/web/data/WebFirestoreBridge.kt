package com.example.igccxi.web.data

import com.example.igccxi.shared.domain.RankingAggregator
import com.example.igccxi.shared.model.Match
import com.example.igccxi.shared.model.RankingsContainer
import com.example.igccxi.shared.repository.MatchRepository
import com.example.igccxi.shared.repository.PresenceRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@JsFun("() => window.igccFirebase ? window.igccFirebase.matchesJson : '[]'")
private external fun jsGetMatchesJson(): String

@JsFun("() => window.igccFirebase ? window.igccFirebase.activeUsersCount : 1")
private external fun jsGetActiveUsersCount(): Int

@JsFun("() => window.igccFirebase ? (window.igccFirebase.currentUserId || '') : ''")
private external fun jsGetCurrentUserId(): String

@JsFun("() => window.igccFirebase ? Boolean(window.igccFirebase.isLoaded) : false")
private external fun jsIsLoaded(): Boolean

@JsFun("() => window.igccFirebase ? (window.igccFirebase.error || '') : ''")
private external fun jsGetError(): String

@JsFun("(callback) => { window.onIgccMatchesUpdated = callback; }")
private external fun jsSetOnMatchesUpdated(callback: (String) -> Unit)

@JsFun("(callback) => { window.onIgccActiveUsersUpdated = callback; }")
private external fun jsSetOnActiveUsersUpdated(callback: (Int) -> Unit)

@JsFun("(callback) => { window.onIgccAuthUpdated = callback; }")
private external fun jsSetOnAuthUpdated(callback: (String) -> Unit)

@JsFun("(callback) => { window.onIgccMutationResult = callback; }")
private external fun jsSetOnMutationResult(callback: (String) -> Unit)

@JsFun("(matchJson) => { if (window.igccFirebase) window.igccFirebase.createMatch(matchJson); }")
private external fun jsCreateMatch(matchJson: String)

@JsFun("(matchId, matchJson) => { if (window.igccFirebase) window.igccFirebase.updateMatch(matchId, matchJson); }")
private external fun jsUpdateMatch(matchId: String, matchJson: String)

@JsFun("(matchId) => { if (window.igccFirebase) window.igccFirebase.deleteMatch(matchId); }")
private external fun jsDeleteMatch(matchId: String)

@JsFun("(matchId, callback) => { if (window.igccFirebase) window.igccFirebase.observeMatchById(matchId, callback); }")
private external fun jsObserveMatchById(matchId: String, callback: (String) -> Unit)

object WebFirestoreBridge : MatchRepository, PresenceRepository {
    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        encodeDefaults = true
    }

    fun isLoaded(): Boolean = jsIsLoaded()
    fun getError(): String = jsGetError()
    fun getActiveUsersCount(): Int = jsGetActiveUsersCount()
    fun getCurrentUserId(): String = jsGetCurrentUserId()
    fun getCurrentMatches(): List<Match> = parseMatches(jsGetMatchesJson())

    fun observeMatchesCallback(onUpdate: (List<Match>) -> Unit) {
        if (jsIsLoaded()) {
            onUpdate(parseMatches(jsGetMatchesJson()))
        }
        jsSetOnMatchesUpdated { jsonStr ->
            onUpdate(parseMatches(jsonStr))
        }
    }

    fun observeActiveUsersCallback(onUpdate: (Int) -> Unit) {
        onUpdate(jsGetActiveUsersCount())
        jsSetOnActiveUsersUpdated { count ->
            onUpdate(count)
        }
    }

    fun observeAuthCallback(onUpdate: (String) -> Unit) {
        val current = jsGetCurrentUserId()
        if (current.isNotEmpty()) onUpdate(current)
        jsSetOnAuthUpdated { uid ->
            onUpdate(uid)
        }
    }

    override fun getMatches(): Flow<List<Match>> = callbackFlow {
        if (jsIsLoaded()) {
            trySend(parseMatches(jsGetMatchesJson()))
        }
        jsSetOnMatchesUpdated { jsonStr ->
            trySend(parseMatches(jsonStr))
        }
        awaitClose {
            jsSetOnMatchesUpdated { }
        }
    }

    override fun getMatchById(matchId: String): Flow<Match?> = callbackFlow {
        jsObserveMatchById(matchId) { jsonStr ->
            if (jsonStr.isBlank()) {
                trySend(null)
            } else {
                val parsed = try {
                    jsonParser.decodeFromString<Match>(jsonStr)
                } catch (_: Exception) {
                    null
                }
                if (parsed != null && RankingAggregator.isPurgedMatch(parsed)) {
                    trySend(null)
                } else {
                    trySend(parsed)
                }
            }
        }
        awaitClose {
            jsObserveMatchById("") { }
        }
    }

    override fun getRankings(): Flow<RankingsContainer> =
        getMatches().map { RankingAggregator.calculateRankings(it) }

    override fun observeActiveUsersCount(): Flow<Int> = callbackFlow {
        trySend(jsGetActiveUsersCount())
        jsSetOnActiveUsersUpdated { count ->
            trySend(count)
        }
        awaitClose {
            jsSetOnActiveUsersUpdated { }
        }
    }

    override suspend fun createMatch(match: Match): Result<String> {
        return try {
            val payload = jsonParser.encodeToString(match)
            jsCreateMatch(payload)
            Result.success(match.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateMatch(match: Match): Result<Unit> {
        return try {
            val payload = jsonParser.encodeToString(match)
            jsUpdateMatch(match.id, payload)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteMatch(matchId: String): Result<Unit> {
        return try {
            jsDeleteMatch(matchId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun triggerCreateMatch(match: Match, onResult: (String) -> Unit) {
        jsSetOnMutationResult(onResult)
        jsCreateMatch(jsonParser.encodeToString(match))
    }

    fun triggerUpdateMatch(match: Match, onResult: (String) -> Unit) {
        jsSetOnMutationResult(onResult)
        jsUpdateMatch(match.id, jsonParser.encodeToString(match))
    }

    fun triggerDeleteMatch(matchId: String, onResult: (String) -> Unit) {
        jsSetOnMutationResult(onResult)
        jsDeleteMatch(matchId)
    }

    private fun parseMatches(jsonStr: String): List<Match> {
        if (jsonStr.isBlank() || jsonStr == "[]") return emptyList()
        return try {
            val raw = jsonParser.decodeFromString<List<Match>>(jsonStr)
            raw.filterNot { RankingAggregator.isPurgedMatch(it) }
        } catch (e: Exception) {
            println("Error parsing Firestore matches JSON: ${e.message}")
            emptyList()
        }
    }
}
