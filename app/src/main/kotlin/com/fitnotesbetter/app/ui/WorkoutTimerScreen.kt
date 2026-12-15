package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.animals.AnimalEquivalent
import com.fitnotesbetter.core.animals.AnimalEquivalents
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.workout.ActiveWorkout
import com.fitnotesbetter.core.workout.formatElapsed
import kotlinx.coroutines.delay

/** Ticks the clock once a second while a workout is running. State is hoisted so it survives leaving the screen. */
@Composable
fun WorkoutTimerScreen(
    workout: ActiveWorkout?,
    onWorkoutChange: (ActiveWorkout?) -> Unit,
    onBack: (() -> Unit)? = null,
    clock: () -> Long = { System.currentTimeMillis() },
) {
    var now by remember { mutableLongStateOf(clock()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(workout?.isFinished, workout != null) {
        while (workout != null && workout.isFinished == false) {
            now = clock()
            delay(1_000L)
        }
        now = clock()
    }

    WorkoutTimerContent(
        workout = workout,
        nowMillis = now,
        error = error,
        onStartFree = { onWorkoutChange(ActiveWorkout.startFree(clock())); error = null },
        onAddSet = { name, reps, weight ->
            val current = workout ?: return@WorkoutTimerContent
            try {
                onWorkoutChange(current.addSet(name, reps, weight, WeightUnit.KG))
                error = null
            } catch (e: IllegalArgumentException) {
                error = e.message
            }
        },
        onFinish = { onWorkoutChange(workout?.finish(clock())) },
        onDone = { onWorkoutChange(null); error = null },
        onBack = onBack,
    )
}

/** Stateless so screenshot tests can render every state with fixed data. */
@Composable
fun WorkoutTimerContent(
    workout: ActiveWorkout?,
    nowMillis: Long,
    error: String?,
    onStartFree: () -> Unit,
    onAddSet: (exerciseName: String, reps: Int, weightKg: Double) -> Unit,
    onFinish: () -> Unit,
    onDone: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    Column(Modifier.fillMaxSize()) {
        FnTopBar(
            onBack = onBack,
            title =
            when {
                workout == null -> "Workout timer"
                workout.isFinished -> "Workout complete"
                else -> workout.plannedTitle ?: "Workout"
            },
        )
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            when {
                workout == null -> {
                    BigDigits("0:00", FnColors.LightTextSecondary)
                    Column(Modifier.padding(horizontal = 16.dp)) { FnButton("Start workout", onStartFree, Modifier.fillMaxWidth(), FnColors.Green) }
                }
                workout.isFinished -> WorkoutSummary(workout, onDone)
                else -> ActiveWorkoutPanel(workout, nowMillis, error, onAddSet, onFinish)
            }
        }
    }
}

@Composable
private fun BigDigits(text: String, color: androidx.compose.ui.graphics.Color = FnColors.Blue) {
    Text(
        text, fontSize = 72.sp, fontWeight = FontWeight.Light, color = color,
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

@Composable
private fun ActiveWorkoutPanel(
    workout: ActiveWorkout,
    nowMillis: Long,
    error: String?,
    onAddSet: (String, Int, Double) -> Unit,
    onFinish: () -> Unit,
) {
    BigDigits(formatElapsed(workout.elapsedMillis(nowMillis)))

    workout.exercises.forEach { ex ->
        FnSectionHeader(ex.name)
        if (ex.sets.isEmpty()) FnListRow("No sets yet")
        ex.sets.forEachIndexed { i, set ->
            FnListRow("Set ${i + 1}", trailing = {
                Text("${set.reps} x ${"%.1f".format(set.weight)} ${set.unit.symbol}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue)
            })
        }
    }

    AddSetForm(onAddSet = onAddSet, error = error)
    Column(Modifier.padding(16.dp)) { FnButton("Finish workout", onFinish, Modifier.fillMaxWidth(), FnColors.Red) }
}

@Composable
private fun AddSetForm(onAddSet: (String, Int, Double) -> Unit, error: String?) {
    var name by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    FnSectionHeader("Add a set")
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Exercise, e.g. Close-grip bench press") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = reps,
                onValueChange = { reps = it.filter(Char::isDigit) },
                label = { Text("Reps") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Weight (kg)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
        FnButton("Add set", { onAddSet(name, reps.toIntOrNull() ?: 0, weight.toDoubleOrNull() ?: -1.0) })
    }
}

@Composable
private fun WorkoutSummary(workout: ActiveWorkout, onDone: () -> Unit) {
    val volume = workout.totalVolumeKg
    val equivalent: AnimalEquivalent? = AnimalEquivalents.pick(volume)

    BigDigits(formatElapsed(workout.elapsedMillis(0L)))
    FnSectionHeader("Summary")
    FnListRow("Total lifted", trailing = {
        Text("${"%.0f".format(volume)} kg", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue)
    })
    if (equivalent != null) {
        FnListRow(
            "You lifted ${equivalent.count} ${equivalent.animal.name}",
            subtitle = "${equivalent.animal.name} weighs about ${"%.0f".format(equivalent.animal.averageKg)} kg on average",
        )
    } else {
        FnListRow("No weight lifted yet", subtitle = "Nothing to compare to an animal")
    }
    Spacer(Modifier.height(16.dp))
    Column(Modifier.padding(horizontal = 16.dp)) { FnButton("Done", onDone, Modifier.fillMaxWidth()) }
}
