package com.example.igccxi.domain.util

import com.example.igccxi.domain.model.PlayerProfile
import java.util.Locale

/**
 * ====================================================================================
 * UTILITY LAYER: STRING SIMILARITY & TYPO DETECTION FOR PLAYER NAMES
 * ====================================================================================
 *
 * Implements Levenshtein edit distance and normalized similarity scoring to prevent
 * accidental player profile duplicates (e.g., "suny" or "sunyy" when "Sunny" exists).
 */
object PlayerSimilarityUtils {

    /**
     * Calculates the standard Levenshtein distance between two strings:
     * the minimum number of single-character edits (insertions, deletions, or substitutions)
     * required to change one string into the other.
     */
    fun levenshteinDistance(s1: String, s2: String): Int {
        val a = s1.trim().lowercase(Locale.ROOT)
        val b = s2.trim().lowercase(Locale.ROOT)
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                dp[j] = if (a[i - 1] == b[j - 1]) {
                    prev
                } else {
                    1 + minOf(prev, dp[j], dp[j - 1])
                }
                prev = temp
            }
        }
        return dp[b.length]
    }

    /**
     * Returns a normalized similarity score between 0.0 (completely different) and 1.0 (identical).
     */
    fun similarity(s1: String, s2: String): Double {
        val a = s1.trim().lowercase(Locale.ROOT)
        val b = s2.trim().lowercase(Locale.ROOT)
        if (a == b) return 1.0
        val maxLen = maxOf(a.length, b.length)
        if (maxLen == 0) return 1.0
        val dist = levenshteinDistance(a, b)
        return (maxLen - dist).toDouble() / maxLen.toDouble()
    }

    /**
     * Determines whether an input string is likely a misspelling/typo of an existing player name.
     *
     * Rules:
     * - Minimum length of 3 characters to avoid false positives on 1 or 2 letter prefixes.
     * - If the candidate already starts with or contains the query, it is treated as a standard
     *   substring/prefix match rather than a typo.
     * - Distance of 1: Always a typo for words of length >= 3 (e.g. "suny" vs "Sunny", "sunyy" vs "Sunny").
     * - Distance of 2: Considered a typo if length >= 4 and similarity >= 0.60 (e.g. "suni" vs "Sunny").
     */
    fun isPotentialTypo(input: String, candidate: String): Boolean {
        val a = input.trim().lowercase(Locale.ROOT)
        val b = candidate.trim().lowercase(Locale.ROOT)
        if (a.isEmpty() || b.isEmpty()) return false
        if (a == b) return false

        // Substrings / prefixes are handled by regular autocomplete
        if (b.startsWith(a) || b.contains(a)) return false

        val minLen = minOf(a.length, b.length)
        val maxLen = maxOf(a.length, b.length)
        if (minLen < 3) return false

        val dist = levenshteinDistance(a, b)

        // 1 edit away: e.g. "suny" <-> "sunny", "sunyy" <-> "sunny"
        if (dist == 1) return true

        // 2 edits away with acceptable similarity ratio: e.g. "suni" <-> "sunny" (len 4-5, dist 2, sim 0.60)
        if (dist == 2 && minLen >= 4 && similarity(a, b) >= 0.55) return true

        return false
    }

    /**
     * Finds existing saved player profiles that are potential typo targets for the given query,
     * sorted by closest similarity first.
     */
    fun findTypoMatches(
        query: String,
        candidates: List<PlayerProfile>,
        maxMatches: Int = 3
    ): List<PlayerProfile> {
        val cleanQuery = query.trim()
        if (cleanQuery.length < 3) return emptyList()

        return candidates
            .filter { isPotentialTypo(cleanQuery, it.name) }
            .sortedByDescending { similarity(cleanQuery, it.name) }
            .take(maxMatches)
    }
}
