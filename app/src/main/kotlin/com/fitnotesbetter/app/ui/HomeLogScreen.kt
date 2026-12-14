package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.LoggedSet
import java.time.LocalDate

/**
 * Home log: sets grouped by day, newest day first. Stateless so it can be rendered in tests.
 * [exerciseNames] maps exercise id to its display name.
 */
@Composable
fun HomeLogContent(
    days: List<Pair<LocalDate, List<LoggedSet>>>,
    exerciseNames: Map<Long, String>,
    onAddSet: () -> Unit,
    onToggleComplete: (setId: Long, complete: Boolean) -> Unit = { _, _ -> },
    exerciseTypes: Map<Long, com.fitnotesbetter.core.model.ExerciseType> = emptyMap(),
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Workout log", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onAddSet) { Text("Add set") }
        }
        if (days.isEmpty()) {
            Text("No sets logged yet.", style = MaterialTheme.typography.bodyMedium)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(days) { (date, sets) ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(date.toString(), style = MaterialTheme.typography.titleMedium)
                        sets.groupBy { it.exerciseId }.forEach { (exerciseId, exSets) ->
                            Text(exerciseNames[exerciseId] ?: "Unknown exercise", style = MaterialTheme.typography.bodyMedium)
                            exSets.forEach { set ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        com.fitnotesbetter.core.format.SetFormat.describe(
                                            set, exerciseTypes[exerciseId] ?: com.fitnotesbetter.core.model.ExerciseType.WEIGHT_AND_REPS,
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = { onToggleComplete(set.id, !set.isComplete) }) {
                                        Text(if (set.isComplete) "Done" else "Mark done")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
