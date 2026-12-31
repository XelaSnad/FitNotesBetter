package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WorkoutLog

/**
 * One exercise's history: notes, favourite toggle, personal record, and every logged set by day.
 * Stateless apart from the notes field. [onSaveDetails] receives the notes and favourite flag.
 */
@Composable
fun ExerciseHistoryContent(
    log: WorkoutLog,
    exercise: Exercise,
    onSaveDetails: (notes: String?, isFavourite: Boolean) -> Unit,
    onBack: () -> Unit,
) {
    var notes by remember(exercise.id) { mutableStateOf(exercise.notes.orEmpty()) }
    val pr = WorkoutAnalysis.personalRecords(log.sets)[exercise.id]
    val days = log.sets.filter { it.exerciseId == exercise.id }.groupBy { it.date }.toList().sortedByDescending { it.first }
    val category = log.categories.firstOrNull { it.id == exercise.categoryId }

    Column(Modifier.fillMaxSize()) {
        FnTopBar(
            title = exercise.name, subtitle = category?.name, onBack = onBack,
            actions = {
                IconButton(onClick = { onSaveDetails(notes, !exercise.isFavourite) }) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = if (exercise.isFavourite) "Unfavourite" else "Favourite",
                        tint = if (exercise.isFavourite) FnColors.Gold else Color.White.copy(alpha = 0.5f),
                    )
                }
            },
        )
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        pr?.let {
                            "Personal record: ${WorkoutAnalysis.formatWeight(it.weight)} kg x ${it.reps} on ${friendlyDate(it.date)} " +
                                "(est. 1RM ${WorkoutAnalysis.formatWeight(it.estimatedOneRepMax)} kg)"
                        } ?: "No personal record yet.",
                        fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                        value = notes, onValueChange = { notes = it },
                        label = { Text("Notes") }, singleLine = false, modifier = Modifier.fillMaxWidth(),
                    )
                    FnButton("Save notes", onClick = { onSaveDetails(notes, exercise.isFavourite) })
                }
            }
            if (days.isEmpty()) {
                item { Text("No sets logged yet.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            days.forEach { (date, sets) ->
                item(key = "h$date") { FnSectionHeader(friendlyDate(date)) }
                items(sets.size, key = { "s${sets[it].id}" }) { i ->
                    val set = sets[i]
                    val isPr = pr != null && set.date == pr.date && set.weight == pr.weight && set.reps == pr.reps
                    FnListRow(
                        title = "${WorkoutAnalysis.formatWeight(set.weight)} ${set.unit.symbol} x ${set.reps}",
                        trailing = if (isPr) ({ PrBadge() }) else null,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrBadge() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "PR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(RoundedCornerShape(3.dp)).background(FnColors.Gold).padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
