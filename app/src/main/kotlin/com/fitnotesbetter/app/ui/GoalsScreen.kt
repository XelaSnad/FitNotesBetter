package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    FnTopBar("Goals", onBack = onBack)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        FnSectionHeader(if (editing == null) "Add a goal" else "Edit goal")
        Column(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = exerciseText,
                onValueChange = { exerciseText = it; errors = null },
                label = { Text("Exercise name") },
                isError = errors?.exercise != null,
                supportingText = { errors?.exercise?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                // The exercise of an existing goal can't change here.
                readOnly = editing != null,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it; errors = null },
                    label = { Text("Weight (${unit.symbol})") },
                    isError = errors?.weight != null,
                    supportingText = { errors?.weight?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it; errors = null },
                    label = { Text("Reps") },
                    isError = errors?.reps != null,
                    supportingText = { errors?.reps?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Title (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FnButton(if (editing == null) "Add goal" else "Save goal", onClick = {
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
                })
                if (editing != null) {
                    FnButton("Cancel", color = FnColors.LightTextSecondary, onClick = {
                        editing = null
                        exerciseText = ""; weightText = ""; repsText = ""; titleText = ""
                        errors = null
                    })
                }
            }
        }

        FnSectionHeader("Goals")
        if (goals.isEmpty()) FnListRow("No goals yet.")
        goals.forEach { goal ->
            val name = goal.title ?: exerciseNames[goal.exerciseId] ?: "Unknown exercise"
            val target = "${WorkoutAnalysis.formatWeight(goal.weight)} ${goal.unit.symbol} x ${goal.reps}"
            val p = progress(goal)
            val status = when (p) {
                is GoalProgress.Achieved -> "Reached on ${friendlyDate(p.date)}"
                is GoalProgress.InProgress -> "${(p.fraction * 100).toInt()}% of target"
            }
            val color = if (p is GoalProgress.Achieved) FnColors.Green else FnColors.Blue
            val fraction = when (p) {
                is GoalProgress.Achieved -> 1f
                is GoalProgress.InProgress -> p.fraction.toFloat().coerceIn(0f, 1f)
            }
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                FnListRow(
                    name, subtitle = "$target. $status", dotColor = color,
                    onClick = {
                        editing = goal
                        exerciseText = exerciseNames[goal.exerciseId] ?: ""
                        weightText = WorkoutAnalysis.formatWeight(goal.weight)
                        repsText = goal.reps.toString()
                        titleText = goal.title ?: ""
                        errors = null
                    },
                    trailing = {
                        Text("DELETE", color = FnColors.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onDelete(goal.id) }.padding(8.dp))
                    },
                )
                Box(Modifier.fillMaxWidth().height(3.dp).background(Color(0xFFEEEEEE))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(color))
                }
            }
        }
    }
    }
}
