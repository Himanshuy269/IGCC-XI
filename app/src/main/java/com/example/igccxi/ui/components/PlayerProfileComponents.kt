package com.example.igccxi.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.igccxi.domain.model.PlayerProfile
import com.example.igccxi.domain.repository.MergeResult
import com.example.igccxi.domain.util.PlayerSimilarityUtils
import com.example.igccxi.ui.theme.CricketGold
import com.example.igccxi.ui.theme.CricketGreenPrimary
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

/**
 * Loads a local photo bitmap from disk in a memory-efficient manner.
 */
@Composable
fun rememberPlayerBitmap(path: String?): ImageBitmap? {
    return remember(path) {
        if (path.isNullOrBlank()) null
        else {
            try {
                val file = File(path)
                if (file.exists() && file.length() > 0L) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else null
            } catch (_: Exception) {
                null
            }
        }
    }
}

/**
 * Circular avatar component that displays either a profile photo, a cricket emoji, or initials.
 */
@Composable
fun PlayerAvatar(
    name: String,
    photoPath: String? = null,
    avatarIcon: String? = null,
    colorHex: Long = 0xFF1B5E20,
    size: Dp = 40.dp,
    showCameraBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val bitmap = rememberPlayerBitmap(photoPath)
    val initials = remember(name) {
        val parts = name.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        when {
            parts.isEmpty() -> "P"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.ROOT)
            else -> "${parts[0].first().uppercase(Locale.ROOT)}${parts[1].first().uppercase(Locale.ROOT)}"
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = "$name profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
            !avatarIcon.isNullOrBlank() -> {
                Surface(
                    shape = CircleShape,
                    color = Color(colorHex).copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color(colorHex).copy(alpha = 0.5f)),
                    modifier = Modifier.size(size)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = avatarIcon,
                            fontSize = (size.value * 0.45f).sp
                        )
                    }
                }
            }
            else -> {
                Surface(
                    shape = CircleShape,
                    color = Color(colorHex),
                    modifier = Modifier.size(size)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = (size.value * 0.38f).sp
                        )
                    }
                }
            }
        }

        if (showCameraBadge) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .size((size.value * 0.42f).dp)
                    .align(Alignment.BottomEnd)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Edit photo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size((size.value * 0.25f).dp)
                    )
                }
            }
        }
    }
}

/**
 * Convenient overload for [PlayerAvatar] accepting a nullable [PlayerProfile].
 */
@Composable
fun PlayerAvatar(
    profile: PlayerProfile?,
    name: String = profile?.name ?: "",
    size: Dp = 40.dp,
    showCameraBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    PlayerAvatar(
        name = name.ifBlank { profile?.name ?: "" },
        photoPath = profile?.photoPath,
        avatarIcon = profile?.avatarIcon,
        colorHex = profile?.avatarColorHex ?: 0xFF1B5E20,
        size = size,
        showCameraBadge = showCameraBadge,
        onClick = onClick
    )
}

/**
 * The rectangle box with name and an option to add/edit profile on the player's name.
 * Directly fulfills the user's specification:
 * "basically it should not be a profile but it should be like a reactangle box with name and a option to add profile on his name, basically row of name and profile"
 */
@Composable
fun PlayerProfileRowBox(
    name: String,
    profile: PlayerProfile? = null,
    subtitle: String? = null,
    onSelect: (() -> Unit)? = null,
    onAddOrEditProfile: () -> Unit,
    onMerge: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    highlightNew: Boolean = false,
    highlightWarning: Boolean = false
) {
    val photoPath = profile?.photoPath
    val avatarIcon = profile?.avatarIcon
    val colorHex = profile?.avatarColorHex ?: 0xFF1B5E20
    val hasPhoto = !photoPath.isNullOrBlank() || !avatarIcon.isNullOrBlank()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onSelect != null) Modifier.clickable(onClick = onSelect) else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                highlightWarning -> Color(0xFFFFF8E1)
                highlightNew -> CricketGreenPrimary.copy(alpha = 0.08f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        border = BorderStroke(
            1.dp,
            when {
                isSelected -> MaterialTheme.colorScheme.primary
                highlightWarning -> Color(0xFFFFB300)
                highlightNew -> CricketGreenPrimary.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Avatar with tap to add/edit photo
            PlayerAvatar(
                name = name,
                photoPath = photoPath,
                avatarIcon = avatarIcon,
                colorHex = colorHex,
                size = 40.dp,
                showCameraBadge = true,
                onClick = onAddOrEditProfile
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Player Name and helper text in the row
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle ?: if (hasPhoto) "Saved Player • Profile set" else "Saved Player • Tap 📷 to add photo",
                    fontSize = 11.sp,
                    color = when {
                        highlightWarning -> Color(0xFFE65100)
                        hasPhoto -> CricketGreenPrimary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Optional "Merge" button to resolve duplicates
            if (onMerge != null) {
                IconButton(
                    onClick = onMerge,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MergeType,
                        contentDescription = "Merge Duplicate Player",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            // Dedicated "Option to add/edit profile on his name"
            Surface(
                onClick = onAddOrEditProfile,
                shape = RoundedCornerShape(8.dp),
                color = if (hasPhoto) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                border = BorderStroke(
                    1.dp,
                    if (hasPhoto) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (hasPhoto) Icons.Default.Edit else Icons.Default.AddAPhoto,
                        contentDescription = "Profile option",
                        tint = if (hasPhoto) MaterialTheme.colorScheme.primary else CricketGreenPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasPhoto) "Edit Photo" else "+ Profile",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hasPhoto) MaterialTheme.colorScheme.primary else CricketGreenPrimary
                    )
                }
            }
        }
    }
}

/**
 * Autocomplete Player Input Field that automatically suggests stored players
 * as soon as the user enters even the first letter, displaying them as styled
 * rectangle rows with name and profile.
 */
@Composable
fun PlayerAutocompleteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    allProfiles: List<PlayerProfile>,
    onRequestAddProfile: (playerName: String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val query = value.trim()

    // Filter standard matching player profiles (contains / startsWith)
    val suggestions = remember(query, allProfiles) {
        if (query.isEmpty()) {
            emptyList()
        } else {
            allProfiles.filter {
                it.name.contains(query, ignoreCase = true)
            }.take(5)
        }
    }

    // Typo / Fuzzy suggestions ("Did you mean?")
    val typoSuggestions = remember(query, allProfiles) {
        if (query.length < 3) {
            emptyList()
        } else {
            PlayerSimilarityUtils.findTypoMatches(query, allProfiles, maxMatches = 3)
        }
    }

    // Exact match if any
    val exactMatch = remember(query, allProfiles) {
        if (query.isEmpty()) null
        else allProfiles.find { it.name.equals(query, ignoreCase = true) }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            singleLine = singleLine,
            isError = isError,
            supportingText = supportingText,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            leadingIcon = {
                val activeProfile = exactMatch
                if (activeProfile != null) {
                    PlayerAvatar(
                        name = activeProfile.name,
                        photoPath = activeProfile.photoPath,
                        avatarIcon = activeProfile.avatarIcon,
                        colorHex = activeProfile.avatarColorHex,
                        size = 28.dp,
                        onClick = { onRequestAddProfile(activeProfile.name) }
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
        )

        // One-tap Quick Fix Banner when a likely typo is detected
        if (exactMatch == null && typoSuggestions.isNotEmpty()) {
            val topTypo = typoSuggestions.first()
            Surface(
                onClick = {
                    onValueChange(topTypo.name)
                    focusManager.clearFocus()
                },
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFFF3E0),
                border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFE65100),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Did you mean \"${topTypo.name}\"?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                        Text(
                            text = "Tap to autofill \"${topTypo.name}\" and keep career stats unified",
                            fontSize = 10.5.sp,
                            color = Color(0xFFBF360C)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Autofill",
                        tint = Color(0xFFE65100),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Suggestion Dropdown List (Rectangle boxes with name and profile)
        AnimatedVisibility(
            visible = isFocused && query.isNotEmpty() && (suggestions.isNotEmpty() || typoSuggestions.isNotEmpty()),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Standard suggestions
                    if (suggestions.isNotEmpty()) {
                        Text(
                            text = "SUGGESTED PLAYERS (TAP TO AUTOFILL)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )

                        suggestions.forEach { prof ->
                            PlayerProfileRowBox(
                                name = prof.name,
                                profile = prof,
                                subtitle = "Saved in app • Tap to select",
                                onSelect = {
                                    onValueChange(prof.name)
                                    focusManager.clearFocus()
                                },
                                onAddOrEditProfile = {
                                    onRequestAddProfile(prof.name)
                                }
                            )
                        }
                    }

                    // Typo / "Did you mean?" suggestions
                    if (typoSuggestions.isNotEmpty()) {
                        if (suggestions.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        Text(
                            text = "⚠️ DID YOU MEAN? (SIMILAR SAVED PLAYERS)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE65100),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )

                        typoSuggestions.forEach { prof ->
                            PlayerProfileRowBox(
                                name = prof.name,
                                profile = prof,
                                subtitle = "⚠️ Did you mean ${prof.name}? Tap to autofill correct name",
                                onSelect = {
                                    onValueChange(prof.name)
                                    focusManager.clearFocus()
                                },
                                onAddOrEditProfile = {
                                    onRequestAddProfile(prof.name)
                                },
                                highlightWarning = true
                            )
                        }
                    }
                }
            }
        }

        // If user entered a name that is not yet saved, show a quick rectangle box to save & add profile
        if (query.isNotEmpty() && exactMatch == null && suggestions.none { it.name.equals(query, ignoreCase = true) }) {
            Spacer(modifier = Modifier.height(4.dp))
            val warningNote = if (typoSuggestions.isNotEmpty()) {
                "⚠️ Note: \"${typoSuggestions.first().name}\" already exists • Add anyway?"
            } else {
                "New Player • Add profile photo or avatar"
            }
            PlayerProfileRowBox(
                name = query,
                profile = null,
                subtitle = warningNote,
                onSelect = {
                    onValueChange(query)
                    onRequestAddProfile(query)
                },
                onAddOrEditProfile = {
                    onValueChange(query)
                    onRequestAddProfile(query)
                },
                highlightNew = typoSuggestions.isEmpty(),
                highlightWarning = typoSuggestions.isNotEmpty()
            )
        }
    }
}

/**
 * Dialog to add/change a player's profile photo or select a cricket preset avatar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddProfilePhotoDialog(
    playerName: String,
    currentProfile: PlayerProfile?,
    onDismiss: () -> Unit,
    onPhotoSelected: (Uri) -> Unit,
    onAvatarPresetSelected: (String) -> Unit,
    onRemovePhoto: () -> Unit
) {
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onPhotoSelected(uri)
            onDismiss()
        }
    }

    val cricketIcons = listOf("🏏", "⚾", "👑", "🧤", "⚡", "🔥", "🎯", "🏆")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerAvatar(
                    name = playerName,
                    photoPath = currentProfile?.photoPath,
                    avatarIcon = currentProfile?.avatarIcon,
                    colorHex = currentProfile?.avatarColorHex ?: 0xFF1B5E20,
                    size = 42.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Player Profile Photo",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = playerName,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Add or update the profile photo for $playerName. This will be stored and remembered for every match.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Option 1: Gallery Upload
                Button(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Photo from Gallery", fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Option 2: Cricket Preset Avatars
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Or Choose a Cricket Avatar Icon:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cricketIcons.forEach { icon ->
                            val isSelected = currentProfile?.avatarIcon == icon
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .size(42.dp)
                                    .clickable {
                                        onAvatarPresetSelected(icon)
                                        onDismiss()
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = icon, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }

                // Option 3: Remove photo if set
                if (!currentProfile?.photoPath.isNullOrBlank() || !currentProfile?.avatarIcon.isNullOrBlank()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    OutlinedButton(
                        onClick = {
                            onRemovePhoto()
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remove Profile Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Full directory dialog allowing the user to view all stored players in the app,
 * see their rectangle boxes with name and profile, and add/edit profiles anytime.
 * Also offers a one-tap option to merge duplicate players and fix typos.
 */
@Composable
fun PlayerProfilesDirectoryDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    profiles: List<PlayerProfile>,
    onRequestAddProfile: (playerName: String) -> Unit,
    onAddNewPlayer: (String) -> Unit,
    onMergeProfiles: (suspend (primaryPlayer: String, duplicatePlayer: String) -> MergeResult)? = null
) {
    if (!isOpen) return

    var searchQuery by remember { mutableStateOf("") }
    var newPlayerName by remember { mutableStateOf("") }
    var showMergeDialog by remember { mutableStateOf(false) }
    var initialDuplicateForMerge by remember { mutableStateOf<String?>(null) }

    val filtered = remember(searchQuery, profiles) {
        if (searchQuery.trim().isEmpty()) profiles
        else profiles.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Player Profiles Directory", fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text(
                        text = "${profiles.size} players stored in app",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Merge Profiles Header Button (if merge capability provided and at least 2 players exist)
                if (onMergeProfiles != null && profiles.size >= 2) {
                    OutlinedButton(
                        onClick = {
                            initialDuplicateForMerge = null
                            showMergeDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MergeType, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Merge Duplicate Players (Fix Typos)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search stored player...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick add new player
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newPlayerName,
                        onValueChange = { newPlayerName = it },
                        placeholder = { Text("New player name") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = {
                            val nameToAdd = newPlayerName.trim()
                            if (nameToAdd.isNotEmpty()) {
                                onAddNewPlayer(nameToAdd)
                                onRequestAddProfile(nameToAdd)
                                newPlayerName = ""
                            }
                        },
                        enabled = newPlayerName.trim().isNotEmpty(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Stored Player list
                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No player matching '$searchQuery'" else "No players stored yet. Enter a player in any match!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 350.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.id }) { prof ->
                            PlayerProfileRowBox(
                                name = prof.name,
                                profile = prof,
                                onAddOrEditProfile = { onRequestAddProfile(prof.name) },
                                onMerge = if (onMergeProfiles != null && profiles.size >= 2) {
                                    {
                                        initialDuplicateForMerge = prof.name
                                        showMergeDialog = true
                                    }
                                } else null
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )

    // Sub-dialog: Merge Player Profiles
    if (showMergeDialog && onMergeProfiles != null) {
        MergePlayersDialog(
            isOpen = true,
            onDismiss = {
                showMergeDialog = false
                initialDuplicateForMerge = null
            },
            profiles = profiles,
            initialDuplicatePlayer = initialDuplicateForMerge,
            onConfirmMerge = onMergeProfiles
        )
    }
}

/**
 * Dedicated dialog allowing users to select a duplicate player and a canonical target player,
 * merging them and updating all historical scorecards across the app.
 */
@Composable
fun MergePlayersDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    profiles: List<PlayerProfile>,
    initialDuplicatePlayer: String? = null,
    onConfirmMerge: suspend (primaryPlayer: String, duplicatePlayer: String) -> MergeResult
) {
    if (!isOpen) return

    val coroutineScope = rememberCoroutineScope()
    var duplicatePlayerName by remember { mutableStateOf(initialDuplicatePlayer ?: "") }
    var primaryPlayerName by remember { mutableStateOf("") }
    var duplicateSearch by remember { mutableStateOf("") }
    var primarySearch by remember { mutableStateOf("") }
    var isSelectingDuplicate by remember { mutableStateOf(initialDuplicatePlayer.isNullOrBlank()) }
    var isSelectingPrimary by remember { mutableStateOf(false) }

    var isMerging by remember { mutableStateOf(false) }
    var mergeResult by remember { mutableStateOf<MergeResult?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val duplicateProfile = remember(duplicatePlayerName, profiles) {
        profiles.find { it.name.equals(duplicatePlayerName, ignoreCase = true) }
    }
    val primaryProfile = remember(primaryPlayerName, profiles) {
        profiles.find { it.name.equals(primaryPlayerName, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = { if (!isMerging) onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MergeType,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Merge Player Profiles",
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
            }
        },
        text = {
            if (mergeResult != null) {
                val res = mergeResult!!
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = CricketGreenPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Profiles Merged Successfully!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = res.message,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "All career runs, wickets, and past match scorecards for '${res.duplicatePlayer}' have been unified into '${res.primaryPlayer}'.",
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Fix misspelled names (e.g., merge 'Suny' into 'Sunny'). All past scorecards and career stats will be combined into the primary player.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Card 1: Duplicate Player (To Remove)
                    Column {
                        Text(
                            text = "1. DUPLICATE PLAYER (TO BE REMOVED & MERGED)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (duplicateProfile != null && !isSelectingDuplicate) {
                            PlayerProfileRowBox(
                                name = duplicateProfile.name,
                                profile = duplicateProfile,
                                subtitle = "Will be removed • Tap to change",
                                onSelect = { isSelectingDuplicate = true },
                                onAddOrEditProfile = { isSelectingDuplicate = true }
                            )
                        } else {
                            OutlinedTextField(
                                value = duplicateSearch,
                                onValueChange = { duplicateSearch = it },
                                placeholder = { Text("Search typo / duplicate player...") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            val dupMatches = profiles.filter {
                                duplicateSearch.isEmpty() || it.name.contains(duplicateSearch, ignoreCase = true)
                            }.take(3)
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 130.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(dupMatches, key = { it.id }) { p ->
                                    PlayerProfileRowBox(
                                        name = p.name,
                                        profile = p,
                                        subtitle = "Tap to select as duplicate",
                                        onSelect = {
                                            duplicatePlayerName = p.name
                                            isSelectingDuplicate = false
                                            duplicateSearch = ""
                                        },
                                        onAddOrEditProfile = {}
                                    )
                                }
                            }
                        }
                    }

                    // Direction Arrow
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Card 2: Primary Player (To Keep)
                    Column {
                        Text(
                            text = "2. PRIMARY PLAYER (KEEP THIS PROFILE)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CricketGreenPrimary,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (primaryProfile != null && !isSelectingPrimary) {
                            PlayerProfileRowBox(
                                name = primaryProfile.name,
                                profile = primaryProfile,
                                subtitle = "Will keep this name & inherit stats • Tap to change",
                                onSelect = { isSelectingPrimary = true },
                                onAddOrEditProfile = { isSelectingPrimary = true }
                            )
                        } else {
                            OutlinedTextField(
                                value = primarySearch,
                                onValueChange = { primarySearch = it },
                                placeholder = { Text("Search correct primary player...") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            val primMatches = profiles.filter {
                                (primarySearch.isEmpty() || it.name.contains(primarySearch, ignoreCase = true)) &&
                                !it.name.equals(duplicatePlayerName, ignoreCase = true)
                            }.take(3)
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 130.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(primMatches, key = { it.id }) { p ->
                                    PlayerProfileRowBox(
                                        name = p.name,
                                        profile = p,
                                        subtitle = "Tap to select as primary",
                                        onSelect = {
                                            primaryPlayerName = p.name
                                            isSelectingPrimary = false
                                            primarySearch = ""
                                        },
                                        onAddOrEditProfile = {}
                                    )
                                }
                            }
                        }
                    }

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (mergeResult != null) {
                Button(onClick = onDismiss, shape = RoundedCornerShape(10.dp)) {
                    Text("Done")
                }
            } else {
                val canMerge = duplicatePlayerName.isNotBlank() &&
                        primaryPlayerName.isNotBlank() &&
                        !duplicatePlayerName.equals(primaryPlayerName, ignoreCase = true) &&
                        !isMerging

                Button(
                    onClick = {
                        if (canMerge) {
                            coroutineScope.launch {
                                isMerging = true
                                errorText = null
                                try {
                                    val res = onConfirmMerge(primaryPlayerName, duplicatePlayerName)
                                    if (res.success) {
                                        mergeResult = res
                                    } else {
                                        errorText = res.message
                                    }
                                } catch (e: Exception) {
                                    errorText = e.message ?: "Failed to merge profiles"
                                } finally {
                                    isMerging = false
                                }
                            }
                        }
                    },
                    enabled = canMerge,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (isMerging) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Merging...")
                    } else {
                        Text("Confirm & Merge", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            if (mergeResult == null && !isMerging) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
