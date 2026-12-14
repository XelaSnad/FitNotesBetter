package com.fitnotesbetter.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.fitnotesbetter.core.catalog.ExerciseCatalog
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WorkoutLog

/**
 * Exercise list grouped by category, with an add form and tap-to-edit. Stateless apart from the
 * form fields, so screenshot tests can render it. Callbacks receive only names that passed validation.
 */
@Composable
fun ExercisesContent(
    log: WorkoutLog,
    onAdd: (name: String, categoryId: Long) -> Unit,
    onUpdate: (id: Long, name: String, categoryId: Long) -> Unit = { _, _, _ -> },
    onDelete: (id: Long) -> Unit = {},
    onHistory: (exerciseId: Long) -> Unit = {},
    onBack: () -> Unit,
) {
    val historyOpen = onHistory
    var name by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf(log.categories.firstOrNull()?.id ?: -1L) }
    var error by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<Exercise?>(null) }
    var editName by remember { mutableStateOf("") }
    var editCategoryId by remember { mutableStateOf(-1L) }
    var editError by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Exercises", style = MaterialTheme.typography.headlineSmall)
        if (log.categories.isEmpty()) {
            Text("No categories yet. Import a backup first.")
        } else {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("New exercise") },
                isError = error != null,
                supportingText = { error?.let { Text(it) } },
                singleLine = true,
            )
            CategoryChips(log, categoryId) { categoryId = it }
            Button(onClick = {
                error = ExerciseCatalog.validateNewExerciseName(name, categoryId, log)
                if (error == null) {
                    onAdd(name.trim(), categoryId)
                    name = ""
                }
            }) { Text("Add exercise") }
        }

        editing?.let { exercise ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Edit ${exercise.name}", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it; editError = null },
                    label = { Text("Name") },
                    isError = editError != null,
                    supportingText = { editError?.let { Text(it) } },
                    singleLine = true,
                )
                CategoryChips(log, editCategoryId) { editCategoryId = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val others = log.copy(exercises = log.exercises.filter { it.id != exercise.id })
                        editError = ExerciseCatalog.validateNewExerciseName(editName, editCategoryId, others)
                        if (editError == null) {
                            onUpdate(exercise.id, editName.trim(), editCategoryId)
                            editing = null
                        }
                    }) { Text("Save") }
                    OutlinedButton(onClick = { onDelete(exercise.id); editing = null }) { Text("Delete") }
                    OutlinedButton(onClick = { editing = null }) { Text("Close") }
                    OutlinedButton(onClick = { historyOpen(exercise.id) }) { Text("History") }
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ExerciseCatalog.groupByCategory(log).forEach { (category, exercises) ->
                item { Text(category.name, style = MaterialTheme.typography.titleMedium) }
                items(exercises) { exercise ->
                    Text(
                        "  ${exercise.name}",
                        modifier = Modifier.fillMaxWidth().clickable {
                            editing = exercise
                            editName = exercise.name
                            editCategoryId = exercise.categoryId
                            editError = null
                        },
                    )
                }
            }
        }

        OutlinedButton(onClick = onBack) { Text("Back to log") }
    }
}

@Composable
private fun CategoryChips(log: WorkoutLog, selected: Long, onSelect: (Long) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        log.categories.forEach { c ->
            OutlinedButton(onClick = { onSelect(c.id) }) {
                Text(if (c.id == selected) "[${c.name}]" else c.name)
            }
        }
    }
}
