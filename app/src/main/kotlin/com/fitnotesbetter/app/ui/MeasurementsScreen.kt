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
import com.fitnotesbetter.core.measure.MeasurementInput
import com.fitnotesbetter.core.measure.MeasurementType
import com.fitnotesbetter.core.measure.MeasurementUnit
import com.fitnotesbetter.core.model.WorkoutLog

/**
 * Body measurements: define types (waist, neck, ...), record readings, and see the latest of each.
 * Stateless apart from form fields. Callbacks receive validated input only.
 */
@Composable
fun MeasurementsContent(
    log: WorkoutLog,
    onAddType: (name: String, unit: MeasurementUnit) -> Unit,
    onAddRecord: (typeId: Long, value: Double) -> Unit,
    onBack: () -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    var newUnit by remember { mutableStateOf(MeasurementUnit.CM) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var selectedTypeId by remember { mutableStateOf<Long?>(log.measurementTypes.firstOrNull()?.id) }
    var valueText by remember { mutableStateOf("") }
    var valueError by remember { mutableStateOf<String?>(null) }
    val latest = MeasurementInput.latestByType(log.measurementRecords)

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Measurements", style = MaterialTheme.typography.headlineSmall) }

        items(log.measurementTypes) { type: MeasurementType ->
            val last = latest[type.id]
            val text = last?.let { "${WorkoutAnalysis.formatWeight(it.value)} ${type.unit.symbol} on ${it.date}" } ?: "no readings"
            Text("${type.name}: $text")
        }

        item {
            Text("Add a measurement", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it; nameError = null },
                label = { Text("Name, such as Waist") },
                isError = nameError != null,
                supportingText = { nameError?.let { Text(it) } },
                singleLine = true,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MeasurementUnit.entries.forEach { unit ->
                    OutlinedButton(onClick = { newUnit = unit }) {
                        Text(if (unit == newUnit) "[${unit.symbol}]" else unit.symbol)
                    }
                }
            }
        }
        item {
            Button(onClick = {
                nameError = MeasurementInput.validateName(newName)
                if (nameError == null) {
                    onAddType(newName.trim(), newUnit)
                    newName = ""
                }
            }) { Text("Add measurement") }
        }

        if (log.measurementTypes.isNotEmpty()) {
            item {
                val chosen = log.measurementTypes.firstOrNull { it.id == selectedTypeId }
                val points = log.measurementRecords
                    .filter { it.typeId == selectedTypeId }
                    .sortedBy { it.date }
                    .map { com.fitnotesbetter.core.progress.SeriesPoint(it.date, it.value) }
                Text("Trend: ${chosen?.name ?: ""} (${chosen?.unit?.symbol ?: ""})", style = MaterialTheme.typography.titleMedium)
                LineChart(points)
            }
            item { Text("Record a reading", style = MaterialTheme.typography.titleMedium) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    log.measurementTypes.forEach { t ->
                        OutlinedButton(onClick = { selectedTypeId = t.id }) {
                            Text(if (t.id == selectedTypeId) "[${t.name}]" else t.name)
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it; valueError = null },
                    label = { Text("Value") },
                    isError = valueError != null,
                    supportingText = { valueError?.let { Text(it) } },
                    singleLine = true,
                )
            }
            item {
                Button(onClick = {
                    val (value, err) = MeasurementInput.validateValue(valueText)
                    valueError = err
                    val typeId = selectedTypeId
                    if (value != null && typeId != null) {
                        onAddRecord(typeId, value)
                        valueText = ""
                    }
                }) { Text("Save reading") }
            }
        }

        item { Column { OutlinedButton(onClick = onBack) { Text("Back to log") } } }
    }
}
