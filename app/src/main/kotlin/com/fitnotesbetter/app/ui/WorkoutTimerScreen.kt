package com.fitnotesbetter.app.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.lazy.LazyColumn
import com.fitnotesbetter.core.workout.PastDay
import com.fitnotesbetter.core.workout.PastSet
import com.fitnotesbetter.core.workout.TimedSet
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.filled.Close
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
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.workout.ActiveWorkout
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.workout.KG_PER_LB
import com.fitnotesbetter.core.workout.PersonalBest
import com.fitnotesbetter.core.workout.PersonalBests
import com.fitnotesbetter.core.workout.PriorSet
import com.fitnotesbetter.core.workout.WorkoutSummary
import com.fitnotesbetter.core.workout.formatElapsed
import com.fitnotesbetter.core.workout.summary
import kotlinx.coroutines.delay

/**
 * Ticks the clock once a second while a workout is running. State is hoisted so it survives leaving the screen.
 * [history] is the user's earlier sets (see `WorkoutLog.toPriorSets()`), used to spot personal bests once the
 * workout is finished. Sets are logged against [exercises] chosen from the app's exercise picker, so names always
 * match the stored log.
 */
@Composable
fun WorkoutTimerScreen(
    workout: ActiveWorkout?,
    onWorkoutChange: (ActiveWorkout?) -> Unit,
    onBack: (() -> Unit)? = null,
    history: List<PriorSet> = emptyList(),
    exercises: List<Exercise> = emptyList(),
    categories: List<Category> = emptyList(),
    unit: WeightUnit = WeightUnit.KG,
    onCreateExercise: ((name: String, categoryId: Long, type: com.fitnotesbetter.core.model.ExerciseType) -> Unit)? = null,
    onFinished: (ActiveWorkout) -> Unit = {},
    /** Sets saved to the log since the timer started; cancelling deletes them. */
    loggedDuringWorkout: Int = 0,
    onCancelWorkout: () -> Unit = { onWorkoutChange(null) },
    /** Earlier sets of an exercise, newest day first, in [unit]. */
    setHistory: (exerciseName: String) -> List<PastDay> = { emptyList() },
    /** Changes to sets that were already in the log when the workout started. The log owns those. */
    onSetDoneInLog: (setId: Long, done: Boolean) -> Unit = { _, _ -> },
    onUpdateSetInLog: (setId: Long, reps: Int, weight: Double) -> Unit = { _, _, _ -> },
    onDeleteSetsFromLog: (setIds: List<Long>) -> Unit = {},
    clock: () -> Long = { System.currentTimeMillis() },
) {
    val personalBests = remember(workout, history) {
        if (workout?.isFinished == true) PersonalBests.detect(workout, history) else emptyList()
    }
    var popupDismissed by remember(workout?.startedAtMillis) { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(clock()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(workout?.isFinished, workout != null) {
        while (workout != null && workout.isFinished == false) {
            now = clock()
            delay(1_000L)
        }
        now = clock()
    }

    fun setAt(exIdx: Int, setIdx: Int) = workout?.exercises?.getOrNull(exIdx)?.sets?.getOrNull(setIdx)
    fun remove(positions: Set<Pair<Int, Int>>) {
        val current = workout?.takeUnless { it.isFinished } ?: return
        val logged = positions.mapNotNull { setAt(it.first, it.second)?.logId }
        onWorkoutChange(current.removeSets(positions))
        if (logged.isNotEmpty()) onDeleteSetsFromLog(logged)
    }

    WorkoutTimerContent(
        workout = workout,
        nowMillis = now,
        error = error,
        onStartFree = { onWorkoutChange(ActiveWorkout.startFree(clock())); error = null },
        onAddSet = { name, reps, weight ->
            val current = workout ?: return@WorkoutTimerContent
            try {
                onWorkoutChange(current.addSet(name, reps, weight, unit))
                error = null
            } catch (e: IllegalArgumentException) {
                error = e.message
            }
        },
        onFinish = {
            val current = workout
            if (current != null && !current.isFinished) {
                val finished = current.finish(clock())
                onWorkoutChange(finished)
                onFinished(finished)
            }
        },
        onDone = { onWorkoutChange(null); error = null },
        loggedDuringWorkout = loggedDuringWorkout,
        onCancelWorkout = { error = null; onCancelWorkout() },
        onBack = onBack,
        personalBests = personalBests,
        showPersonalBests = !popupDismissed,
        onDismissPersonalBests = { popupDismissed = true },
        exercises = exercises,
        categories = categories,
        unit = unit,
        onCreateExercise = onCreateExercise,
        setHistory = setHistory,
        onUpdateSet = { exIdx, setIdx, newReps, newWeight ->
            workout?.let { w ->
                if (!w.isFinished) {
                    onWorkoutChange(w.updateSet(exIdx, setIdx, newReps, newWeight))
                    setAt(exIdx, setIdx)?.logId?.let { onUpdateSetInLog(it, newReps, newWeight) }
                }
            }
        },
        onToggleDone = { exIdx, setIdx ->
            val w = workout
            val set = setAt(exIdx, setIdx)
            if (w != null && !w.isFinished && set != null) {
                onWorkoutChange(w.setDone(exIdx, setIdx, !set.done))
                set.logId?.let { onSetDoneInLog(it, !set.done) }
            }
        },
        onRemoveSets = ::remove,
    )
}

/** Stateless so screenshot tests can render every state with fixed data. */
@Composable
fun WorkoutTimerContent(
    workout: ActiveWorkout?,
    nowMillis: Long,
    error: String?,
    onStartFree: () -> Unit,
    onAddSet: (exerciseName: String, reps: Int, weight: Double) -> Unit,
    onFinish: () -> Unit,
    onDone: () -> Unit,
    onBack: (() -> Unit)? = null,
    personalBests: List<PersonalBest> = emptyList(),
    showPersonalBests: Boolean = false,
    onDismissPersonalBests: () -> Unit = {},
    exercises: List<Exercise> = emptyList(),
    categories: List<Category> = emptyList(),
    initialExercise: String = "",
    initialPicking: Boolean = false,
    unit: WeightUnit = WeightUnit.KG,
    onCreateExercise: ((name: String, categoryId: Long, type: com.fitnotesbetter.core.model.ExerciseType) -> Unit)? = null,
    onRemoveSets: (Set<Pair<Int, Int>>) -> Unit = {},
    onToggleDone: (exerciseIndex: Int, setIndex: Int) -> Unit = { _, _ -> },
    /** Positions of the selected sets. */
    initialSelected: Set<Pair<Int, Int>> = emptySet(),
    loggedDuringWorkout: Int = 0,
    onCancelWorkout: () -> Unit = {},
    initialConfirmingCancel: Boolean = false,
    setHistory: (exerciseName: String) -> List<PastDay> = { emptyList() },
    initialShowingHistory: Boolean = false,
    onUpdateSet: (exerciseIndex: Int, setIndex: Int, reps: Int, weight: Double) -> Unit = { _, _, _, _ -> },
    /** Exercise and set position of the set being edited. */
    initialEditing: Pair<Int, Int>? = null,
) {
    var editing by remember { mutableStateOf(initialEditing) }
    var picked by remember(workout?.startedAtMillis) { mutableStateOf(initialSelected) }
    var confirmingDelete by remember { mutableStateOf(false) }
    val positions = workout?.takeUnless { it.isFinished }?.exercises
        ?.flatMapIndexed { e, ex -> ex.sets.indices.map { e to it } }.orEmpty().toSet()
    val selected = picked intersect positions
    var confirmingCancel by remember { mutableStateOf(initialConfirmingCancel) }
    var chosenExercise by remember { mutableStateOf(initialExercise) }
    var picking by remember { mutableStateOf(initialPicking) }
    // Held here, not in the form, because the form leaves the screen while the picker is open.
    var reps by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var showingHistory by remember { mutableStateOf(initialShowingHistory) }
    if (picking) {
        ExercisePickerContent(
            exercises = exercises,
            categories = categories,
            log = if (onCreateExercise != null) com.fitnotesbetter.core.model.WorkoutLog(categories, exercises, emptyList()) else null,
            onCreate = onCreateExercise?.let { create ->
                { name, categoryId, type -> create(name, categoryId, type); chosenExercise = name; picking = false }
            },
            onPick = {
                chosenExercise = it.name
                picking = false
                showingHistory = setHistory(it.name).isNotEmpty()
            },
            onCancel = { picking = false },
        )
        return
    }
    if (showingHistory && workout != null && !workout.isFinished) {
        SetHistoryPicker(
            exerciseName = chosenExercise,
            days = setHistory(chosenExercise),
            unit = unit,
            onPick = { set ->
                reps = set.reps.toString()
                weight = WorkoutAnalysis.formatWeight(set.weight)
                showingHistory = false
            },
            onClose = { showingHistory = false },
        )
        return
    }
    val finishedPage = workout?.isFinished == true
    Box(
        Modifier.fillMaxSize().let { if (finishedPage) it.background(MaterialTheme.colorScheme.surface).statusBarsPadding() else it },
    ) {
    Column(Modifier.fillMaxSize()) {
        if (selected.isNotEmpty()) {
            SelectionTopBar(selected.size, onClose = { picked = emptySet() }, onDelete = { confirmingDelete = true })
        } else if (!finishedPage) FnTopBar(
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
                workout.isFinished -> WorkoutSummaryPage(workout, personalBests, unit, onDone)
                else -> ActiveWorkoutPanel(
                    workout, nowMillis, error, chosenExercise, unit, reps, { reps = it }, weight, { weight = it },
                    { picking = true },
                    if (setHistory(chosenExercise).isNotEmpty()) ({ showingHistory = true }) else null,
                    onAddSet, onFinish, { exIdx, setIdx -> editing = exIdx to setIdx },
                    // Positions shift when a set goes, so any selection is dropped with it.
                    { exIdx, setIdx -> picked = emptySet(); onRemoveSets(setOf(exIdx to setIdx)) },
                    onToggleDone, selected,
                    { group -> picked = if (selected.containsAll(group)) selected - group else selected + group },
                    { confirmingCancel = true },
                )
            }
        }
    }
    if (workout?.isFinished == true && showPersonalBests && personalBests.isNotEmpty()) {
        PersonalBestPopup(personalBests, unit, onDismissPersonalBests)
    }
    if (confirmingDelete && selected.isNotEmpty()) {
        ConfirmDeleteSets(
            selected.size,
            onConfirm = { confirmingDelete = false; onRemoveSets(selected); picked = emptySet() },
            onDismiss = { confirmingDelete = false },
        )
    }
    editing?.let { (exIdx, setIdx) ->
        val exercise = workout?.takeUnless { it.isFinished }?.exercises?.getOrNull(exIdx)
        val set = exercise?.sets?.getOrNull(setIdx)
        if (exercise != null && set != null) {
            EditSetDialog(
                title = "${exercise.name}, set ${setIdx + 1}",
                set = set,
                onSave = { newReps, newWeight -> onUpdateSet(exIdx, setIdx, newReps, newWeight); editing = null },
                onDismiss = { editing = null },
            )
        }
    }
    if (confirmingCancel && workout != null && !workout.isFinished) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmingCancel = false },
            title = { Text("Cancel this workout?") },
            text = {
                Text(
                    "Nothing from this workout will be saved." + when (loggedDuringWorkout) {
                        0 -> ""
                        1 -> " This includes 1 set you already added to the log while the timer was running."
                        else -> " This includes $loggedDuringWorkout sets you already added to the log while the timer was running."
                    },
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { confirmingCancel = false; onCancelWorkout() }) {
                    Text("CANCEL WORKOUT", color = FnColors.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmingCancel = false }) { Text("KEEP GOING", color = FnColors.Blue) }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        )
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

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ActiveWorkoutPanel(
    workout: ActiveWorkout,
    nowMillis: Long,
    error: String?,
    exerciseName: String,
    unit: WeightUnit,
    reps: String,
    onRepsChange: (String) -> Unit,
    weight: String,
    onWeightChange: (String) -> Unit,
    onPickExercise: () -> Unit,
    onShowHistory: (() -> Unit)?,
    onAddSet: (String, Int, Double) -> Unit,
    onFinish: () -> Unit,
    onEditSet: (Int, Int) -> Unit,
    onRemoveSet: (Int, Int) -> Unit,
    onToggleDone: (Int, Int) -> Unit,
    selected: Set<Pair<Int, Int>>,
    onToggleSelected: (Set<Pair<Int, Int>>) -> Unit,
    onCancel: () -> Unit,
) {
    BigDigits(formatElapsed(workout.elapsedMillis(nowMillis)))

    // The form comes before the logged sets, so adding a set grows the list below it and never moves the form or its button.
    AddSetForm(
        exerciseName = exerciseName, unit = unit, reps = reps, onRepsChange = onRepsChange, weight = weight,
        onWeightChange = onWeightChange, onPickExercise = onPickExercise, onShowHistory = onShowHistory,
        onAddSet = onAddSet, error = error,
    )

    val selecting = selected.isNotEmpty()
    workout.exercises.forEachIndexed { exIdx, ex ->
        val group = ex.sets.indices.map { exIdx to it }.toSet()
        FnSectionHeader(
            ex.name,
            Modifier
                .background(if (group.isNotEmpty() && selected.containsAll(group)) SelectedTint else Color.Transparent)
                .combinedClickable(
                    enabled = group.isNotEmpty(),
                    onClick = { if (selecting) onToggleSelected(group) },
                    onLongClick = { onToggleSelected(group) },
                ),
        )
        if (ex.sets.isEmpty()) FnListRow("No sets yet")
        ex.sets.forEachIndexed { i, set ->
            val here = setOf(exIdx to i)
            FnListRow(
                "Set ${i + 1}",
                // A distance or time set has no reps and weight to edit.
                onClick = { if (selecting) onToggleSelected(here) else if (set.label == null) onEditSet(exIdx, i) },
                onLongClick = { onToggleSelected(here) },
                highlighted = (exIdx to i) in selected,
                trailing = {
                    Text(
                        set.label ?: "${set.reps} x ${WorkoutAnalysis.formatWeight(set.weight)} ${set.unit.symbol}",
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue,
                    )
                    Box(
                        Modifier.clip(androidx.compose.foundation.shape.CircleShape)
                            .clickable(onClickLabel = "Tick set ${i + 1} of ${ex.name}") { onToggleDone(exIdx, i) }
                            .padding(8.dp),
                    ) { DoneMark(set.done) }
                    DeleteSetButton("Delete set ${i + 1} of ${ex.name}") { onRemoveSet(exIdx, i) }
                },
            )
        }
    }
    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FnButton("Finish workout", onFinish, Modifier.fillMaxWidth(), FnColors.Red)
        androidx.compose.material3.TextButton(onClick = onCancel, modifier = Modifier.padding(top = 8.dp)) {
            Text("CANCEL WORKOUT", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun AddSetForm(
    exerciseName: String,
    unit: WeightUnit,
    reps: String,
    onRepsChange: (String) -> Unit,
    weight: String,
    onWeightChange: (String) -> Unit,
    onPickExercise: () -> Unit,
    onShowHistory: (() -> Unit)?,
    onAddSet: (String, Int, Double) -> Unit,
    error: String?,
) {
    var missingExercise by remember { mutableStateOf(false) }

    FnSectionHeader("Add a set")
    FnListRow(
        title = exerciseName.ifEmpty { "Choose exercise" },
        subtitle = "Search by name or browse by category",
        onClick = onPickExercise,
        trailing = { Text("CHANGE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue) },
    )
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RepsAndWeightFields(reps, onRepsChange, weight, onWeightChange, unit)
        onShowHistory?.let { show ->
            androidx.compose.material3.OutlinedButton(onClick = show, modifier = Modifier.fillMaxWidth()) {
                Text("Pick from history", color = FnColors.Blue, fontWeight = FontWeight.Bold)
            }
        }
        FnButton("Add set", {
            if (exerciseName.isEmpty()) {
                missingExercise = true
            } else {
                onAddSet(exerciseName, reps.toIntOrNull() ?: 0, weight.toDoubleOrNull() ?: -1.0)
            }
        })
        if (missingExercise && exerciseName.isEmpty()) {
            Text("Choose an exercise first.", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
    }
}

/** Every earlier set of one exercise. Tapping one copies its weight and reps into the Add set form. */
@Composable
private fun SetHistoryPicker(
    exerciseName: String,
    days: List<PastDay>,
    unit: WeightUnit,
    onPick: (PastSet) -> Unit,
    onClose: () -> Unit,
) {
    // Screenshot tests have no back dispatcher.
    if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler(onBack = onClose)
    Column(Modifier.fillMaxSize()) {
        FnTopBar(title = exerciseName, subtitle = "Tap a set to fill it in", onBack = onClose)
        LazyColumn(Modifier.fillMaxSize()) {
            days.forEach { day ->
                item { FnSectionHeader(friendlyDate(day.date)) }
                items(day.sets.size) { i ->
                    val set = day.sets[i]
                    FnListRow(
                        title = "${WorkoutAnalysis.formatWeight(set.weight)} ${unit.symbol} x ${set.reps}",
                        onClick = { onPick(set) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RepsAndWeightFields(
    reps: String,
    onRepsChange: (String) -> Unit,
    weight: String,
    onWeightChange: (String) -> Unit,
    unit: WeightUnit,
) {
    // 2.5 kg is the smallest usual plate jump; pounds go in fives.
    val step = if (unit == WeightUnit.KG) 2.5 else 5.0
    val stepText = WorkoutAnalysis.formatWeight(step)
    OutlinedTextField(
        value = reps,
        onValueChange = { onRepsChange(it.filter(Char::isDigit)) },
        label = { Text("Reps") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        StepButton("-$stepText", 17.sp) { onWeightChange(bumpNumber(weight, -step)) }
        OutlinedTextField(
            value = weight,
            onValueChange = { onWeightChange(it.filter { c -> c.isDigit() || c == '.' }) },
            label = { Text("Weight (${unit.symbol})") },
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        StepButton("+$stepText", 17.sp) { onWeightChange(bumpNumber(weight, step)) }
    }
}

/** Changes a set already added to the running workout. Save stays off until both fields hold a usable number. */
@Composable
private fun EditSetDialog(title: String, set: TimedSet, onSave: (reps: Int, weight: Double) -> Unit, onDismiss: () -> Unit) {
    var reps by remember { mutableStateOf(set.reps.toString()) }
    var weight by remember { mutableStateOf(bumpNumber(set.weight.toString(), 0.0)) }
    val newReps = reps.toIntOrNull()?.takeIf { it > 0 }
    val newWeight = weight.toDoubleOrNull()
    val valid = newReps != null && newWeight != null
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RepsAndWeightFields(reps, { reps = it }, weight, { weight = it }, set.unit)
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { onSave(newReps!!, newWeight!!) }, enabled = valid) {
                Text("SAVE", color = if (valid) FnColors.Blue else MaterialTheme.colorScheme.outline, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text("CANCEL", color = FnColors.Blue) }
        },
        containerColor = MaterialTheme.colorScheme.surface,
    )
}

@Composable
private fun WorkoutSummaryPage(workout: ActiveWorkout, personalBests: List<PersonalBest>, unit: WeightUnit, onDone: () -> Unit) {
    val summary: WorkoutSummary = workout.summary()
    val equivalent: AnimalEquivalent? = AnimalEquivalents.pick(summary.totalVolumeKg)
    val liftedText = "${formatIn(unit, summary.totalVolumeKg)} ${unit.symbol}"

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (equivalent != null) {
            AnimalIllustration(equivalent.animal.name, equivalent.count)
            val plural = if (equivalent.count == 1) equivalent.animal.name else equivalent.animal.plural
            Text("Congratulations!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) { append("You lifted ") }
                    withStyle(SpanStyle(color = FnColors.Blue)) { append("${equivalent.count} $plural") }
                },
                fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            )
            Text(
                "You lifted $liftedText during this workout. ${indefinite(equivalent.animal.name)} weighs " +
                    "${formatIn(unit, equivalent.animal.averageKg)} ${unit.symbol} on average!",
                fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, lineHeight = 22.sp,
            )
        } else {
            Text("Workout complete", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Text(
                "No weight was logged, so there is no animal to compare to this time.",
                fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
            )
        }

        SummaryCard("WORKOUT SUMMARY") {
            CardRow("Duration", formatElapsed(summary.durationMillis))
            CardRow("Exercises", summary.exercises.size.toString())
            CardRow("Sets", summary.totalSets.toString())
            CardRow("Reps", summary.totalReps.toString())
            CardRow("Total lifted (${unit.symbol})", formatIn(unit, summary.totalVolumeKg))
        }

        if (personalBests.isNotEmpty()) PersonalBestsCard(personalBests, unit)

        if (summary.exercises.isNotEmpty()) {
            SummaryCard("EXERCISES") {
                summary.exercises.forEach { ex ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(ex.name, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "${ex.sets} ${if (ex.sets == 1) "set" else "sets"}, ${ex.reps} reps, top ${formatIn(unit, ex.topWeightKg)} ${unit.symbol}",
                                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text("${formatIn(unit, ex.volumeKg)} ${unit.symbol}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        FnButton("Done", onDone, Modifier.fillMaxWidth())
    }
}

/** Formats a weight held in kg for display in [unit], with thousands separators once it reaches 10. */
private fun formatIn(unit: WeightUnit, kg: Double): String {
    val value = if (unit == WeightUnit.KG) kg else kg / KG_PER_LB
    val whole = Math.round(value)
    return if (value >= 10 || value == whole.toDouble()) "%,d".format(whole) else WorkoutAnalysis.formatWeight(value)
}

/** "A Rhino", "An Elephant". Used in the sentence about the animal's average weight. */
private fun indefinite(name: String): String =
    (if (name.first().lowercaseChar() in "aeiou") "An " else "A ") + name

@Composable
private fun SummaryCard(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun CardRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** The second card on the finish page: how many records the session set, with a flame in the corner. */
@Composable
private fun PersonalBestsCard(personalBests: List<PersonalBest>, unit: WeightUnit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.fillMaxWidth().clip(shape).background(Color(0xFFFFF4E5)).border(1.dp, Color(0xFFFFD699), shape),
    ) {
        FlameIcon(Modifier.align(Alignment.TopEnd).padding(14.dp), size = 30.dp)
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("PERSONAL BESTS", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color(0xFF7A4B00))
            Text(
                if (personalBests.size == 1) "1 personal best" else "${personalBests.size} personal bests",
                fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B2A12),
            )
            Spacer(Modifier.height(6.dp))
            personalBests.forEach { pb ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(pb.exerciseName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B2A12))
                        Text("${pb.kind.label}, was ${formatIn(unit, pb.previousKg)} ${unit.symbol}", fontSize = 13.sp, color = Color(0xFF7A6A55))
                    }
                    Text("${formatIn(unit, pb.valueKg)} ${unit.symbol}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD35400))
                }
            }
        }
    }
}

/**
 * Pop-up shown over the summary when the workout set records. Drawn in the same tree rather than as a
 * window so screenshot tests can render it. Tapping the dimmed area or the button closes it.
 */
@Composable
private fun PersonalBestPopup(personalBests: List<PersonalBest>, unit: WeightUnit, onDismiss: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.padding(24.dp).fillMaxWidth().clickable(enabled = false) {},
            shape = RoundedCornerShape(4.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("\u2605", fontSize = 40.sp, color = FnColors.Gold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Text(
                    if (personalBests.size == 1) "New personal best!" else "${personalBests.size} new personal bests!",
                    fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                personalBests.forEach { pb ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(pb.exerciseName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            "${pb.kind.label}: ${formatIn(unit, pb.valueKg)} ${unit.symbol} (was ${formatIn(unit, pb.previousKg)} ${unit.symbol})",
                            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                FnButton("Nice", onDismiss, Modifier.fillMaxWidth(), FnColors.Green)
            }
        }
    }
}

/** Small red cross at the end of a set row. */
@Composable
internal fun DeleteSetButton(description: String, onClick: () -> Unit) {
    androidx.compose.material3.IconButton(onClick = onClick) {
        androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Default.Close, contentDescription = description, tint = FnColors.Red)
    }
}
