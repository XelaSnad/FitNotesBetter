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
import com.fitnotesbetter.core.catalog.ExerciseCatalog
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WorkoutLog

/**
 * Exercise list grouped by category, with an add form. Stateless apart from the form fields,
 * so screenshot tests can render it. [onAdd] is called only with a name that passed validation.
 */
@Composable
fun ExercisesContent(log: WorkoutLog, onAdd: (name: String, categoryId: Long) -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf(log.categories.firstOrNull()?.id ?: -1L) }
    var error by remember { mutableStateOf<String?>(null) }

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
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                log.categories.forEach { c ->
                    OutlinedButton(onClick = { categoryId = c.id }) {
                        Text(if (c.id == categoryId) "[${c.name}]" else c.name)
                    }
                }
            }
            Button(onClick = {
                error = ExerciseCatalog.validateNewExerciseName(name, categoryId, log)
                if (error == null) {
                    onAdd(name.trim(), categoryId)
                    name = ""
                }
            }) { Text("Add exercise") }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ExerciseCatalog.groupByCategory(log).forEach { (category, exercises) ->
                item { Text(category.name, style = MaterialTheme.typography.titleMedium) }
                items(exercises) { exercise: Exercise -> Text("  ${exercise.name}") }
            }
        }

        OutlinedButton(onClick = onBack) { Text("Back to log") }
    }
}
