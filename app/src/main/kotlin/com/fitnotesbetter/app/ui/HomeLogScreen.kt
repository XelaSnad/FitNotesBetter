package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.model.LoggedSet
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Workout log home screen. With [selectedDate] set it shows one day with previous/next arrows
 * (like a paged diary); otherwise it lists every day, newest first. The search icon filters
 * by exercise name across all days. Stateless apart from the search box, so tests can render it.
 */
@Composable
fun HomeLogContent(
    days: List<Pair<LocalDate, List<LoggedSet>>>,
    exerciseNames: Map<Long, String>,
    onAddSet: () -> Unit,
    onToggleComplete: (setId: Long, complete: Boolean) -> Unit = { _, _ -> },
    exerciseTypes: Map<Long, com.fitnotesbetter.core.model.ExerciseType> = emptyMap(),
    selectedDate: LocalDate? = null,
    onDateChange: (LocalDate) -> Unit = {},
    onMenu: (() -> Unit)? = null,
    onOpenCalendar: () -> Unit = {},
    categoryColors: Map<Long, Color> = emptyMap(),
    initialQuery: String? = null,
    workoutBanner: String? = null,
    onWorkoutBanner: () -> Unit = {},
) {
    var query by remember { mutableStateOf(initialQuery ?: "") }
    var searching by remember { mutableStateOf(initialQuery != null) }
    val today = LocalDate.now()
    val shownDays = when {
        searching && query.isNotBlank() -> days.map { (d, sets) ->
            d to sets.filter { (exerciseNames[it.exerciseId] ?: "").contains(query, ignoreCase = true) }
        }.filter { it.second.isNotEmpty() }
        selectedDate != null -> listOf(selectedDate to (days.firstOrNull { it.first == selectedDate }?.second ?: emptyList()))
        else -> days
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (searching) {
                Row(Modifier.fillMaxWidth().background(FnColors.Blue).height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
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
                    title = if (selectedDate != null) dayTitle(selectedDate, today) else "Workout log",
                    subtitle = selectedDate?.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)),
                    navigation = if (onMenu != null) { { IconButton(onClick = onMenu) { Icon(Icons.Default.Menu, "Menu", tint = Color.White) } } } else null,
                    actions = {
                        if (selectedDate != null) {
                            IconButton(onClick = { onDateChange(selectedDate.minusDays(1)) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous day", tint = Color.White) }
                            IconButton(onClick = { onDateChange(selectedDate.plusDays(1)) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next day", tint = Color.White) }
                        }
                        IconButton(onClick = onOpenCalendar) { Icon(Icons.Default.DateRange, "Calendar", tint = Color.White) }
                        IconButton(onClick = { searching = true }) { Icon(Icons.Default.Search, "Search", tint = Color.White) }
                    },
                )
            }
            if (!searching && workoutBanner != null) {
                Row(
                    Modifier.fillMaxWidth().background(FnColors.Green).clickable(onClick = onWorkoutBanner).height(52.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(workoutBanner, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
                }
            }
            if (shownDays.all { it.second.isEmpty() }) {
                Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(
                        if (searching && query.isNotBlank()) "No workouts match \"$query\"." else "No workout logged for this day.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp,
                    )
                    if (!searching) Text("Tap + to add an exercise.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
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
                                            Modifier.fillMaxWidth().clickable { onToggleComplete(set.id, !set.isComplete) }.padding(horizontal = 16.dp, vertical = 6.dp),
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
                    item { Box(Modifier.height(88.dp)) }
                }
            }
        }
        if (!searching) {
            Box(
                Modifier.align(Alignment.BottomEnd).padding(20.dp).size(56.dp).clip(CircleShape).background(FnColors.Blue).clickable(onClick = onAddSet),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Default.Add, "Add exercise", tint = Color.White, modifier = Modifier.size(28.dp)) }
        }
    }
}

private fun dayTitle(date: LocalDate, today: LocalDate): String = when (date) {
    today -> "Today"
    today.minusDays(1) -> "Yesterday"
    today.plusDays(1) -> "Tomorrow"
    else -> date.format(DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH))
}
