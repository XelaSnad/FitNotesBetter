package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.fitnotesbetter.core.entry.TypedSet
import com.fitnotesbetter.core.entry.TypedSetErrors
import com.fitnotesbetter.core.entry.TypedSetInput
import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.model.WeightUnit

/**
 * Set entry form for one exercise. Only the fields the exercise type logs are shown. Validation is in core
 * (TypedSetInput); this only shows the errors. [onSave] receives a valid set; [onCancel] closes the form.
 */
@Composable
fun SetEntryContent(
    exerciseName: String,
    unit: WeightUnit,
    type: ExerciseType = ExerciseType.WEIGHT_AND_REPS,
    initialWeight: String = "",
    initialReps: String = "",
    /** The last set for this exercise as (weight, reps) text in [unit]. Shows a copy button when not null. */
    previousSet: Pair<String, String>? = null,
    onSave: (TypedSet) -> Unit,
    onCancel: () -> Unit,
) {
    var weightText by remember { mutableStateOf(initialWeight) }
    var repsText by remember { mutableStateOf(initialReps) }
    var distanceText by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf<TypedSetErrors?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(exerciseName, style = MaterialTheme.typography.headlineSmall)
        if (type.usesWeight) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("Weight (${unit.symbol})") },
                isError = errors?.weight != null,
                supportingText = { errors?.weight?.let { Text(it) } },
                singleLine = true,
            )
        }
        if (type.usesReps) {
            OutlinedTextField(
                value = repsText,
                onValueChange = { repsText = it },
                label = { Text("Reps") },
                isError = errors?.reps != null,
                supportingText = { errors?.reps?.let { Text(it) } },
                singleLine = true,
            )
        }
        if (type.usesDistance) {
            OutlinedTextField(
                value = distanceText,
                onValueChange = { distanceText = it },
                label = { Text("Distance") },
                isError = errors?.distance != null,
                supportingText = { errors?.distance?.let { Text(it) } },
                singleLine = true,
            )
        }
        if (type.usesTime) {
            OutlinedTextField(
                value = durationText,
                onValueChange = { durationText = it },
                label = { Text("Time (m:ss, h:mm:ss or minutes)") },
                isError = errors?.duration != null,
                supportingText = { errors?.duration?.let { Text(it) } },
                singleLine = true,
            )
        }
        if (type.usesWeight && type.usesReps) {
            previousSet?.let { (w, r) ->
                OutlinedButton(onClick = { weightText = w; repsText = r; errors = null }) {
                    Text("Copy previous set ($w x $r)")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val (valid, newErrors) = TypedSetInput.validate(type, weightText, repsText, distanceText, durationText)
                errors = newErrors
                if (valid != null) onSave(valid)
            }) { Text("Save set") }
            OutlinedButton(onClick = onCancel) { Text("Cancel") }
        }
    }
}
