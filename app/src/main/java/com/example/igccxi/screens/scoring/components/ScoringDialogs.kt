package com.example.igccxi.screens.scoring.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChangeCircle
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.ui.components.CommonPlayerBadge
import com.example.igccxi.ui.theme.CricketExtraAmber
import com.example.igccxi.ui.theme.CricketGold
import com.example.igccxi.ui.theme.CricketGreenPrimary
import com.example.igccxi.ui.theme.CricketSixPurple
import com.example.igccxi.ui.theme.CricketWicketContainer
import com.example.igccxi.ui.theme.CricketWicketRed
import com.example.igccxi.domain.model.PlayerProfile
import com.example.igccxi.ui.components.PlayerAutocompleteTextField

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RetireHurtDialog(
    strikerName: String = "",
    nonStrikerName: String = "",
    strikerId: String = "",
    nonStrikerId: String = "",
    initialBatterId: String? = null,
    existingBatterNames: List<String> = emptyList(),
    isBattingAlone: Boolean = false,
    allProfiles: List<PlayerProfile> = emptyList(),
    onRequestAddProfile: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (retiringBatterId: String, newBatterName: String, isRetiredOut: Boolean) -> Unit
) {
    val effectiveInitial = when {
        initialBatterId == nonStrikerId && nonStrikerId.isNotBlank() -> false
        else -> true // default to striker
    }
    var isStrikerRetiring by remember { mutableStateOf(effectiveInitial) }
    var isRetiredOut by remember { mutableStateOf(false) }
    var newBatter by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val cleanName = newBatter.trim()
    val isDuplicate = !isBattingAlone && cleanName.isNotEmpty() &&
            existingBatterNames.any { it.trim().equals(cleanName, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🏥", fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isRetiredOut) "Retire Batter (Retired Out)" else "Retire Hurt / Illness",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "MCC Law 25: Batter leaves crease without bowler wicket",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Rule note
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isRetiredOut) {
                                "⚠️ Retired Out: Treated as a team dismissal. Bowler is NOT credited with a wicket, and legal balls do NOT advance."
                            } else {
                                "ℹ️ Retired Hurt (Not Out): Batter retires due to injury or illness. Team wickets count does NOT increment, bowler gets NO wicket, and over does NOT advance."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Retirement Type Selection
                Text(
                    text = "Retirement Reason:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isRetiredOut,
                        onClick = { isRetiredOut = false },
                        label = { Text("Retired Hurt (Not Out)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1.1f)
                    )
                    FilterChip(
                        selected = isRetiredOut,
                        onClick = { isRetiredOut = true },
                        label = { Text("Retired Out", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(0.9f)
                    )
                }

                // If 2 batters at crease: select who retires
                if (!isBattingAlone && nonStrikerName.isNotBlank()) {
                    Text(
                        text = "Which batter is retiring?",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = isStrikerRetiring,
                            onClick = { isStrikerRetiring = true },
                            label = { Text("${strikerName.ifEmpty { "Striker" }} (Striker)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = !isStrikerRetiring,
                            onClick = { isStrikerRetiring = false },
                            label = { Text("${nonStrikerName.ifEmpty { "Non-Striker" }} (Non-Striker)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Incoming replacement batter
                if (!isBattingAlone) {
                    PlayerAutocompleteTextField(
                        value = newBatter,
                        onValueChange = {
                            newBatter = it
                            validationError = null
                        },
                        label = "Replacement Batter Name *",
                        placeholder = "Type name (e.g. Virat)",
                        allProfiles = allProfiles,
                        onRequestAddProfile = onRequestAddProfile,
                        isError = isDuplicate || validationError != null,
                        supportingText = {
                            if (isDuplicate) {
                                Text(
                                    text = "Duplicate: '$cleanName' has already batted or is at crease",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp
                                )
                            } else if (validationError != null) {
                                Text(
                                    text = validationError ?: "",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "⚡ Lone batter retiring hurt will complete the innings.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isDuplicate) {
                        validationError = "Duplicate player name not allowed in same innings"
                        return@Button
                    }
                    if (!isBattingAlone && cleanName.isEmpty()) {
                        validationError = "Please enter replacement batter name"
                        return@Button
                    }
                    val targetId = if (isStrikerRetiring) strikerId else nonStrikerId
                    onConfirm(targetId, cleanName, isRetiredOut)
                },
                enabled = !isDuplicate && (isBattingAlone || cleanName.isNotEmpty()),
                colors = ButtonDefaults.buttonColors(containerColor = CricketWicketRed),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (isRetiredOut) "Confirm Retired Out" else "Confirm Retire Hurt",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WicketDialog(
    existingBatterNames: List<String> = emptyList(),
    strikerName: String = "",
    nonStrikerName: String = "",
    currentBowlerName: String = "",
    existingBowlerNames: List<String> = emptyList(),
    commonPlayerName: String = "",
    currentWickets: Int = 0,
    maxWickets: Int = 10,
    isBattingAlone: Boolean = false,
    allProfiles: List<PlayerProfile> = emptyList(),
    onRequestAddProfile: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (
        dismissal: String,
        newBatterName: String,
        isStrikerOut: Boolean,
        isIllegalBall: Boolean,
        isWide: Boolean,
        isNoBall: Boolean
    ) -> Unit
) {
    val commonDismissals = listOf("Bowled", "Caught", "LBW", "Run Out", "Stumped", "Hit Wicket", "Retired Hurt", "Boundary Paar")
    var selectedDismissal by remember { mutableStateOf("Bowled") }
    var bowlerName by remember(currentBowlerName) { mutableStateOf(currentBowlerName.trim()) }
    var fielderName by remember { mutableStateOf("") }
    var isCaughtAndBowled by remember { mutableStateOf(false) }
    var isStrikerOut by remember { mutableStateOf(true) }
    var newBatter by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var deliveryMode by remember { mutableStateOf("Legal") } // "Legal", "Wide", "No-Ball"

    val isRetireHurt = selectedDismissal.equals("Retired Hurt", ignoreCase = true)
    val isRunOut = selectedDismissal.equals("Run Out", ignoreCase = true)
    val isBoundaryPaar = selectedDismissal.equals("Boundary Paar", ignoreCase = true)
    val isCaught = selectedDismissal.equals("Caught", ignoreCase = true)
    val isStumped = selectedDismissal.equals("Stumped", ignoreCase = true)

    val effectiveBowler = bowlerName.trim().ifEmpty { currentBowlerName.trim() }
    val cleanFielder = fielderName.trim()

    val constructedDismissal = when (selectedDismissal) {
        "Bowled" -> if (effectiveBowler.isNotEmpty()) "b $effectiveBowler" else "bowled"
        "Caught" -> {
            when {
                isCaughtAndBowled -> if (effectiveBowler.isNotEmpty()) "c & b $effectiveBowler" else "c & b"
                cleanFielder.isNotEmpty() && effectiveBowler.isNotEmpty() -> "c $cleanFielder b $effectiveBowler"
                cleanFielder.isNotEmpty() -> "c $cleanFielder"
                effectiveBowler.isNotEmpty() -> "caught b $effectiveBowler"
                else -> "caught"
            }
        }
        "LBW" -> if (effectiveBowler.isNotEmpty()) "lbw b $effectiveBowler" else "lbw"
        "Stumped" -> {
            val suffix = if (deliveryMode == "Wide") " (wide)" else ""
            when {
                cleanFielder.isNotEmpty() && effectiveBowler.isNotEmpty() -> "st $cleanFielder b $effectiveBowler$suffix"
                cleanFielder.isNotEmpty() -> "st $cleanFielder$suffix"
                effectiveBowler.isNotEmpty() -> "st b $effectiveBowler$suffix"
                else -> "stumped$suffix"
            }
        }
        "Hit Wicket" -> if (effectiveBowler.isNotEmpty()) "hit wicket b $effectiveBowler" else "hit wicket"
        "Run Out" -> {
            val deliverySuffix = when (deliveryMode) {
                "Wide" -> " (wide)"
                "No-Ball" -> " (no-ball)"
                else -> ""
            }
            if (cleanFielder.isNotEmpty()) "run out ($cleanFielder)$deliverySuffix" else "run out$deliverySuffix"
        }
        "Retired Hurt" -> "Retired Hurt"
        "Boundary Paar" -> {
            if (effectiveBowler.isNotEmpty()) "boundary paar (b $effectiveBowler)" else "boundary paar"
        }
        else -> {
            if (effectiveBowler.isNotEmpty()) "${selectedDismissal.lowercase()} b $effectiveBowler" else selectedDismissal.lowercase()
        }
    }

    val isAllOutWicket = isBattingAlone || (!isRetireHurt && currentWickets + 1 >= maxWickets)
    val isTransitionToLoneBatsman = !isAllOutWicket && (!isRetireHurt && currentWickets + 1 == maxWickets - 1)
    val noNextBatterRequired = isAllOutWicket || isTransitionToLoneBatsman
    val cleanName = newBatter.trim()
    val isDuplicate = !noNextBatterRequired && cleanName.isNotEmpty() &&
        existingBatterNames.any { it.trim().equals(cleanName, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = CricketWicketContainer,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SportsCricket,
                            contentDescription = null,
                            tint = CricketWicketRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = when {
                            isAllOutWicket -> "Record Final Wicket (All Out)"
                            isTransitionToLoneBatsman -> "Record Wicket #${currentWickets + 1} (Lone Batsman)"
                            else -> "Record Wicket / Dismissal"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "Wicket #${currentWickets + 1} of $maxWickets in this innings",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select Dismissal Mode:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    commonDismissals.forEach { type ->
                        FilterChip(
                            selected = selectedDismissal == type,
                            onClick = {
                                selectedDismissal = type
                                if (type != "Run Out" && type != "Stumped") {
                                    deliveryMode = "Legal"
                                }
                            },
                            label = { Text(type, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CricketWicketContainer,
                                selectedLabelColor = CricketWicketRed
                            )
                        )
                    }
                }

                // Delivery type selection for Run Out and Stumped
                if (isRunOut || isStumped) {
                    Text(
                        text = "Delivery Type:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Legal", "Wide", "No-Ball").forEach { mode ->
                            if (isStumped && mode == "No-Ball") return@forEach

                            FilterChip(
                                selected = deliveryMode == mode,
                                onClick = { deliveryMode = mode },
                                label = { Text(mode, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (deliveryMode != "Legal") {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CricketExtraAmber.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚠️ $deliveryMode delivery: Legal ball count will NOT advance and over will NOT complete.",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }

                // If 2 batters at crease: allow selecting who was dismissed
                if (!isBattingAlone && nonStrikerName.isNotBlank()) {
                    Text(
                        text = if (selectedDismissal.equals("Run Out", ignoreCase = true)) "Who was Run Out?"
                        else if (isRetireHurt) "Who is Retiring Hurt?"
                        else "Batsman Dismissed:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = isStrikerOut,
                            onClick = { isStrikerOut = true },
                            label = { Text("${strikerName.ifEmpty { "Striker" }} (Striker)", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = !isStrikerOut,
                            onClick = { isStrikerOut = false },
                            label = { Text("${nonStrikerName.ifEmpty { "Non-Striker" }} (Non-Striker)", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Bowler section (for all dismissals where bowler is credited)
                if (!isRunOut && !isRetireHurt) {
                    PlayerAutocompleteTextField(
                        value = bowlerName,
                        onValueChange = { bowlerName = it },
                        label = "Bowler (Taking Wicket)",
                        placeholder = "Type name (e.g. Bumrah)",
                        allProfiles = allProfiles,
                        onRequestAddProfile = onRequestAddProfile,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (existingBowlerNames.size > 1) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            existingBowlerNames.forEach { bName ->
                                FilterChip(
                                    selected = bowlerName.trim().equals(bName.trim(), ignoreCase = true),
                                    onClick = { bowlerName = bName },
                                    label = { Text(bName, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }

                if (isCaught) {
                    FilterChip(
                        selected = isCaughtAndBowled,
                        onClick = { isCaughtAndBowled = !isCaughtAndBowled },
                        label = { Text("Caught & Bowled (c & b $effectiveBowler)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    )

                    if (!isCaughtAndBowled) {
                        PlayerAutocompleteTextField(
                            value = fielderName,
                            onValueChange = { fielderName = it },
                            label = "Catcher / Fielder Name (Optional)",
                            placeholder = "Type name (e.g. Kohli)",
                            allProfiles = allProfiles,
                            onRequestAddProfile = onRequestAddProfile,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (isStumped) {
                    PlayerAutocompleteTextField(
                        value = fielderName,
                        onValueChange = { fielderName = it },
                        label = "Wicketkeeper Name (Optional)",
                        placeholder = "Type name (e.g. Dhoni)",
                        allProfiles = allProfiles,
                        onRequestAddProfile = onRequestAddProfile,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (isRunOut) {
                    PlayerAutocompleteTextField(
                        value = fielderName,
                        onValueChange = { fielderName = it },
                        label = "Fielder / Thrower (Optional)",
                        placeholder = "Type name (e.g. Jadeja)",
                        allProfiles = allProfiles,
                        onRequestAddProfile = onRequestAddProfile,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (isBoundaryPaar) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ðŸ Gully Rule: Ball hit directly outside or over boundary wall is OUT! Wicket credited to $effectiveBowler.",
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Dismissal Live Preview Card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isRetireHurt) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) else CricketWicketContainer.copy(alpha = 0.35f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isRetireHurt) MaterialTheme.colorScheme.outlineVariant else CricketWicketRed.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        val dismissedName = if (isStrikerOut) strikerName.ifEmpty { "Striker" } else nonStrikerName.ifEmpty { "Non-Striker" }
                        Text(
                            text = if (isRetireHurt) "🏥 RETIRE HURT: $dismissedName" else "🔴 OUT: $dismissedName",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isRetireHurt) MaterialTheme.colorScheme.primary else CricketWicketRed
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isRetireHurt) "Scorecard notation: Retired Hurt (Over does NOT advance)" else "Scorecard notation: $constructedDismissal",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (isAllOutWicket) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CricketWicketContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🎯 Final Wicket: Innings will be All Out ($maxWickets wickets down). No next batter required.",
                            color = CricketWicketRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (isTransitionToLoneBatsman) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚡ Gully Cricket Rule: All $maxWickets players have batted. The remaining not-out batter will continue batting alone until the final ${maxWickets}th wicket.",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    if (commonPlayerName.isNotBlank()) {
                        val isCommonAlreadyBatted = existingBatterNames.any { it.trim().equals(commonPlayerName.trim(), ignoreCase = true) }
                        if (!isCommonAlreadyBatted) {
                            FilterChip(
                                selected = newBatter.trim().equals(commonPlayerName.trim(), ignoreCase = true),
                                onClick = {
                                    newBatter = commonPlayerName.trim()
                                    validationError = null
                                },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Next: $commonPlayerName", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        CommonPlayerBadge()
                                    }
                                }
                            )
                        }
                    }

                    PlayerAutocompleteTextField(
                        value = newBatter,
                        onValueChange = {
                            newBatter = it
                            validationError = null
                        },
                        label = "Next Batter Name *",
                        placeholder = "Type name (e.g. Hardik)",
                        allProfiles = allProfiles,
                        onRequestAddProfile = onRequestAddProfile,
                        isError = isDuplicate || validationError != null,
                        supportingText = {
                            if (isDuplicate) {
                                Text(
                                    text = "Duplicate: '$cleanName' has already batted or is at crease",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp
                                )
                            } else if (validationError != null) {
                                Text(
                                    text = validationError ?: "",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isDuplicate) {
                        validationError = "Duplicate player name not allowed in same innings"
                        return@Button
                    }
                    if (!noNextBatterRequired && cleanName.isEmpty()) {
                        validationError = "Please enter next batter name to proceed"
                        return@Button
                    }
                    val nextName = if (noNextBatterRequired) "" else cleanName
                    val effectiveOut = if (isBattingAlone) true else isStrikerOut
                    val isIllegal = deliveryMode != "Legal"
                    val isWide = deliveryMode == "Wide"
                    val isNoBall = deliveryMode == "No-Ball"
                    onConfirm(constructedDismissal, nextName, effectiveOut, isIllegal, isWide, isNoBall)
                },
                enabled = !isDuplicate && (noNextBatterRequired || cleanName.isNotEmpty()),
                colors = ButtonDefaults.buttonColors(containerColor = CricketWicketRed),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = when {
                        isRetireHurt -> "Confirm Retire Hurt"
                        isAllOutWicket -> "Confirm All Out"
                        isTransitionToLoneBatsman -> "Confirm (Lone Batsman)"
                        else -> "Confirm Out"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ExtrasDialog(
    onDismiss: () -> Unit,
    onBye: (runs: Int) -> Unit,
    onLegBye: (runs: Int) -> Unit,
    onWide: (extraRuns: Int) -> Unit,
    onNoBall: (runsOffBat: Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SportsCricket,
                    contentDescription = null,
                    tint = CricketExtraAmber,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Record Extras (Cricket Laws)", fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Section 1: Illegal Deliveries (Wides & No-Balls) - Ball Re-bowled!
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CricketExtraAmber.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "⚡ ILLEGAL DELIVERIES (Ball Re-bowled • Over Does NOT Advance):",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFB45309)
                        )

                        // 1. Wides with runs (Law 22)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Wide + Extras / Boundary (Bowler charged):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(1 to "+1 Wd", 2 to "+2 Wd", 3 to "+3 Wd", 5 to "+5 Wd (4byes)").forEach { (runs, label) ->
                                    OutlinedButton(
                                        onClick = { onWide(runs) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(label, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }
                            }
                        }

                        // 2. No Ball with runs off bat (Law 21)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "No Ball + Runs off Bat (Free hit follows):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(0 to "Nb+0", 1 to "Nb+1", 2 to "Nb+2", 4 to "Nb+4", 6 to "Nb+6").forEach { (runs, label) ->
                                    Button(
                                        onClick = { onNoBall(runs) },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (runs >= 4) CricketSixPurple else Color(0xFFEA580C)
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(label, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 2: Fielding Extras (Byes & Leg Byes) - Legal Deliveries
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🏏 FIELDING EXTRAS (Legal Delivery • Counts towards 6-ball over):",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 3. Byes (Law 23)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Byes (Runs without bat/body contact - Bowler not charged):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(1, 2, 3, 4).forEach { runs ->
                                    OutlinedButton(
                                        onClick = { onBye(runs) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("${runs}B", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        // 4. Leg Byes (Law 24)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Leg Byes (Runs off batsman body - Bowler not charged):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(1, 2, 3, 4).forEach { runs ->
                                    OutlinedButton(
                                        onClick = { onLegBye(runs) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("${runs}Lb", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BowlerDialog(
    existingBowlers: List<String>,
    currentBowlerName: String,
    commonPlayerName: String = "",
    isOverComplete: Boolean = false,
    overNumber: Int = 0,
    allProfiles: List<PlayerProfile> = emptyList(),
    onRequestAddProfile: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (bowlerName: String) -> Unit
) {
    var bowlerName by remember { mutableStateOf("") }
    val previousBowler = currentBowlerName.trim()
    val isSameConsecutiveBowler = isOverComplete && bowlerName.trim().isNotEmpty() &&
        bowlerName.trim().equals(previousBowler, ignoreCase = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ChangeCircle,
                    contentDescription = null,
                    tint = if (isOverComplete) CricketGold else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isOverComplete) "Over $overNumber Complete! ðŸŽ¯" else "Select Bowler",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    if (isOverComplete) {
                        Text(
                            text = "Choose bowler for Over ${overNumber + 1}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (commonPlayerName.isNotBlank()) {
                    val isCmnJustBowled = isOverComplete && commonPlayerName.trim().equals(previousBowler, ignoreCase = true)
                    Text(
                        text = "Common Player:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilterChip(
                        selected = bowlerName.trim().equals(commonPlayerName.trim(), ignoreCase = true),
                        onClick = { bowlerName = commonPlayerName.trim() },
                        enabled = !isCmnJustBowled,
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isCmnJustBowled) "$commonPlayerName (Just Bowled)" else commonPlayerName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                CommonPlayerBadge()
                            }
                        }
                    )
                }

                if (existingBowlers.isNotEmpty()) {
                    Text(
                        text = if (isOverComplete) "Pick another bowler from team:" else "Pick previous bowler:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        existingBowlers.forEach { name ->
                            val isJustBowled = isOverComplete && name.trim().equals(previousBowler, ignoreCase = true)
                            val isCmn = commonPlayerName.isNotBlank() && name.trim().equals(commonPlayerName.trim(), ignoreCase = true)
                            FilterChip(
                                selected = bowlerName.trim().equals(name.trim(), ignoreCase = true),
                                onClick = { bowlerName = name },
                                enabled = !isJustBowled,
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (isJustBowled) "$name (Just Bowled)" else name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (isCmn) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            CommonPlayerBadge()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                PlayerAutocompleteTextField(
                    value = bowlerName,
                    onValueChange = { bowlerName = it },
                    label = "Or Type Bowler Name",
                    placeholder = "Type name (e.g. Bumrah)",
                    allProfiles = allProfiles,
                    onRequestAddProfile = onRequestAddProfile,
                    isError = isSameConsecutiveBowler,
                    supportingText = {
                        if (isSameConsecutiveBowler) {
                            Text(
                                text = "Rule: $previousBowler just bowled over $overNumber and cannot bowl two consecutive overs.",
                                color = CricketWicketRed,
                                fontSize = 11.sp
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (bowlerName.trim().isNotEmpty() && !isSameConsecutiveBowler) {
                        onConfirm(bowlerName.trim())
                    }
                },
                enabled = bowlerName.trim().isNotEmpty() && !isSameConsecutiveBowler,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (isOverComplete) "Set Bowler for Over ${overNumber + 1}" else "Set Bowler",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isOverComplete) "Later" else "Cancel")
            }
        }
    )
}

@Composable
fun SecondInningsDialog(
    battingTeam: String,
    commonPlayerName: String = "",
    allProfiles: List<PlayerProfile> = emptyList(),
    onRequestAddProfile: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (striker: String, nonStriker: String, bowler: String) -> Unit
) {
    var striker by remember { mutableStateOf("") }
    var nonStriker by remember { mutableStateOf("") }
    var bowler by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val cleanStriker = striker.trim()
    val cleanNonStriker = nonStriker.trim()
    val cleanBowler = bowler.trim()
    val isDuplicate = cleanStriker.isNotEmpty() &&
        cleanNonStriker.isNotEmpty() &&
        cleanStriker.equals(cleanNonStriker, ignoreCase = true)
    val canProceed = cleanStriker.isNotEmpty() &&
        cleanNonStriker.isNotEmpty() &&
        cleanBowler.isNotEmpty() &&
        !isDuplicate

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Start $battingTeam Innings", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter opening batters and opening bowler for 2nd Innings * (All required):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (commonPlayerName.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDBEAFE).copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CommonPlayerBadge()
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$commonPlayerName can bat or bowl in this innings too!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E40AF)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = striker.trim().equals(commonPlayerName.trim(), ignoreCase = true),
                                    onClick = { striker = commonPlayerName.trim(); errorMessage = null },
                                    label = { Text("As Striker", fontSize = 11.sp) }
                                )
                                FilterChip(
                                    selected = nonStriker.trim().equals(commonPlayerName.trim(), ignoreCase = true),
                                    onClick = { nonStriker = commonPlayerName.trim(); errorMessage = null },
                                    label = { Text("As Non-Striker", fontSize = 11.sp) }
                                )
                                FilterChip(
                                    selected = bowler.trim().equals(commonPlayerName.trim(), ignoreCase = true),
                                    onClick = { bowler = commonPlayerName.trim(); errorMessage = null },
                                    label = { Text("As Bowler", fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }

                PlayerAutocompleteTextField(
                    value = striker,
                    onValueChange = {
                        striker = it
                        errorMessage = null
                    },
                    label = "Opening Striker *",
                    placeholder = "Type name (e.g. Rohit)",
                    allProfiles = allProfiles,
                    onRequestAddProfile = onRequestAddProfile,
                    isError = isDuplicate,
                    modifier = Modifier.fillMaxWidth()
                )

                PlayerAutocompleteTextField(
                    value = nonStriker,
                    onValueChange = {
                        nonStriker = it
                        errorMessage = null
                    },
                    label = "Opening Non-Striker *",
                    placeholder = "Type name (e.g. Virat)",
                    allProfiles = allProfiles,
                    onRequestAddProfile = onRequestAddProfile,
                    isError = isDuplicate,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isDuplicate || errorMessage != null) {
                    Text(
                        text = errorMessage ?: "âš ï¸ Striker and non-striker cannot have the same player name",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                PlayerAutocompleteTextField(
                    value = bowler,
                    onValueChange = {
                        bowler = it
                        errorMessage = null
                    },
                    label = "Opening Bowler *",
                    placeholder = "Type name (e.g. Bumrah)",
                    allProfiles = allProfiles,
                    onRequestAddProfile = onRequestAddProfile,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cleanStriker.isEmpty() || cleanNonStriker.isEmpty() || cleanBowler.isEmpty()) {
                        errorMessage = "Please enter all opening player names"
                        return@Button
                    }
                    if (cleanStriker.equals(cleanNonStriker, ignoreCase = true)) {
                        errorMessage = "Striker and non-striker cannot have the same player name"
                        return@Button
                    }
                    onConfirm(cleanStriker, cleanNonStriker, cleanBowler)
                },
                enabled = canProceed,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Start Chasing", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditOversDialog(
    currentOvers: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var oversText by remember { mutableStateOf(currentOvers.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Revise Match Overs", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Adjust the total overs for this match (e.g. rain reduction or revised match length):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = oversText,
                    onValueChange = {
                        val filtered = it.filter { ch -> ch.isDigit() }.take(3)
                        oversText = filtered
                        error = null
                    },
                    label = { Text("Total Match Overs") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                if (error != null) {
                    Text(error ?: "", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(5, 8, 10, 15, 20).forEach { ov ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { oversText = ov.toString() }
                        ) {
                            Text(
                                text = "$ov ov",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = oversText.toIntOrNull()
                    if (parsed == null || parsed < 1 || parsed > 100) {
                        error = "Please enter valid overs between 1 and 100"
                    } else {
                        onConfirm(parsed)
                    }
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Update Overs", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditPlayerNameDialog(
    title: String,
    initialName: String,
    allProfiles: List<PlayerProfile> = emptyList(),
    onRequestAddProfile: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (newName: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Edit and correct the player's name below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PlayerAutocompleteTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = "Player Name *",
                    placeholder = "Enter correct name",
                    allProfiles = allProfiles,
                    onRequestAddProfile = onRequestAddProfile,
                    isError = error != null,
                    supportingText = {
                        if (error != null) {
                            Text(text = error ?: "", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim()
                    if (clean.isEmpty()) {
                        error = "Player name cannot be empty"
                    } else {
                        onConfirm(clean)
                    }
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save Name", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
