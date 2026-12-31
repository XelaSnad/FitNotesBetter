package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.measure.MeasurementInput
import com.fitnotesbetter.core.measure.MeasurementUnit
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.progress.SeriesPoint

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
    val surface = MaterialTheme.colorScheme.surface

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FnTopBar("Measurements", onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            FnSectionHeader("Latest")
            if (log.measurementTypes.isEmpty()) FnListRow("No measurements yet.")
            log.measurementTypes.forEachIndexed { i, type ->
                val last = latest[type.id]
                FnListRow(
                    type.name,
                    subtitle = last?.date?.let { friendlyDate(it) } ?: "no readings",
                    dotColor = categoryColor(i),
                    onClick = { selectedTypeId = type.id },
                    trailing = {
                        if (last != null) Text(
                            "${WorkoutAnalysis.formatWeight(last.value)} ${type.unit.symbol}",
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue,
                        )
                    },
                )
            }

            if (log.measurementTypes.isNotEmpty()) {
                val chosen = log.measurementTypes.firstOrNull { it.id == selectedTypeId }
                val points = log.measurementRecords
                    .filter { it.typeId == selectedTypeId }
                    .sortedBy { it.date }
                    .map { SeriesPoint(it.date, it.value) }
                FnSectionHeader("Trend: ${chosen?.name ?: ""} (${chosen?.unit?.symbol ?: ""})")
                Column(Modifier.fillMaxWidth().background(surface).padding(bottom = 12.dp)) {
                    FnTabChips(log.measurementTypes.map { it.id to it.name }, selectedTypeId, { selectedTypeId = it })
                    LineChart(points, Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }

                FnSectionHeader("Record a reading")
                Column(Modifier.fillMaxWidth().background(surface).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = valueText,
                        onValueChange = { valueText = it; valueError = null },
                        label = { Text("Value") },
                        isError = valueError != null,
                        supportingText = { valueError?.let { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FnButton("Save reading", onClick = {
                        val (value, err) = MeasurementInput.validateValue(valueText)
                        valueError = err
                        val typeId = selectedTypeId
                        if (value != null && typeId != null) {
                            onAddRecord(typeId, value)
                            valueText = ""
                        }
                    })
                }
            }

            FnSectionHeader("Add a measurement")
            Column(Modifier.fillMaxWidth().background(surface).padding(bottom = 16.dp)) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it; nameError = null },
                    label = { Text("Name, such as Waist") },
                    isError = nameError != null,
                    supportingText = { nameError?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
                )
                FnTabChips(MeasurementUnit.entries.map { it to it.symbol }, newUnit, { newUnit = it })
                FnButton("Add measurement", modifier = Modifier.padding(start = 16.dp, top = 8.dp), onClick = {
                    nameError = MeasurementInput.validateName(newName)
                    if (nameError == null) {
                        onAddType(newName.trim(), newUnit)
                        newName = ""
                    }
                })
            }
        }
    }
}
