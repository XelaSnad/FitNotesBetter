package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text(exercise.name, style = MaterialTheme.typography.headlineSmall) }
        item {
            Text(
                pr?.let {
                    "Personal record: ${WorkoutAnalysis.formatWeight(it.weight)} kg x ${it.reps} on ${it.date} " +
                        "(est. 1RM ${WorkoutAnalysis.formatWeight(it.estimatedOneRepMax)} kg)"
                } ?: "No personal record yet.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                singleLine = false,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onSaveDetails(notes, exercise.isFavourite) }) { Text("Save notes") }
                OutlinedButton(onClick = { onSaveDetails(notes, !exercise.isFavourite) }) {
                    Text(if (exercise.isFavourite) "Unfavourite" else "Favourite")
                }
            }
        }
        items(days) { (date, sets) ->
            Column {
                Text(date.toString(), style = MaterialTheme.typography.titleSmall)
                sets.forEach { set ->
                    val mark = if (pr != null && set.date == pr.date && set.weight == pr.weight && set.reps == pr.reps) "  PR" else ""
                    Text("${WorkoutAnalysis.formatWeight(set.weight)} ${set.unit.symbol} x ${set.reps}$mark")
                }
            }
        }
        item { OutlinedButton(onClick = onBack) { Text("Back") } }
    }
}
