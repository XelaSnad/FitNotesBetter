package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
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
    /** Sets already logged for this exercise on the day, shown under the form. Saving keeps the form open for the next set. */
    loggedSets: List<String> = emptyList(),
    /** Ids of [loggedSets], same order. With [onDeleteSet] each row gets a delete button. */
    loggedSetIds: List<Long> = emptyList(),
    onDeleteSet: ((Long) -> Unit)? = null,
    onCancel: () -> Unit,
) {
    var weightText by remember { mutableStateOf(initialWeight) }
    var repsText by remember { mutableStateOf(initialReps) }
    var distanceText by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf<TypedSetErrors?>(null) }

    val weightStep = if (unit == WeightUnit.KG) 2.5 else 5.0

    @Composable
    fun Field(label: String, value: String, error: String?, onChange: (String) -> Unit, step: Double? = null) {
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(label.uppercase(), color = FnColors.Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step != null) StepButton("-") { onChange(bumpNumber(value, -step)); errors = null }
                OutlinedTextField(
                    value = value, onValueChange = { onChange(it) }, singleLine = true, isError = error != null,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(textAlign = TextAlign.Center),
                    modifier = Modifier.weight(1f),
                )
                if (step != null) StepButton("+") { onChange(bumpNumber(value, step)); errors = null }
            }
            // Always reserve the error line so a validation message never shifts the fields below it.
            Text(error ?: " ", color = FnColors.Red, fontSize = 12.sp, minLines = 1, maxLines = 1)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.5.dp)
    }

    Column(Modifier.fillMaxSize()) {
        FnTopBar(title = exerciseName, subtitle = if (loggedSets.isEmpty()) "Add set" else "${loggedSets.size} set${if (loggedSets.size == 1) "" else "s"} logged", onBack = onCancel)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (type.usesWeight) Field("Weight (${unit.symbol})", weightText, errors?.weight, { weightText = it }, weightStep)
            if (type.usesReps) Field("Reps", repsText, errors?.reps, { repsText = it }, 1.0)
            if (type.usesDistance) Field("Distance", distanceText, errors?.distance, { distanceText = it })
            if (type.usesTime) Field("Time (m:ss, h:mm:ss or minutes)", durationText, errors?.duration, { durationText = it })
            if (loggedSets.isNotEmpty()) {
                FnSectionHeader("Logged today")
                loggedSets.forEachIndexed { i, text ->
                    val id = loggedSetIds.getOrNull(i)
                    FnListRow("${i + 1}.  $text", trailing = if (id != null && onDeleteSet != null) {
                        { DeleteSetButton("Delete set ${i + 1}") { onDeleteSet(id) } }
                    } else null)
                }
            }
            if (type.usesWeight && type.usesReps) {
                previousSet?.let { (w, r) ->
                    Box(Modifier.padding(16.dp)) {
                        androidx.compose.material3.OutlinedButton(onClick = { weightText = w; repsText = r; errors = null }, modifier = Modifier.fillMaxWidth()) {
                            Text("Copy previous set ($w x $r)")
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FnButton("Done", onCancel, Modifier.weight(1f), color = FnColors.LightTextSecondary)
            FnButton(if (loggedSets.isEmpty()) "Save set" else "Save set ${loggedSets.size + 1}", {
                val (valid, newErrors) = TypedSetInput.validate(type, weightText, repsText, distanceText, durationText)
                errors = newErrors
                if (valid != null) onSave(valid)
            }, Modifier.weight(1f), color = FnColors.Green)
        }
    }
}

/** [text] read as a number (blank counts as zero) plus [delta], never below zero. */
internal fun bumpNumber(text: String, delta: Double): String {
    val r = maxOf(0.0, (text.trim().replace(',', '.').toDoubleOrNull() ?: 0.0) + delta)
    // Round away floating point noise such as 102.10000000000001.
    val rounded = Math.round(r * 100) / 100.0
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
}

@Composable
internal fun StepButton(label: String, fontSize: androidx.compose.ui.unit.TextUnit = 28.sp, onClick: () -> Unit) {
    Box(
        Modifier.size(52.dp).clip(RoundedCornerShape(4.dp)).background(FnColors.Blue).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = Color.White, fontSize = fontSize, fontWeight = FontWeight.Bold) }
}
