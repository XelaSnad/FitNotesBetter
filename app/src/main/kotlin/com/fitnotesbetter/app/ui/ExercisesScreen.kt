package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.fitnotesbetter.core.catalog.ExerciseCatalog
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog

/** Category colour: the stored colour if the backup had one, otherwise a stable palette colour by position. */
internal fun categoryDotColor(log: WorkoutLog, category: Category): Color {
    if (category.colourArgb != 0) return Color(category.colourArgb.toLong() or 0xFF000000L)
    val index = log.categories.sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.id }).indexOfFirst { it.id == category.id }
    return categoryColor(index.coerceAtLeast(0))
}

/**
 * Exercise list grouped by category, with live search, add/edit dialogs and tap-to-edit. Stateless apart from the
 * form fields, so screenshot tests can render it. Callbacks receive only names that passed validation.
 */
@Composable
fun ExercisesContent(
    log: WorkoutLog,
    onAdd: (name: String, categoryId: Long, type: ExerciseType, weightUnit: WeightUnit?) -> Unit,
    onUpdate: (id: Long, name: String, categoryId: Long, type: ExerciseType, weightUnit: WeightUnit?) -> Unit = { _, _, _, _, _ -> },
    onDelete: (id: Long) -> Unit = {},
    onHistory: (exerciseId: Long) -> Unit = {},
    onBack: () -> Unit,
    initialQuery: String = "",
) {
    var query by remember { mutableStateOf(initialQuery) }
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Exercise?>(null) }

    Column(Modifier.fillMaxSize()) {
        FnTopBar(title = "Exercises", onBack = onBack, actions = {
            IconButton(onClick = { adding = true }, enabled = log.categories.isNotEmpty()) {
                Icon(Icons.Filled.Add, contentDescription = "Add exercise", tint = Color.White)
            }
        })
        if (log.categories.isEmpty()) {
            Text("No categories yet. Import a backup first.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            SearchField(query) { query = it }
            val needle = query.trim().lowercase()
            val groups = ExerciseCatalog.groupByCategory(log)
                .map { (category, list) -> category to list.filter { needle.isEmpty() || it.name.lowercase().contains(needle) } }
                .filter { it.second.isNotEmpty() }
            if (groups.isEmpty()) {
                Text("No exercises match \"${query.trim()}\".", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyColumn(Modifier.fillMaxSize()) {
                groups.forEach { (category, exercises) ->
                    item(key = "h${category.id}") { FnSectionHeader(category.name) }
                    items(exercises.size, key = { "e${exercises[it].id}" }) { i ->
                        val exercise = exercises[i]
                        FnListRow(
                            title = exercise.name,
                            subtitle = exercise.type.label,
                            dotColor = categoryDotColor(log, category),
                            onClick = { editing = exercise },
                            trailing = {
                                if (exercise.isFavourite) {
                                    Icon(Icons.Filled.Star, contentDescription = "Favourite", tint = FnColors.Gold)
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (adding) {
        var name by remember { mutableStateOf("") }
        var categoryId by remember { mutableStateOf(log.categories.firstOrNull()?.id ?: -1L) }
        var type by remember { mutableStateOf(ExerciseType.WEIGHT_AND_REPS) }
        var unit by remember { mutableStateOf<WeightUnit?>(null) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { adding = false },
            title = { Text("New exercise") },
            text = {
                ExerciseForm(log, name, { name = it; error = null }, error, categoryId, { categoryId = it }, type, { type = it }, unit, { unit = it })
            },
            confirmButton = {
                TextButton(onClick = {
                    error = ExerciseCatalog.validateNewExerciseName(name, categoryId, log)
                    if (error == null) {
                        onAdd(name.trim(), categoryId, type, unit)
                        adding = false
                    }
                }) { Text("ADD", color = FnColors.Blue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { adding = false }) { Text("CANCEL", color = FnColors.Blue) } },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }

    editing?.let { exercise ->
        var name by remember(exercise.id) { mutableStateOf(exercise.name) }
        var categoryId by remember(exercise.id) { mutableStateOf(exercise.categoryId) }
        var type by remember(exercise.id) { mutableStateOf(exercise.type) }
        var unit by remember(exercise.id) { mutableStateOf(exercise.weightUnit) }
        var error by remember(exercise.id) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Edit exercise") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExerciseForm(log, name, { name = it; error = null }, error, categoryId, { categoryId = it }, type, { type = it }, unit, { unit = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { onHistory(exercise.id); editing = null }) { Text("HISTORY", color = FnColors.Blue) }
                        TextButton(onClick = { onDelete(exercise.id); editing = null }) { Text("DELETE", color = FnColors.Red) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val others = log.copy(exercises = log.exercises.filter { it.id != exercise.id })
                    error = ExerciseCatalog.validateNewExerciseName(name, categoryId, others)
                    if (error == null) {
                        onUpdate(exercise.id, name.trim(), categoryId, type, unit)
                        editing = null
                    }
                }) { Text("SAVE", color = FnColors.Blue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("CANCEL", color = FnColors.Blue) } },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.background).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.weight(1f)) {
            androidx.compose.foundation.text.BasicTextField(
                value = query,
                onValueChange = onChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(FnColors.Blue),
                modifier = Modifier.fillMaxWidth(),
            )
            if (query.isEmpty()) Text("Search exercises", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Fields shared by the add and edit dialogs. */
@Composable
internal fun ExerciseForm(
    log: WorkoutLog,
    name: String, onName: (String) -> Unit, error: String?,
    categoryId: Long, onCategory: (Long) -> Unit,
    type: ExerciseType, onType: (ExerciseType) -> Unit,
    unit: WeightUnit?, onUnit: (WeightUnit?) -> Unit,
    nameEditable: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (nameEditable) {
            OutlinedTextField(
                value = name, onValueChange = onName, label = { Text("Name") }, singleLine = true,
                isError = error != null, supportingText = { error?.let { Text(it) } },
            )
        } else {
            Text(name, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            error?.let { Text(it, color = FnColors.Red, fontSize = 12.sp) }
        }
        FormLabel("Category")
        FnChipRow(
            log.categories.sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.id }).map { Triple(it.id, it.name, it.id == categoryId) },
            onSelect = onCategory,
        )
        FormLabel("Type")
        FnChipRow(ExerciseType.entries.map { Triple(it, it.label, it == type) }, onSelect = onType)
        FormLabel("Weight unit")
        FnChipRow(
            (listOf<Pair<WeightUnit?, String>>(null to "Default") + WeightUnit.entries.map { it to it.symbol }).map { (u, l) -> Triple(u, l, u == unit) },
            onSelect = onUnit,
        )
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(text.uppercase(), color = FnColors.Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
}

/** Flat selectable chips: filled blue when selected, hairline outline otherwise. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FnChipRow(items: List<Triple<T, String, Boolean>>, onSelect: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { (value, label, selected) ->
            val shape = RoundedCornerShape(16.dp)
            Text(
                label, fontSize = 13.sp,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clip(shape)
                    .background(if (selected) FnColors.Blue else Color.Transparent)
                    .border(1.dp, if (selected) FnColors.Blue else MaterialTheme.colorScheme.outline, shape)
                    .clickable { onSelect(value) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}
