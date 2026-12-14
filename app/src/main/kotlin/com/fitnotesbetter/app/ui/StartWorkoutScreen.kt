package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.routine.PlannedExercise
import com.fitnotesbetter.core.routine.Routine

/**
 * Today's workout from a routine: each planned exercise with its target and suggested weight.
 * Tapping one opens set entry for that exercise, with the suggested weight filled in.
 */
@Composable
fun StartWorkoutContent(
    routine: Routine,
    plan: List<PlannedExercise>,
    exerciseNames: Map<Long, String>,
    onPick: (PlannedExercise) -> Unit,
    onBack: () -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text(routine.name, style = MaterialTheme.typography.headlineSmall) }
        if (plan.isEmpty()) {
            item { Text("This routine has no exercises yet.") }
        }
        items(plan) { p ->
            val name = exerciseNames[p.exerciseId] ?: "Unknown exercise"
            val suggestion = p.suggestedWeight?.let { " (suggest ${WorkoutAnalysis.formatWeight(it)} kg)" } ?: ""
            Column {
                Button(onClick = { onPick(p) }) { Text("$name ${p.targetSets} x ${p.targetReps}$suggestion") }
                Text("  ${p.sectionName}", style = MaterialTheme.typography.labelSmall)
            }
        }
        item { OutlinedButton(onClick = onBack) { Text("Back") } }
    }
}
