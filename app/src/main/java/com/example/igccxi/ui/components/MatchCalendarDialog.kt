package com.example.igccxi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.igccxi.ui.theme.CricketGreenPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Modern Cricket Match Calendar Dialog.
 *
 * Highlights dates on which matches occurred with a distinct light-colored circle
 * container and indicator dot, so the user can easily spot match days without
 * having to guess or click every date blindly.
 */
@Composable
fun MatchCalendarDialog(
    selectedDate: String = "",
    matchDatesWithCounts: Map<String, Int> = emptyMap(),
    onDateSelected: (String) -> Unit,
    onClearFilter: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val todayCal = remember { Calendar.getInstance() }
    val todayStr = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(todayCal.time)
    }

    // Determine initial viewing year & month (from selectedDate or today)
    val initialCal = remember(selectedDate) {
        val cal = Calendar.getInstance()
        if (selectedDate.isNotBlank()) {
            try {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate)
                if (parsed != null) cal.time = parsed
            } catch (_: Exception) {}
        } else {
            // If no date selected, default view to most recent match date or today
            val latestMatchDate = matchDatesWithCounts.keys.maxOrNull()
            if (!latestMatchDate.isNullOrBlank()) {
                try {
                    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(latestMatchDate)
                    if (parsed != null) cal.time = parsed
                } catch (_: Exception) {}
            }
        }
        cal
    }

    var currentYear by remember { mutableStateOf(initialCal.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableStateOf(initialCal.get(Calendar.MONTH)) }

    val monthFormatter = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val displayMonthCal = Calendar.getInstance().apply {
        set(Calendar.YEAR, currentYear)
        set(Calendar.MONTH, currentMonth)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val currentMonthTitle = monthFormatter.format(displayMonthCal.time)

    // Calculate grid for the current month
    val firstDayOfWeek = displayMonthCal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday, 2 = Monday, ...
    val daysInMonth = displayMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val prefixEmptyDays = firstDayOfWeek - 1 // 0 to 6

    val totalSlots = prefixEmptyDays + daysInMonth
    val totalRows = (totalSlots + 6) / 7

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 390.dp)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header: Title & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = CricketGreenPrimary.copy(alpha = 0.14f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SportsCricket,
                                    contentDescription = null,
                                    tint = CricketGreenPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "MATCH CALENDAR",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Marked dates have matches played",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Month Navigation Row (< Month Year > + Today)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (currentMonth == 0) {
                                currentMonth = 11
                                currentYear -= 1
                            } else {
                                currentMonth -= 1
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous Month",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currentMonthTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            onClick = {
                                currentYear = todayCal.get(Calendar.YEAR)
                                currentMonth = todayCal.get(Calendar.MONTH)
                            },
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Today",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (currentMonth == 11) {
                                currentMonth = 0
                                currentYear += 1
                            } else {
                                currentMonth += 1
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Month",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Days of Week Header (Sun, Mon, Tue, ...)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val daysOfWeek = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
                    daysOfWeek.forEach { dayName ->
                        Text(
                            text = dayName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Month Calendar Grid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (row in 0 until totalRows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            for (col in 0..6) {
                                val slotIndex = row * 7 + col
                                val dayNumber = slotIndex - prefixEmptyDays + 1

                                if (slotIndex < prefixEmptyDays || dayNumber > daysInMonth) {
                                    // Empty slot
                                    Spacer(modifier = Modifier.weight(1f))
                                } else {
                                    val dateStr = String.format(
                                        Locale.US,
                                        "%04d-%02d-%02d",
                                        currentYear,
                                        currentMonth + 1,
                                        dayNumber
                                    )

                                    val matchCount = matchDatesWithCounts[dateStr] ?: 0
                                    val hasMatches = matchCount > 0
                                    val isSelected = selectedDate.isNotBlank() && selectedDate == dateStr
                                    val isToday = dateStr == todayStr

                                    CalendarDayCell(
                                        dayNumber = dayNumber,
                                        hasMatches = hasMatches,
                                        matchCount = matchCount,
                                        isSelected = isSelected,
                                        isToday = isToday,
                                        onClick = {
                                            onDateSelected(dateStr)
                                            onDismiss()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(12.dp))

                // Legend & Quick Actions Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Match Indicator Legend
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCFCE7))
                                .border(1.dp, Color(0xFF86EFAC), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF16A34A))
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Match played",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedDate.isNotBlank() && onClearFilter != null) {
                            TextButton(
                                onClick = {
                                    onClearFilter()
                                    onDismiss()
                                }
                            ) {
                                Text(
                                    text = "All Dates",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        TextButton(onClick = onDismiss) {
                            Text(
                                text = "Cancel",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual Calendar Day Cell.
 *
 * Visually distinguishes days with matches using a pleasant light green circle container
 * and subtle dot indicator, allowing the user to spot match days immediately.
 */
@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    hasMatches: Boolean,
    matchCount: Int,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Circle container background & border styling
    val circleBg: Color
    val circleBorder: BorderStroke?
    val textColor: Color
    val textWeight: FontWeight

    when {
        isSelected -> {
            circleBg = CricketGreenPrimary
            circleBorder = null
            textColor = Color.White
            textWeight = FontWeight.Black
        }
        hasMatches -> {
            // Light color circle container indicating match occurred on this date
            circleBg = Color(0xFFDCFCE7) // Soft light emerald
            circleBorder = BorderStroke(1.2.dp, Color(0xFF86EFAC))
            textColor = Color(0xFF14532D) // Rich dark forest green text for high readability
            textWeight = FontWeight.ExtraBold
        }
        isToday -> {
            circleBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            circleBorder = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            textColor = MaterialTheme.colorScheme.primary
            textWeight = FontWeight.Bold
        }
        else -> {
            circleBg = Color.Transparent
            circleBorder = null
            textColor = MaterialTheme.colorScheme.onSurface
            textWeight = FontWeight.Normal
        }
    }

    Box(
        modifier = modifier
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(circleBg)
                .then(if (circleBorder != null) Modifier.border(circleBorder, CircleShape) else Modifier)
                .clickable(onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$dayNumber",
                fontSize = 12.sp,
                fontWeight = textWeight,
                color = textColor,
                textAlign = TextAlign.Center
            )

            // Small match delivery indicator dot / badge
            if (hasMatches) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else Color(0xFF16A34A))
                )
            } else if (isSelected) {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
