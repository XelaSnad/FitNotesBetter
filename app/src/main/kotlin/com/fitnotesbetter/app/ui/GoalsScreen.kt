package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import com.fitnotesbetter.core.goal.Goal
import com.fitnotesbetter.core.goal.GoalInput
import com.fitnotesbetter.core.goal.GoalProgress
import com.fitnotesbetter.core.model.WeightUnit

/**
 * Goals with their progress, and a form to add one. [progress] is computed by the caller from the logged sets.
 * The form takes an exercise name that must match an existing exercise, ignoring case.
 */
@Composable
fun GoalsContent(
    goals: List<Goal>,
    exerciseNames: Map<Long, String>,
    progress: (Goal) -> GoalProgress,
    unit: WeightUnit = WeightUnit.KG,
    onAdd: (exerciseId: Long, weight: Double, reps: Int, title: String?) -> Unit = { _, _, _, _ -> },
    onUpdate: (goalId: Long, weight: Double, reps: Int, title: String?) -> Unit = { _, _, _, _ -> },
    onDelete: (goalId: Long) -> Unit = {},
    onBack: () -> Unit,
) {
    var editing by remember { mutableStateOf<Goal?>(null) }
    var exerciseText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var repsText by remember { mutableStateOf("") }
    var titleText by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf<com.fitnotesbetter.core.goal.GoalInputErrors?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text("Goals")
        }

        Text(
            if (editing == null) "Add a goal" else "Edit goal",
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = exerciseText,
            onValueChange = { exerciseText = it; errors = null },
            label = { Text("Exercise name") },
            isError = errors?.exercise != null,
            supportingText = { errors?.exercise?.let { Text(it) } },
            singleLine = true,
            // The exercise of an existing goal can't change here.
            readOnly = editing != null,
        )
        OutlinedTextField(
            value = weightText,
            onValueChange = { weightText = it; errors = null },
            label = { Text("Weight (${unit.symbol})") },
            isError = errors?.weight != null,
            supportingText = { errors?.weight?.let { Text(it) } },
            singleLine = true,
        )
        OutlinedTextField(
            value = repsText,
            onValueChange = { repsText = it; errors = null },
            label = { Text("Reps") },
            isError = errors?.reps != null,
            supportingText = { errors?.reps?.let { Text(it) } },
            singleLine = true,
        )
        OutlinedTextField(
            value = titleText,
            onValueChange = { titleText = it },
            label = { Text("Title (optional)") },
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val current = editing
                val exerciseId = if (current != null) current.exerciseId else GoalInput.findExerciseId(exerciseText, exerciseNames)
                val (weight, reps, weightRepsErrors) = GoalInput.validateWeightAndReps(weightText, repsText)
                val exerciseError = if (exerciseId == null) "No exercise with that name" else null
                errors = if (exerciseError == null && weightRepsErrors == null) null else {
                    com.fitnotesbetter.core.goal.GoalInputErrors(exerciseError, weightRepsErrors?.weight, weightRepsErrors?.reps)
                }
                if (errors == null && exerciseId != null && weight != null && reps != null) {
                    val title = titleText.trim().takeIf { it.isNotEmpty() }
                    if (current != null) onUpdate(current.id, weight, reps, title)
                    else onAdd(exerciseId, weight, reps, title)
                    editing = null
                    exerciseText = ""; weightText = ""; repsText = ""; titleText = ""
                }
            }) { Text(if (editing == null) "Add goal" else "Save goal") }
            if (editing != null) {
                OutlinedButton(onClick = {
                    editing = null
                    exerciseText = ""; weightText = ""; repsText = ""; titleText = ""
                    errors = null
                }) { Text("Cancel") }
            }
        }

        if (goals.isEmpty()) {
            Text("No goals yet.")
        }
        goals.forEach { goal ->
            val name = goal.title ?: exerciseNames[goal.exerciseId] ?: "Unknown exercise"
            val target = "${WorkoutAnalysis.formatWeight(goal.weight)} ${goal.unit.symbol} x ${goal.reps}"
            val status = when (val p = progress(goal)) {
                is GoalProgress.Achieved -> "Reached on ${p.date}"
                is GoalProgress.InProgress -> "${(p.fraction * 100).toInt()}% of target"
            }
            Column {
                Text(name)
                Text("$target. $status")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        editing = goal
                        exerciseText = exerciseNames[goal.exerciseId] ?: ""
                        weightText = WorkoutAnalysis.formatWeight(goal.weight)
                        repsText = goal.reps.toString()
                        titleText = goal.title ?: ""
                        errors = null
                    }) { Text("Edit") }
                    OutlinedButton(onClick = { onDelete(goal.id) }) { Text("Delete") }
                }
            }
        }
    }
}
