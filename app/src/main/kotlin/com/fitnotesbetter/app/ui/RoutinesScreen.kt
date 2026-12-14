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
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.routine.Routine
import com.fitnotesbetter.core.routine.RoutinePlanner

/**
 * Routines: create, add sections and exercises, see the plan for today with suggested weights, and delete.
 * Stateless apart from form fields and which routine is open. Callbacks receive validated input.
 */
@Composable
fun RoutinesContent(
    log: WorkoutLog,
    onAddRoutine: (name: String) -> Unit,
    onAddSection: (routineId: Long, name: String) -> Unit,
    onAddExercise: (sectionId: Long, exerciseId: Long) -> Unit,
    onDelete: (routineId: Long) -> Unit,
    onStart: (routineId: Long) -> Unit = {},
    onBack: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    var openRoutineId by remember { mutableStateOf<Long?>(null) }
    var planRoutineId by remember { mutableStateOf<Long?>(null) }
    var newSectionName by remember { mutableStateOf("") }
    var addingToSection by remember { mutableStateOf<Long?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Routines", style = MaterialTheme.typography.headlineSmall) }
        item {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it; error = null },
                label = { Text("New routine name") },
                isError = error != null,
                supportingText = { error?.let { Text(it) } },
                singleLine = true,
            )
        }
        item {
            Button(onClick = {
                if (newName.isBlank()) error = "Enter a routine name" else { onAddRoutine(newName.trim()); newName = "" }
            }) { Text("Create routine") }
        }

        items(log.routines) { routine ->
            RoutineCard(
                routine = routine,
                log = log,
                isOpen = openRoutineId == routine.id,
                showPlan = planRoutineId == routine.id,
                onToggleOpen = { openRoutineId = if (openRoutineId == routine.id) null else routine.id },
                onTogglePlan = { planRoutineId = if (planRoutineId == routine.id) null else routine.id },
                onDelete = { onDelete(routine.id) },
                onStart = { onStart(routine.id) },
                newSectionName = newSectionName,
                onSectionNameChange = { newSectionName = it },
                onAddSection = {
                    if (newSectionName.isNotBlank()) { onAddSection(routine.id, newSectionName.trim()); newSectionName = "" }
                },
                addingToSection = addingToSection,
                onStartAdding = { addingToSection = it },
                onAddExercise = { sectionId, exerciseId -> onAddExercise(sectionId, exerciseId); addingToSection = null },
            )
        }

        item { OutlinedButton(onClick = onBack) { Text("Back to log") } }
    }
}

@Composable
private fun RoutineCard(
    routine: Routine,
    log: WorkoutLog,
    isOpen: Boolean,
    showPlan: Boolean,
    onToggleOpen: () -> Unit,
    onTogglePlan: () -> Unit,
    onDelete: () -> Unit,
    onStart: () -> Unit,
    newSectionName: String,
    onSectionNameChange: (String) -> Unit,
    onAddSection: () -> Unit,
    addingToSection: Long?,
    onStartAdding: (Long) -> Unit,
    onAddExercise: (sectionId: Long, exerciseId: Long) -> Unit,
) {
    val names = log.exercises.associate { it.id to it.name }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(routine.name, style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = onToggleOpen) { Text(if (isOpen) "Close" else "Edit") }
            OutlinedButton(onClick = onTogglePlan) { Text(if (showPlan) "Hide plan" else "Plan today") }
            Button(onClick = onStart) { Text("Start") }
            OutlinedButton(onClick = onDelete) { Text("Delete") }
        }
        if (showPlan) {
            val plan = RoutinePlanner.plan(routine, log)
            if (plan.isEmpty()) Text("Add exercises to see a plan.")
            plan.forEach { p ->
                val weight = p.suggestedWeight?.let { " at ${WorkoutAnalysis.formatWeight(it)} kg" } ?: ""
                Text("${p.sectionName}: ${names[p.exerciseId] ?: "Unknown"} ${p.targetSets} x ${p.targetReps}$weight")
            }
        }
        if (isOpen) {
            routine.sections.forEach { section ->
                Text("Section: ${section.name}", style = MaterialTheme.typography.bodyMedium)
                section.exercises.forEach { ex ->
                    Text("  ${names[ex.exerciseId] ?: "Unknown"}: ${ex.targetSets} x ${ex.targetReps}")
                }
                OutlinedButton(onClick = { onStartAdding(section.id) }) { Text("Add exercise") }
                if (addingToSection == section.id) {
                    log.exercises.forEach { exercise ->
                        OutlinedButton(onClick = { onAddExercise(section.id, exercise.id) }) { Text(exercise.name) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = newSectionName,
                    onValueChange = onSectionNameChange,
                    label = { Text("Section name") },
                    singleLine = true,
                )
                OutlinedButton(onClick = onAddSection) { Text("Add section") }
            }
        }
    }
}
