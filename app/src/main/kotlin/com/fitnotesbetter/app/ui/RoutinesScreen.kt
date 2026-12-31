package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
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

    Column(Modifier.fillMaxSize()) {
    FnTopBar(title = "Routines", onBack = onBack)
    LazyColumn(Modifier.fillMaxSize()) {
        item { FnSectionHeader("New routine") }
        item {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it; error = null },
                    label = { Text("New routine name") },
                    isError = error != null,
                    supportingText = { error?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                FnButton("Create routine", onClick = {
                    if (newName.isBlank()) error = "Enter a routine name" else { onAddRoutine(newName.trim()); newName = "" }
                })
            }
        }
        item { FnSectionHeader("Your routines") }
        if (log.routines.isEmpty()) item { FnListRow(title = "No routines yet") }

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

    }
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
    val count = routine.sections.sumOf { it.exercises.size }
    Column(Modifier.fillMaxWidth()) {
        FnListRow(
            title = routine.name,
            subtitle = "${routine.sections.size} ${if (routine.sections.size == 1) "section" else "sections"}, $count ${if (count == 1) "exercise" else "exercises"}",
            dotColor = FnColors.Blue,
            onClick = onToggleOpen,
            trailing = { FnButton("Start", onClick = onStart, modifier = Modifier.height(36.dp)) },
        )
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TextButton(onClick = onToggleOpen) { Text(if (isOpen) "CLOSE" else "EDIT", color = FnColors.Blue) }
            TextButton(onClick = onTogglePlan) { Text(if (showPlan) "HIDE PLAN" else "PLAN TODAY", color = FnColors.Blue) }
            TextButton(onClick = onDelete) { Text("DELETE", color = FnColors.Red) }
        }
        if (showPlan) {
            val plan = RoutinePlanner.plan(routine, log)
            if (plan.isEmpty()) FnListRow(title = "Add exercises to see a plan")
            plan.forEach { p ->
                val weight = p.suggestedWeight?.let { " at ${WorkoutAnalysis.formatWeight(it)} kg" } ?: ""
                FnListRow(
                    title = names[p.exerciseId] ?: "Unknown",
                    subtitle = "${p.sectionName}: ${p.targetSets} x ${p.targetReps}$weight",
                    dotColor = FnColors.Green,
                )
            }
        }
        if (isOpen) {
            routine.sections.forEachIndexed { si, section ->
                FnSectionHeader(section.name)
                section.exercises.forEach { ex ->
                    FnListRow(
                        title = names[ex.exerciseId] ?: "Unknown",
                        subtitle = "${ex.targetSets} x ${ex.targetReps}",
                        dotColor = categoryColor(si),
                    )
                }
                FnListRow(title = "Add exercise", onClick = { onStartAdding(section.id) }, trailing = { Text("+", color = FnColors.Blue, fontSize = 22.sp) })
                if (addingToSection == section.id) {
                    log.exercises.forEach { exercise ->
                        FnListRow(title = exercise.name, dotColor = FnColors.Holo, onClick = { onAddExercise(section.id, exercise.id) })
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newSectionName,
                    onValueChange = onSectionNameChange,
                    label = { Text("Section name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                FnButton("Add", onClick = onAddSection)
            }
        }
    }
}
