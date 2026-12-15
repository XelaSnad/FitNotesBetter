package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.calc.Calculators

/**
 * Plate loader, warm-up sets, one-rep max, and a rest timer. The caller ticks the timer and passes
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
    var repsText by remember { mutableStateOf("5") }
    val target = targetText.trim().toDoubleOrNull()
    val bar = barText.trim().toDoubleOrNull()
    val reps = repsText.trim().toIntOrNull()

    Column(Modifier.fillMaxSize()) {
        FnTopBar("Calculators", onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            FnSectionHeader("Barbell")
            Row(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(targetText, { targetText = it }, Modifier.weight(1f), label = { Text("Target (kg)") }, singleLine = true)
                OutlinedTextField(barText, { barText = it }, Modifier.weight(1f), label = { Text("Bar (kg)") }, singleLine = true)
            }
            if (target != null && bar != null && target >= bar) {
                val load = Calculators.platesForTarget(target, bar, availablePlates)
                FnSectionHeader("Plates per side")
                ResultRow(
                    if (load.platesPerSide.isEmpty()) "Bar only"
                    else load.platesPerSide.joinToString(" + ") { WorkoutAnalysis.formatWeight(it) },
                    if (load.remainderPerSide > 0)
                        "Closest is ${WorkoutAnalysis.formatWeight(load.achievedTotal)} kg, ${WorkoutAnalysis.formatWeight(load.remainderPerSide * 2)} kg short"
                    else "${WorkoutAnalysis.formatWeight(load.achievedTotal)} kg total",
                )
                FnSectionHeader("Warm-up sets")
                val warm = Calculators.warmUps(target, bar)
                warm.forEachIndexed { i, w ->
                    FnListRow("Set ${i + 1}", trailing = { Value("${WorkoutAnalysis.formatWeight(w)} kg") })
                }
            } else if (target != null && bar != null) {
                FnSectionHeader("Plates per side")
                FnListRow("Target must be at least the bar weight")
            }

            FnSectionHeader("One-rep max")
            Row(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(repsText, { repsText = it.filter(Char::isDigit) }, Modifier.weight(1f), label = { Text("Reps at target") }, singleLine = true)
                Text(
                    if (target != null && reps != null && reps > 0)
                        "${WorkoutAnalysis.formatWeight(WorkoutAnalysis.estimatedOneRepMax(target, reps))} kg" else "-",
                    fontSize = 28.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue,
                    modifier = Modifier.weight(1f),
                )
            }

            FnSectionHeader("Rest timer")
            Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    if (restRunning) "%d:%02d".format(restSecondsLeft / 60, restSecondsLeft % 60) else "1:30",
                    fontSize = 56.sp, fontWeight = FontWeight.Light,
                    color = if (restRunning) FnColors.Blue else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FnButton("Start 90s", { onStartRest(90) }, color = FnColors.Green)
                    FnButton("Stop", onStopRest, color = FnColors.Red)
                }
            }
            Column(Modifier.padding(bottom = 24.dp)) {}
        }
    }
}

@Composable
private fun ResultRow(title: String, summary: String) = FnListRow(title, subtitle = summary)

@Composable
private fun Value(text: String) = Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue)
