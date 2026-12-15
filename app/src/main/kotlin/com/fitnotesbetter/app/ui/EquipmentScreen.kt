package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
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

    Column(Modifier.fillMaxSize()) {
        FnTopBar(title = "Bars and plates", onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            FnSectionHeader("Bars")
            if (barbells.isEmpty()) EmptyNote("No bars yet. The calculator uses 20 kg.")
            barbells.forEach { bar ->
                FnListRow(
                    title = "${exact(bar.weight)} ${bar.unit.symbol}",
                    trailing = { TextButton(onClick = { onDeleteBarbell(bar.id) }) { Text("DELETE", color = FnColors.Red, fontSize = 13.sp) } },
                )
            }
            FormBlock {
                OutlinedTextField(
                    value = barText,
                    onValueChange = { barText = it; barError = null },
                    label = { Text("Bar weight (${unit.symbol})") },
                    isError = barError != null,
                    supportingText = { barError?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                FnButton("Add bar", onClick = {
                    val (weight, error) = EquipmentInput.validateWeight(barText)
                    barError = error
                    if (weight != null) {
                        onAddBarbell(weight)
                        barText = ""
                    }
                })
            }

            FnSectionHeader("Plates")
            if (plates.isEmpty()) EmptyNote("No plates yet. The calculator uses its default set.")
            plates.forEach { plate ->
                FnListRow(
                    title = "${exact(plate.weight)} ${plate.unit.symbol} x ${plate.count}",
                    subtitle = if (plate.enabled) "In use" else "Not in use",
                    dotColor = if (plate.enabled) FnColors.Green else Color(0xFFBBBBBB),
                    onClick = { onSetPlateEnabled(plate.id, !plate.enabled) },
                    trailing = { TextButton(onClick = { onDeletePlate(plate.id) }) { Text("DELETE", color = FnColors.Red, fontSize = 13.sp) } },
                )
            }
            FormBlock {
                OutlinedTextField(
                    value = plateWeightText,
                    onValueChange = { plateWeightText = it; plateError = null },
                    label = { Text("Plate weight (${unit.symbol})") },
                    isError = plateError != null,
                    supportingText = { plateError?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = plateCountText,
                    onValueChange = { plateCountText = it; plateError = null },
                    label = { Text("How many") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                FnButton("Add plate", onClick = {
                    val (weight, weightError) = EquipmentInput.validateWeight(plateWeightText)
                    val (count, countError) = EquipmentInput.validateCount(plateCountText)
                    plateError = weightError ?: countError
                    if (weight != null && count != null) {
                        onAddPlate(weight, count)
                        plateWeightText = ""
                    }
                })
            }
        }
    }
}

@Composable
private fun EmptyNote(text: String) {
    Text(text, Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun FormBlock(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

/** Plate and bar weights keep their decimals, such as 1.25 kg, which formatWeight would round. */
private fun exact(value: Double): String = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
