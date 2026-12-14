package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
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

/** Holds the session and ticks the clock once a second while a workout is running. */
@Composable
fun WorkoutTimerScreen(clock: () -> Long = { System.currentTimeMillis() }) {
    var workout by remember { mutableStateOf<ActiveWorkout?>(null) }
    var now by remember { mutableLongStateOf(clock()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(workout?.isFinished) {
        while (workout != null && workout?.isFinished == false) {
            now = clock()
            delay(1_000L)
        }
        now = clock()
    }

    WorkoutTimerContent(
        workout = workout,
        nowMillis = now,
        error = error,
        onStartFree = { workout = ActiveWorkout.startFree(clock()); error = null },
        onAddSet = { name, reps, weight ->
            val current = workout ?: return@WorkoutTimerContent
            try {
                workout = current.addSet(name, reps, weight, WeightUnit.KG)
                error = null
            } catch (e: IllegalArgumentException) {
                error = e.message
            }
        },
        onFinish = { workout = workout?.finish(clock()) },
        onDone = { workout = null; error = null },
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
) {
    Column(
        Modifier.fillMaxWidth().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            workout == null -> {
                Text("Workout timer", style = MaterialTheme.typography.headlineMedium)
                Button(onClick = onStartFree) { Text("Start workout") }
            }
            workout.isFinished -> WorkoutSummary(workout, onDone)
            else -> ActiveWorkoutPanel(workout, nowMillis, error, onAddSet, onFinish)
        }
    }
}

@Composable
private fun ActiveWorkoutPanel(
    workout: ActiveWorkout,
    nowMillis: Long,
    error: String?,
    onAddSet: (String, Int, Double) -> Unit,
    onFinish: () -> Unit,
) {
    Text(workout.plannedTitle ?: "Workout", style = MaterialTheme.typography.headlineMedium)
    Text(formatElapsed(workout.elapsedMillis(nowMillis)), style = MaterialTheme.typography.displayMedium)

    workout.exercises.forEach { ex ->
        Text(ex.name, style = MaterialTheme.typography.titleMedium)
        if (ex.sets.isEmpty()) {
            Text("No sets yet", style = MaterialTheme.typography.bodyMedium)
        }
        ex.sets.forEachIndexed { i, set ->
            Text("Set ${i + 1}: ${set.reps} reps × ${"%.1f".format(set.weight)} ${set.unit.symbol}")
        }
    }

    HorizontalDivider()
    AddSetForm(onAddSet = onAddSet, error = error)
    HorizontalDivider()

    Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text("Finish workout") }
}

@Composable
private fun AddSetForm(onAddSet: (String, Int, Double) -> Unit, error: String?) {
    var name by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    Text("Add a set", style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Exercise, e.g. Close-grip bench press") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = reps,
            onValueChange = { reps = it.filter(Char::isDigit) },
            label = { Text("Reps") },
            singleLine = true,
            modifier = Modifier.width(120.dp),
        )
        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Weight (kg)") },
            singleLine = true,
            modifier = Modifier.width(160.dp),
        )
    }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Button(
        onClick = {
            onAddSet(name, reps.toIntOrNull() ?: 0, weight.toDoubleOrNull() ?: -1.0)
        },
    ) { Text("Add set") }
}

@Composable
private fun WorkoutSummary(workout: ActiveWorkout, onDone: () -> Unit) {
    val volume = workout.totalVolumeKg
    val equivalent: AnimalEquivalent? = AnimalEquivalents.pick(volume)

    Text("Workout complete", style = MaterialTheme.typography.headlineMedium)
    Text("Time: ${formatElapsed(workout.elapsedMillis(0L))}")
    Text("Total lifted: ${"%.0f".format(volume)} kg")
    if (equivalent != null) {
        Text(
            "You lifted ${equivalent.count} ${equivalent.animal.name}",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            "${equivalent.animal.name} weighs about ${"%.0f".format(equivalent.animal.averageKg)} kg on average.",
            style = MaterialTheme.typography.bodyMedium,
        )
    } else {
        Text("No weight lifted, so there is no animal to compare yet.")
    }
    Spacer(Modifier.height(8.dp))
    Button(onClick = onDone) { Text("Done") }
}
