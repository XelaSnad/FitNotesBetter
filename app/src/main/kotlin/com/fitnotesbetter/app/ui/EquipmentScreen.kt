package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.fitnotesbetter.core.equipment.Barbell
import com.fitnotesbetter.core.equipment.EquipmentInput
import com.fitnotesbetter.core.equipment.Plate
import com.fitnotesbetter.core.model.WeightUnit

/**
 * Bars and plates for the plate calculator. Plates marked in use are the ones the calculator loads. Callbacks
 * receive validated input only.
 */
@Composable
fun EquipmentContent(
    barbells: List<Barbell>,
    plates: List<Plate>,
    unit: WeightUnit,
    onAddBarbell: (weight: Double) -> Unit,
    onDeleteBarbell: (id: Long) -> Unit,
    onAddPlate: (weight: Double, count: Int) -> Unit,
    onSetPlateEnabled: (id: Long, enabled: Boolean) -> Unit,
    onDeletePlate: (id: Long) -> Unit,
    onBack: () -> Unit,
) {
    var barText by remember { mutableStateOf("") }
    var barError by remember { mutableStateOf<String?>(null) }
    var plateWeightText by remember { mutableStateOf("") }
    var plateCountText by remember { mutableStateOf("20") }
    var plateError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text("Bars and plates", style = MaterialTheme.typography.titleMedium)
        }

        Text("Bars", style = MaterialTheme.typography.titleMedium)
        if (barbells.isEmpty()) Text("No bars yet. The calculator uses 20 kg.")
        barbells.forEach { bar ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${exact(bar.weight)} ${bar.unit.symbol}")
                OutlinedButton(onClick = { onDeleteBarbell(bar.id) }) { Text("Delete") }
            }
        }
        OutlinedTextField(
            value = barText,
            onValueChange = { barText = it; barError = null },
            label = { Text("Bar weight (${unit.symbol})") },
            isError = barError != null,
            supportingText = { barError?.let { Text(it) } },
            singleLine = true,
        )
        Button(onClick = {
            val (weight, error) = EquipmentInput.validateWeight(barText)
            barError = error
            if (weight != null) {
                onAddBarbell(weight)
                barText = ""
            }
        }) { Text("Add bar") }

        Text("Plates", style = MaterialTheme.typography.titleMedium)
        if (plates.isEmpty()) Text("No plates yet. The calculator uses its default set.")
        plates.forEach { plate ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${exact(plate.weight)} ${plate.unit.symbol} x ${plate.count}")
                OutlinedButton(onClick = { onSetPlateEnabled(plate.id, !plate.enabled) }) {
                    Text(if (plate.enabled) "In use" else "Not in use")
                }
                OutlinedButton(onClick = { onDeletePlate(plate.id) }) { Text("Delete") }
            }
        }
        OutlinedTextField(
            value = plateWeightText,
            onValueChange = { plateWeightText = it; plateError = null },
            label = { Text("Plate weight (${unit.symbol})") },
            isError = plateError != null,
            supportingText = { plateError?.let { Text(it) } },
            singleLine = true,
        )
        OutlinedTextField(
            value = plateCountText,
            onValueChange = { plateCountText = it; plateError = null },
            label = { Text("How many") },
            singleLine = true,
        )
        Button(onClick = {
            val (weight, weightError) = EquipmentInput.validateWeight(plateWeightText)
            val (count, countError) = EquipmentInput.validateCount(plateCountText)
            plateError = weightError ?: countError
            if (weight != null && count != null) {
                onAddPlate(weight, count)
                plateWeightText = ""
            }
        }) { Text("Add plate") }
    }
}

/** Plate and bar weights keep their decimals, such as 1.25 kg, which formatWeight would round. */
private fun exact(value: Double): String = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
