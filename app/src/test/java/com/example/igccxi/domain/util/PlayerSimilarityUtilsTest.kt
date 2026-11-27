package com.example.igccxi.domain.util

import com.example.igccxi.domain.model.PlayerProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerSimilarityUtilsTest {

    @Test
    fun testLevenshteinDistance() {
        assertEquals(0, PlayerSimilarityUtils.levenshteinDistance("sunny", "Sunny"))
        assertEquals(1, PlayerSimilarityUtils.levenshteinDistance("suny", "sunny"))
        assertEquals(1, PlayerSimilarityUtils.levenshteinDistance("sunyy", "sunny"))
        assertEquals(2, PlayerSimilarityUtils.levenshteinDistance("suni", "sunny"))
        assertEquals(5, PlayerSimilarityUtils.levenshteinDistance("sunny", ""))
    }

    @Test
    fun testSimilarityRatio() {
        assertEquals(1.0, PlayerSimilarityUtils.similarity("Sunny", "sunny"), 0.001)
        val simSuny = PlayerSimilarityUtils.similarity("suny", "sunny")
        assertTrue(simSuny >= 0.8) // 4 out of 5 match -> 0.8
    }

    @Test
    fun testTypoDetection_forDirectUserExamples() {
        // Direct user examples:
        // "if a player name is sunny, by mistake someone entered suny or sunyy"
        assertTrue(
            "Expected 'suny' to be detected as typo for 'Sunny'",
            PlayerSimilarityUtils.isPotentialTypo("suny", "Sunny")
        )
        assertTrue(
            "Expected 'sunyy' to be detected as typo for 'Sunny'",
            PlayerSimilarityUtils.isPotentialTypo("sunyy", "Sunny")
        )
        assertTrue(
            "Expected 'suni' to be detected as typo for 'Sunny'",
            PlayerSimilarityUtils.isPotentialTypo("suni", "Sunny")
        )

        // Other common cricket player typos
        assertTrue(
            "Expected 'vrat' to be detected as typo for 'Virat'",
            PlayerSimilarityUtils.isPotentialTypo("vrat", "Virat")
        )
        assertTrue(
            "Expected 'roith' to be detected as typo for 'Rohit'",
            PlayerSimilarityUtils.isPotentialTypo("roith", "Rohit")
        )
    }

    @Test
    fun testTypoDetection_doesNotFlagExactOrPrefixMatches() {
        // Exact matches should not be flagged as typo (they are exact matches!)
        assertFalse(PlayerSimilarityUtils.isPotentialTypo("Sunny", "Sunny"))
        assertFalse(PlayerSimilarityUtils.isPotentialTypo("sunny", "Sunny"))

        // Short prefixes (e.g. 1 or 2 letters) are standard autocomplete prefixes, not typos
        assertFalse(PlayerSimilarityUtils.isPotentialTypo("s", "Sunny"))
        assertFalse(PlayerSimilarityUtils.isPotentialTypo("su", "Sunny"))
        assertFalse(PlayerSimilarityUtils.isPotentialTypo("sun", "Sunny"))

        // Completely unrelated names should not match
        assertFalse(PlayerSimilarityUtils.isPotentialTypo("bumrah", "Sunny"))
    }

    @Test
    fun testFindTypoMatches() {
        val sunnyProfile = PlayerProfile(name = "Sunny", matchesCount = 10)
        val rohitProfile = PlayerProfile(name = "Rohit", matchesCount = 8)
        val kohliProfile = PlayerProfile(name = "Virat", matchesCount = 12)

        val profiles = listOf(sunnyProfile, rohitProfile, kohliProfile)

        val matchesForSuny = PlayerSimilarityUtils.findTypoMatches("suny", profiles)
        assertEquals(1, matchesForSuny.size)
        assertEquals("Sunny", matchesForSuny[0].name)

        val matchesForSunyy = PlayerSimilarityUtils.findTypoMatches("sunyy", profiles)
        assertEquals(1, matchesForSunyy.size)
        assertEquals("Sunny", matchesForSunyy[0].name)
    }
}
