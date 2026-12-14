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
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.calc.Calculators

/**
 * Plate loader, warm-up sets, and a rest timer display. The caller ticks the timer and passes
 * [restSecondsLeft]; [onStartRest] and [onStopRest] start and stop it.
 */
/** Plates used when the backup has none. Weights in kg. */
val DefaultPlatesKg = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

@Composable
fun CalculatorsContent(
    restSecondsLeft: Int,
    restRunning: Boolean,
    onStartRest: (seconds: Int) -> Unit,
    onStopRest: () -> Unit,
    onBack: () -> Unit,
    availablePlates: List<Double> = DefaultPlatesKg,
) {
    var targetText by remember { mutableStateOf("100") }
    var barText by remember { mutableStateOf("20") }
    var error by remember { mutableStateOf<String?>(null) }
    val target = targetText.trim().toDoubleOrNull()
    val bar = barText.trim().toDoubleOrNull()
    val plates = availablePlates

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Calculators", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = targetText, onValueChange = { targetText = it; error = null }, label = { Text("Target kg") }, singleLine = true)
            OutlinedTextField(value = barText, onValueChange = { barText = it; error = null }, label = { Text("Bar kg") }, singleLine = true)
        }
        error?.let { Text(it) }
        if (target != null && bar != null && target >= bar) {
            val load = Calculators.platesForTarget(target, bar, plates)
            Text("Per side: ${load.platesPerSide.joinToString { WorkoutAnalysis.formatWeight(it) }}")
            if (load.remainderPerSide > 0) {
                Text("Closest load is ${WorkoutAnalysis.formatWeight(load.achievedTotal)} kg. ${WorkoutAnalysis.formatWeight(load.remainderPerSide * 2)} kg short.")
            }
            val warm = Calculators.warmUps(target, bar)
            Text("Warm-up: ${warm.joinToString { WorkoutAnalysis.formatWeight(it) }} kg")
        } else if (target != null && bar != null) {
            Text("Target must be at least the bar weight.")
        }

        Text("Rest timer", style = MaterialTheme.typography.titleMedium)
        Text(if (restRunning) "${restSecondsLeft}s left" else "Ready (90s)")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onStartRest(90) }) { Text("Start 90s") }
            OutlinedButton(onClick = onStopRest) { Text("Stop") }
        }

        OutlinedButton(onClick = onBack) { Text("Back to log") }
    }
}
