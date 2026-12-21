package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import com.fitnotesbetter.core.model.LoggedSet
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Workout log home screen, kept deliberately simple: an app bar (calendar, add, overflow menu), a day strip with
 * previous/next arrows and a blue underline, then that day's sets. An empty day shows "Workout Log Empty" with
 * "Start New Workout" and "Copy Previous Workout" at the bottom. [menuItems] fill the overflow menu.
 * The search icon filters by exercise name across all days. Stateless apart from the search box.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomeLogContent(
    days: List<Pair<LocalDate, List<LoggedSet>>>,
    exerciseNames: Map<Long, String>,
    onAddSet: () -> Unit,
    onToggleComplete: (setId: Long, complete: Boolean) -> Unit = { _, _ -> },
    exerciseTypes: Map<Long, com.fitnotesbetter.core.model.ExerciseType> = emptyMap(),
    selectedDate: LocalDate? = null,
    onDateChange: (LocalDate) -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    categoryColors: Map<Long, Color> = emptyMap(),
    initialQuery: String? = null,
    workoutBanner: String? = null,
    workoutBannerText: (() -> String?)? = null,
    onWorkoutBanner: () -> Unit = {},
    menuItems: List<Pair<String, () -> Unit>> = emptyList(),
    onStartNewWorkout: () -> Unit = onAddSet,
    onCopyPrevious: (() -> Unit)? = null,
    /** Long-pressing a set row asks to delete it. Null turns this off. */
    onDeleteSet: ((setId: Long) -> Unit)? = null,
) {
    var query by remember { mutableStateOf(initialQuery ?: "") }
    var searching by remember { mutableStateOf(initialQuery != null) }
    var menuOpen by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Pair<Long, String>?>(null) }
    val today = LocalDate.now()
    val dark = isDarkScheme()
    val shownDays = when {
        searching && query.isNotBlank() -> days.map { (d, sets) ->
            d to sets.filter { (exerciseNames[it.exerciseId] ?: "").contains(query, ignoreCase = true) }
        }.filter { it.second.isNotEmpty() }
        selectedDate != null -> listOf(selectedDate to (days.firstOrNull { it.first == selectedDate }?.second ?: emptyList()))
        else -> days
    }
    val dayIsEmpty = shownDays.all { it.second.isEmpty() }
    Column(Modifier.fillMaxSize()) {
        if (searching) {
            Row(Modifier.fillMaxWidth().background(barColor()).height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { searching = false; query = "" }) { Icon(Icons.Default.Close, "Close search", tint = Color.White) }
                TextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    placeholder = { Text("Search workouts by exercise", color = Color.White.copy(alpha = 0.7f)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedIndicatorColor = Color.White, unfocusedIndicatorColor = Color.White.copy(alpha = 0.5f),
                        cursorColor = Color.White,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            FnTopBar(
                title = "FitNotes",
                actions = {
                    IconButton(onClick = { searching = true }) { Icon(Icons.Default.Search, "Search", tint = Color.White) }
                    IconButton(onClick = onOpenCalendar) { Icon(Icons.Default.DateRange, "Calendar", tint = Color.White) }
                    IconButton(onClick = onAddSet) { Icon(Icons.Default.Add, "Add exercise", tint = Color.White) }
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, "More", tint = Color.White) }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            menuItems.forEach { (label, action) ->
                                DropdownMenuItem(text = { Text(label) }, onClick = { menuOpen = false; action() })
                            }
                        }
                    }
                },
            )
            if (selectedDate != null) {
                Column(Modifier.fillMaxWidth().background(if (dark) Color(0xFF1A1A1A) else MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onDateChange(selectedDate.minusDays(1)) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous day", tint = FnColors.Holo, modifier = Modifier.size(32.dp))
                        }
                        Text(
                            dayTitle(selectedDate, today).uppercase() + if (selectedDate != today) "  ·  " + selectedDate.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)) else "",
                            modifier = Modifier.weight(1f).clickable(onClick = onOpenCalendar), textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface,
                        )
                        IconButton(onClick = { onDateChange(selectedDate.plusDays(1)) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next day", tint = FnColors.Holo, modifier = Modifier.size(32.dp))
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(3.dp).background(FnColors.Holo))
                }
            }
        }
        if (!searching) WorkoutBannerRow(workoutBannerText ?: { workoutBanner }, onWorkoutBanner)
        if (dayIsEmpty) {
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        if (searching && query.isNotBlank()) "No workouts match \"$query\"" else "Workout Log Empty",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 26.sp, fontWeight = FontWeight.Light,
                    )
                }
                if (!searching) {
                    BigAction(Icons.Default.Add, "Start New Workout", onStartNewWorkout)
                    if (onCopyPrevious != null) BigAction(Icons.Default.Refresh, "Copy Previous Workout", onCopyPrevious)
                    Box(Modifier.height(20.dp))
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                for ((date, sets) in shownDays) {
                    if (sets.isEmpty()) continue
                    if (selectedDate == null || searching) {
                        item(key = "h$date") {
                            Box(Modifier.clickable { onDateChange(date) }) { FnSectionHeader(dayTitle(date, today) + "  ·  " + date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))) }
                        }
                    }
                    val byExercise = sets.groupBy { it.exerciseId }
                    for ((exerciseId, exSets) in byExercise) {
                        item(key = "e$date-$exerciseId") {
                            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                                Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CategoryDot(categoryColors[exerciseId] ?: FnColors.Blue, 12.dp)
                                    Text(exerciseNames[exerciseId] ?: "Unknown exercise", fontSize = 17.sp, fontWeight = FontWeight.Medium)
                                }
                                exSets.forEachIndexed { i, set ->
                                    Row(
                                        Modifier.fillMaxWidth()
                                            .combinedClickable(
                                                onClick = { onToggleComplete(set.id, !set.isComplete) },
                                                onLongClick = if (onDeleteSet != null) {
                                                    { deleting = set.id to ((exerciseNames[exerciseId] ?: "Set") + ": " + com.fitnotesbetter.core.format.SetFormat.describe(set, exerciseTypes[exerciseId] ?: com.fitnotesbetter.core.model.ExerciseType.WEIGHT_AND_REPS)) }
                                                } else null,
                                            )
                                            .padding(horizontal = 16.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("${i + 1}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(start = 22.dp, end = 14.dp))
                                        Text(
                                            com.fitnotesbetter.core.format.SetFormat.describe(
                                                set, exerciseTypes[exerciseId] ?: com.fitnotesbetter.core.model.ExerciseType.WEIGHT_AND_REPS,
                                            ),
                                            fontSize = 16.sp, modifier = Modifier.weight(1f),
                                        )
                                        if (set.isComplete) {
                                            Box(Modifier.size(22.dp).clip(CircleShape).background(FnColors.Green), contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.Check, "Done", tint = Color.White, modifier = Modifier.size(15.dp))
                                            }
                                        } else {
                                            Box(Modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant))
                                        }
                                    }
                                }
                                androidx.compose.material3.HorizontalDivider(Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outline, thickness = 0.5.dp)
                            }
                        }
                    }
                }
                item { Box(Modifier.height(24.dp)) }
            }
        }
    }
    deleting?.let { (id, label) ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete this set?") },
            text = { Text(label) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { deleting = null; onDeleteSet?.invoke(id) }) {
                    Text("DELETE", color = FnColors.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { deleting = null }) { Text("CANCEL", color = FnColors.Blue) } },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

/** The green banner. Reads [text] itself, so a ticking clock recomposes only this row. */
@Composable
private fun WorkoutBannerRow(text: () -> String?, onClick: () -> Unit) {
    val label = text() ?: return
    Row(
        Modifier.fillMaxWidth().background(FnColors.GreenDark).clickable(onClick = onClick).height(44.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
    }
}

@Composable
private fun BigAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        Modifier.clickable(onClick = onClick).padding(horizontal = 32.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = FnColors.Holo, modifier = Modifier.size(40.dp))
        Text(label, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 4.dp))
    }
}

private fun dayTitle(date: LocalDate, today: LocalDate): String = when (date) {
    today -> "Today"
    today.minusDays(1) -> "Yesterday"
    today.plusDays(1) -> "Tomorrow"
    else -> date.format(DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH))
}
