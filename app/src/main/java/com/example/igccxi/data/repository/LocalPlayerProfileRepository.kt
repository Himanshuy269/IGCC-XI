package com.example.igccxi.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.igccxi.domain.model.BallEvent
import com.example.igccxi.domain.model.BatterScore
import com.example.igccxi.domain.model.BowlerScore
import com.example.igccxi.domain.model.FallOfWicket
import com.example.igccxi.domain.model.Innings
import com.example.igccxi.domain.model.Match
import com.example.igccxi.domain.model.PlayerProfile
import com.example.igccxi.domain.repository.MatchRepository
import com.example.igccxi.domain.repository.MergeResult
import com.example.igccxi.domain.repository.PlayerProfileRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

/**
 * ====================================================================================
 * DATA LAYER: LOCAL PERSISTENCE REPOSITORY
 * ====================================================================================
 *
 * [LocalPlayerProfileRepository] manages offline player profiles, custom avatars,
 * and profile photos using internal JSON storage and local image files.
 *
 * JUNIOR DEVELOPER NOTE ON DISPATCHERS:
 * - [Dispatchers.Main]: For UI events and state emission only. Never run file/network I/O here!
 * - [Dispatchers.IO]: Specially designed for disk and network tasks (reading files, HTTP calls, Gson).
 * - [Dispatchers.Default]: For heavy calculations (sorting large lists, parsing complex JSON).
 *
 * Here we use [withContext(Dispatchers.IO)] whenever accessing disk files to guarantee
 * zero stutter/jank on the Android UI thread.
 */
class LocalPlayerProfileRepository(
    private val context: Context,
    private val matchRepository: MatchRepository? = null,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : PlayerProfileRepository {

    private val gson = Gson()
    private val cacheFile = File(context.filesDir, "player_profiles.json")
    private val photosDir = File(context.filesDir, "player_profiles").apply { mkdirs() }

    // Reactive StateFlow holding active player profiles in memory
    private val _profilesFlow = MutableStateFlow<List<PlayerProfile>>(emptyList())

    // Initialization job that reads JSON storage from disk on Dispatchers.IO
    private val initJob: Job = coroutineScope.launch {
        val loaded = withContext(Dispatchers.IO) { loadPersistedProfiles() }
        _profilesFlow.value = loaded
        seedFromMatches()
    }

    companion object {
        private val AVATAR_COLORS = listOf(
            0xFF1B5E20, // Green
            0xFF0D47A1, // Blue
            0xFFB71C1C, // Red
            0xFF4A148C, // Purple
            0xFFE65100, // Orange
            0xFF006064, // Cyan
            0xFF311B92, // Deep Purple
            0xFF827717  // Olive / Gold
        )

        fun assignColor(name: String): Long {
            val hash = name.trim().lowercase(Locale.ROOT).hashCode()
            val index = Math.abs(hash) % AVATAR_COLORS.size
            return AVATAR_COLORS[index]
        }
    }

    private fun loadPersistedProfiles(): List<PlayerProfile> {
        return try {
            if (cacheFile.exists() && cacheFile.length() > 0L) {
                val json = cacheFile.readText()
                val type = object : TypeToken<List<PlayerProfile>>() {}.type
                val list: List<PlayerProfile> = gson.fromJson(json, type) ?: emptyList()
                list.sortedBy { it.name.lowercase(Locale.ROOT) }
            } else {
                emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun persistProfiles(profiles: List<PlayerProfile>) {
        withContext(Dispatchers.IO) {
            try {
                val json = gson.toJson(profiles)
                cacheFile.writeText(json)
            } catch (_: Exception) {
                // Ignore persistence failures
            }
        }
    }

    override fun observeProfiles(): Flow<List<PlayerProfile>> = _profilesFlow.asStateFlow()

    override suspend fun getProfiles(): List<PlayerProfile> {
        initJob.join()
        return _profilesFlow.value
    }

    override suspend fun getProfileByName(name: String): PlayerProfile? {
        initJob.join()
        val clean = name.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) return null
        return _profilesFlow.value.find { it.name.trim().lowercase(Locale.ROOT) == clean }
    }

    override suspend fun registerPlayerName(name: String): PlayerProfile {
        initJob.join()
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return PlayerProfile(name = "")
        }

        val existing = getProfileByName(cleanName)
        if (existing != null) {
            return existing
        }

        val newProfile = PlayerProfile(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            avatarColorHex = assignColor(cleanName),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        val updated = (_profilesFlow.value + newProfile).sortedBy { it.name.lowercase(Locale.ROOT) }
        _profilesFlow.value = updated
        persistProfiles(updated)
        return newProfile
    }

    override suspend fun saveOrUpdateProfile(profile: PlayerProfile): PlayerProfile {
        val cleanName = profile.name.trim()
        val current = _profilesFlow.value.toMutableList()
        val index = current.indexOfFirst {
            it.id == profile.id || it.name.trim().equals(cleanName, ignoreCase = true)
        }

        val updatedProfile = profile.copy(
            name = cleanName,
            updatedAt = System.currentTimeMillis()
        )

        if (index >= 0) {
            current[index] = updatedProfile
        } else {
            current.add(updatedProfile)
        }

        val sorted = current.sortedBy { it.name.lowercase(Locale.ROOT) }
        _profilesFlow.value = sorted
        persistProfiles(sorted)
        return updatedProfile
    }

    override suspend fun updateProfilePhoto(name: String, photoPath: String?, avatarIcon: String?): PlayerProfile? {
        val clean = name.trim()
        if (clean.isEmpty()) return null
        val existing = getProfileByName(clean) ?: registerPlayerName(clean)
        val updated = existing.copy(
            photoPath = photoPath,
            avatarIcon = avatarIcon,
            updatedAt = System.currentTimeMillis()
        )
        return saveOrUpdateProfile(updated)
    }

    override suspend fun deleteProfile(id: String) {
        val current = _profilesFlow.value.toMutableList()
        val target = current.find { it.id == id }
        if (target?.photoPath != null) {
            try {
                File(target.photoPath).delete()
            } catch (_: Exception) {}
        }
        current.removeAll { it.id == id }
        _profilesFlow.value = current
        persistProfiles(current)
    }

    /**
     * Copies and saves an image Uri from gallery into internal private files,
     * compressing it to avoid excessive memory usage.
     */
    override suspend fun saveImageFromUri(playerName: String, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val cleanSlug = playerName.trim().lowercase(Locale.ROOT).replace("[^a-z0-9]".toRegex(), "_")
            val targetFile = File(photosDir, "player_${cleanSlug}_${System.currentTimeMillis()}.jpg")

            context.contentResolver.openInputStream(uri)?.use { input ->
                val originalBitmap = BitmapFactory.decodeStream(input) ?: return@withContext null
                
                // Scale down if larger than 512px
                val maxDim = 512
                val width = originalBitmap.width
                val height = originalBitmap.height
                val scaledBitmap = if (width > maxDim || height > maxDim) {
                    val ratio = width.toFloat() / height.toFloat()
                    val targetW: Int
                    val targetH: Int
                    if (ratio > 1f) {
                        targetW = maxDim
                        targetH = (maxDim / ratio).toInt()
                    } else {
                        targetH = maxDim
                        targetW = (maxDim * ratio).toInt()
                    }
                    Bitmap.createScaledBitmap(originalBitmap, targetW, targetH, true)
                } else {
                    originalBitmap
                }

                FileOutputStream(targetFile).use { out ->
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }
            }

            if (targetFile.exists() && targetFile.length() > 0L) {
                targetFile.absolutePath
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Seeds initial player profiles by scanning existing match scorecards once on startup.
     *
     * JUNIOR DEVELOPER NOTE ON FLOW OPERATORS:
     * - We use `.first()` instead of `.collect()` here!
     * - `.collect()` listens indefinitely to every future match update (which would re-seed
     *   on every single ball bowled, causing unnecessary CPU and disk write cycles).
     * - `.first()` takes the first snapshot emission and immediately completes.
     * - We also batch all new player additions into a single [persistProfiles] write,
     *   preventing disk thrashing.
     */
    override suspend fun seedFromMatches() = withContext(Dispatchers.IO) {
        val repo = matchRepository ?: return@withContext
        try {
            val matches = repo.observeMatches().first()
            val namesToRegister = mutableSetOf<String>()

            for (match in matches) {
                val inningsList = listOfNotNull(match.innings1, match.innings2)
                for (innings in inningsList) {
                    for (batter in innings.batters) {
                        val n = batter.name.trim()
                        if (n.isNotEmpty() && !n.startsWith("Striker", ignoreCase = true) && !n.startsWith("Non-Striker", ignoreCase = true)) {
                            namesToRegister.add(n)
                        }
                    }
                    for (bowler in innings.bowlers) {
                        val n = bowler.name.trim()
                        if (n.isNotEmpty() && !n.startsWith("Bowler", ignoreCase = true)) {
                            namesToRegister.add(n)
                        }
                    }
                }
            }

            // Register all unique player names in a single batch to avoid multiple disk writes
            val currentProfiles = _profilesFlow.value.toMutableList()
            var modified = false
            for (name in namesToRegister) {
                val clean = name.trim()
                if (clean.isNotEmpty() && currentProfiles.none { it.name.trim().equals(clean, ignoreCase = true) }) {
                    currentProfiles.add(
                        PlayerProfile(
                            id = UUID.randomUUID().toString(),
                            name = clean,
                            avatarColorHex = assignColor(clean),
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    modified = true
                }
            }

            if (modified) {
                val sorted = currentProfiles.sortedBy { it.name.lowercase(Locale.ROOT) }
                _profilesFlow.value = sorted
                persistProfiles(sorted)
            }
        } catch (_: Exception) {
            // Seeding non-critical; fails gracefully offline or when empty
        }
    }

    /**
     * ====================================================================================
     * ENTITY RESOLUTION & MERGING: UNIFY DUPLICATE PLAYER IDENTITIES
     * ====================================================================================
     *
     * Merges a duplicate player identity (e.g. "Suny") into the canonical primary player ("Sunny").
     *
     * What this accomplishes:
     * 1. Traverses all past matches in [MatchRepository] and renames/consolidates all scorecards:
     *    - Batters, scores, balls faced, boundaries, dismissals.
     *    - Bowlers, overs bowled, maidens, runs conceded, wickets.
     *    - Fall of wickets tracking and active player pointers.
     * 2. Consolidates career match counts.
     * 3. Retains or transfers profile photos and preset avatars.
     * 4. Deletes the duplicate profile record from internal storage.
     * 5. Automatically triggers [GetPlayerRankingsUseCase] recalculation with 100% unified stats!
     */
    override suspend fun mergeProfiles(primaryName: String, duplicateName: String): MergeResult = withContext(Dispatchers.IO) {
        val cleanPrimary = primaryName.trim()
        val cleanDuplicate = duplicateName.trim()

        if (cleanPrimary.isEmpty() || cleanDuplicate.isEmpty()) {
            return@withContext MergeResult(
                success = false,
                primaryPlayer = cleanPrimary,
                duplicatePlayer = cleanDuplicate,
                message = "Player names cannot be empty."
            )
        }

        if (cleanPrimary.equals(cleanDuplicate, ignoreCase = true)) {
            return@withContext MergeResult(
                success = false,
                primaryPlayer = cleanPrimary,
                duplicatePlayer = cleanDuplicate,
                message = "Cannot merge a player into themselves."
            )
        }

        initJob.join()

        // Step 1: Update historical matches in MatchRepository
        var matchesUpdatedCount = 0
        val repo = matchRepository
        if (repo != null) {
            try {
                val matches = repo.observeMatches().first()
                for (match in matches) {
                    val (updatedMatch, wasChanged) = mergePlayerInMatch(match, cleanPrimary, cleanDuplicate)
                    if (wasChanged) {
                        repo.updateMatch(updatedMatch)
                        matchesUpdatedCount++
                    }
                }
            } catch (_: Exception) {
                // If any error occurs reading matches, proceed with profile consolidation
            }
        }

        // Step 2: Consolidate PlayerProfile entities
        val current = _profilesFlow.value.toMutableList()
        val primaryIndex = current.indexOfFirst { it.name.trim().equals(cleanPrimary, ignoreCase = true) }
        val duplicateIndex = current.indexOfFirst { it.name.trim().equals(cleanDuplicate, ignoreCase = true) }

        val duplicateProfile = if (duplicateIndex >= 0) current[duplicateIndex] else null
        var primaryProfile = if (primaryIndex >= 0) current[primaryIndex] else null

        if (primaryProfile == null) {
            primaryProfile = PlayerProfile(
                id = UUID.randomUUID().toString(),
                name = cleanPrimary,
                avatarColorHex = assignColor(cleanPrimary),
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        }

        // Transfer avatar or photo if primary does not have one and duplicate does
        val photoToKeep = if (!primaryProfile.photoPath.isNullOrBlank()) {
            primaryProfile.photoPath
        } else {
            duplicateProfile?.photoPath
        }

        val avatarToKeep = if (!primaryProfile.avatarIcon.isNullOrBlank()) {
            primaryProfile.avatarIcon
        } else {
            duplicateProfile?.avatarIcon
        }

        // Safe cleanup: delete duplicate photo file ONLY if it wasn't adopted by primary
        if (duplicateProfile?.photoPath != null && duplicateProfile.photoPath != photoToKeep) {
            try {
                File(duplicateProfile.photoPath).delete()
            } catch (_: Exception) {}
        }

        val updatedPrimary = primaryProfile.copy(
            photoPath = photoToKeep,
            avatarIcon = avatarToKeep,
            matchesCount = primaryProfile.matchesCount + (duplicateProfile?.matchesCount ?: 0),
            updatedAt = System.currentTimeMillis()
        )

        // Remove duplicate profile
        if (duplicateIndex >= 0) {
            current.removeAt(duplicateIndex)
        }

        // Save updated primary
        val newPrimaryIndex = current.indexOfFirst { it.id == updatedPrimary.id || it.name.trim().equals(cleanPrimary, ignoreCase = true) }
        if (newPrimaryIndex >= 0) {
            current[newPrimaryIndex] = updatedPrimary
        } else {
            current.add(updatedPrimary)
        }

        val sorted = current.sortedBy { it.name.lowercase(Locale.ROOT) }
        _profilesFlow.value = sorted
        persistProfiles(sorted)

        MergeResult(
            success = true,
            primaryPlayer = cleanPrimary,
            duplicatePlayer = cleanDuplicate,
            matchesUpdated = matchesUpdatedCount,
            message = "Successfully merged '$cleanDuplicate' into '$cleanPrimary'. $matchesUpdatedCount past match(es) updated."
        )
    }

    /**
     * Inspects a match and substitutes all occurrences of duplicateName with primaryName,
     * merging duplicate scorecard entries if both players appear in the same match.
     */
    private fun mergePlayerInMatch(
        match: Match,
        primaryName: String,
        duplicateName: String
    ): Pair<Match, Boolean> {
        var changed = false

        fun mergeInnings(innings: Innings?): Pair<Innings?, Boolean> {
            if (innings == null) return Pair(null, false)
            var inningsChanged = false

            // Batters
            val updatedBatters = mutableListOf<BatterScore>()
            var primaryBatter = innings.batters.find { it.name.trim().equals(primaryName, ignoreCase = true) }
            val duplicateBatter = innings.batters.find { it.name.trim().equals(duplicateName, ignoreCase = true) }

            if (duplicateBatter != null) {
                inningsChanged = true
                if (primaryBatter != null) {
                    // Both existed in the same innings -> consolidate stats into primary
                    val consolidated = primaryBatter.copy(
                        runs = primaryBatter.runs + duplicateBatter.runs,
                        ballsFaced = primaryBatter.ballsFaced + duplicateBatter.ballsFaced,
                        fours = primaryBatter.fours + duplicateBatter.fours,
                        sixes = primaryBatter.sixes + duplicateBatter.sixes,
                        isOut = primaryBatter.isOut || duplicateBatter.isOut,
                        dismissal = if (primaryBatter.isOut) primaryBatter.dismissal else duplicateBatter.dismissal
                    )
                    primaryBatter = consolidated
                    for (b in innings.batters) {
                        if (b.id == primaryBatter.id) {
                            updatedBatters.add(consolidated)
                        } else if (b.id != duplicateBatter.id) {
                            updatedBatters.add(b)
                        }
                    }
                } else {
                    // Only duplicate existed -> rename to primary
                    for (b in innings.batters) {
                        if (b.id == duplicateBatter.id) {
                            updatedBatters.add(b.copy(name = primaryName))
                        } else {
                            updatedBatters.add(b)
                        }
                    }
                }
            } else {
                updatedBatters.addAll(innings.batters)
            }

            // Dismissal strings in other batters (e.g., "b Suny", "c Suny b ...")
            val regex = Regex("(?i)\\b${Regex.escape(duplicateName)}\\b")
            val sanitizedBatters = updatedBatters.map { b ->
                if (b.dismissal.contains(duplicateName, ignoreCase = true)) {
                    inningsChanged = true
                    b.copy(dismissal = b.dismissal.replace(regex, primaryName))
                } else {
                    b
                }
            }

            // Bowlers
            val updatedBowlers = mutableListOf<BowlerScore>()
            var primaryBowler = innings.bowlers.find { it.name.trim().equals(primaryName, ignoreCase = true) }
            val duplicateBowler = innings.bowlers.find { it.name.trim().equals(duplicateName, ignoreCase = true) }

            if (duplicateBowler != null) {
                inningsChanged = true
                if (primaryBowler != null) {
                    // Both existed in same innings -> consolidate bowling figures
                    val totalBalls = primaryBowler.totalBalls + duplicateBowler.totalBalls
                    val consolidated = primaryBowler.copy(
                        oversBowled = totalBalls / 6,
                        ballsBowledInOver = totalBalls % 6,
                        maidens = primaryBowler.maidens + duplicateBowler.maidens,
                        runsConceded = primaryBowler.runsConceded + duplicateBowler.runsConceded,
                        wickets = primaryBowler.wickets + duplicateBowler.wickets
                    )
                    primaryBowler = consolidated
                    for (bw in innings.bowlers) {
                        if (bw.id == primaryBowler.id) {
                            updatedBowlers.add(consolidated)
                        } else if (bw.id != duplicateBowler.id) {
                            updatedBowlers.add(bw)
                        }
                    }
                } else {
                    for (bw in innings.bowlers) {
                        if (bw.id == duplicateBowler.id) {
                            updatedBowlers.add(bw.copy(name = primaryName))
                        } else {
                            updatedBowlers.add(bw)
                        }
                    }
                }
            } else {
                updatedBowlers.addAll(innings.bowlers)
            }

            // Fall of Wickets
            val updatedFOW = innings.fallOfWickets.map { fow ->
                if (fow.batterName.trim().equals(duplicateName, ignoreCase = true)) {
                    inningsChanged = true
                    val targetBatterId = primaryBatter?.id ?: fow.batterId
                    fow.copy(batterName = primaryName, batterId = targetBatterId)
                } else {
                    fow
                }
            }

            // Recent Balls text
            val updatedBalls = innings.recentBalls.map { ball ->
                if (ball.displayText.contains(duplicateName, ignoreCase = true)) {
                    inningsChanged = true
                    ball.copy(displayText = ball.displayText.replace(regex, primaryName))
                } else {
                    ball
                }
            }

            // Striker / Non-striker / Bowler active IDs redirect if duplicate was removed
            var strikerId = innings.currentStrikerId
            var nonStrikerId = innings.currentNonStrikerId
            var bowlerId = innings.currentBowlerId

            if (duplicateBatter != null && primaryBatter != null) {
                if (strikerId == duplicateBatter.id) strikerId = primaryBatter.id
                if (nonStrikerId == duplicateBatter.id) nonStrikerId = primaryBatter.id
            }
            if (duplicateBowler != null && primaryBowler != null) {
                if (bowlerId == duplicateBowler.id) bowlerId = primaryBowler.id
            }

            val finalInnings = innings.copy(
                batters = sanitizedBatters,
                bowlers = updatedBowlers,
                fallOfWickets = updatedFOW,
                recentBalls = updatedBalls,
                currentStrikerId = strikerId,
                currentNonStrikerId = nonStrikerId,
                currentBowlerId = bowlerId
            )

            return Pair(finalInnings, inningsChanged)
        }

        val (newInnings1, in1Changed) = mergeInnings(match.innings1)
        val (newInnings2, in2Changed) = mergeInnings(match.innings2)

        var newCommonPlayer = match.commonPlayerName
        if (newCommonPlayer.trim().equals(duplicateName, ignoreCase = true)) {
            newCommonPlayer = primaryName
            changed = true
        }

        if (in1Changed || in2Changed) {
            changed = true
        }

        val finalMatch = match.copy(
            innings1 = newInnings1 ?: match.innings1,
            innings2 = newInnings2 ?: match.innings2,
            commonPlayerName = newCommonPlayer
        )

        return Pair(finalMatch, changed)
    }
}
