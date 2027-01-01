package com.fitnotesbetter.app.ui

import com.fitnotesbetter.core.workout.setHistory
import com.fitnotesbetter.core.workout.toPriorSets
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.app.data.BackupImporter
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.Backup
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.model.toWorkoutLog
import com.fitnotesbetter.core.store.WorkoutStore
import com.fitnotesbetter.app.settings.SettingsStore
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


private enum class Destination { Import, Log, PickExercise, EnterSet, Exercises, BodyWeight, Calendar, Settings, Routines, Analysis, History, Breakdown, Measurements, Calculators, StartWorkout, Goals, Strength, Equipment, WorkoutTimer }

/**
 * App shell. Holds navigation and the loaded workout data. Every store call runs on Dispatchers.IO.
 */
@Composable
fun AppRoot(
    store: WorkoutStore,
    settingsStore: SettingsStore,
    settings: com.fitnotesbetter.core.settings.AppSettings,
    onSettingsChange: (com.fitnotesbetter.core.settings.AppSettings) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var destination by remember { mutableStateOf(Destination.Log) }
    var log by remember { mutableStateOf(WorkoutLog(emptyList(), emptyList(), emptyList())) }
    var importStatus by remember { mutableStateOf("Pick a .fitnotes backup to import.") }
    var importSummary by remember { mutableStateOf<Backup?>(null) }
    var chosenExercise by remember { mutableStateOf<Exercise?>(null) }
    var month by remember { mutableStateOf(java.time.YearMonth.now()) }
    var analysisExerciseId by remember { mutableStateOf<Long?>(null) }
    var historyExerciseId by remember { mutableStateOf<Long?>(null) }
    var startRoutineId by remember { mutableStateOf<Long?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { /* The rest timer works in the app either way. */ }
    val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        exportStatus = "Exporting..."
        scope.launch {
            try {
                val snapshot = withContext(Dispatchers.IO) { store.snapshot() }
                val rounded = withContext(Dispatchers.IO) {
                    com.fitnotesbetter.app.data.BackupExporter.export(context, snapshot, settings.weightUnit, uri)
                }
                exportStatus = if (rounded == 0) "Exported." else "Exported. $rounded set(s) had fractional weights rounded to whole numbers."
            } catch (e: Exception) {
                exportStatus = "Export failed: ${e.message}"
            }
        }
    }
    val csvExportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val text = withContext(Dispatchers.IO) { com.fitnotesbetter.core.csv.WorkoutCsv.write(store.snapshot()) }
                withContext(Dispatchers.IO) { writeText(context, uri, text) }
                exportStatus = "Workouts CSV exported."
            } catch (e: Exception) {
                exportStatus = "CSV export failed: ${e.message}"
            }
        }
    }
    var autoBackupFolderName by remember { mutableStateOf(settingsStore.autoBackupFolder()?.let { "chosen folder" }) }
    val autoBackupFolderLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        context.contentResolver.takePersistableUriPermission(uri, flags)
        settingsStore.setAutoBackupFolder(uri.toString())
        com.fitnotesbetter.app.backup.AutoBackupWorker.enable(context)
        autoBackupFolderName = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, uri)?.name ?: "chosen folder"
        exportStatus = "Automatic daily backup is on. A backup is being written now."
    }
    val measurementCsvLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val text = withContext(Dispatchers.IO) { com.fitnotesbetter.core.csv.MeasurementCsv.write(store.snapshot()) }
                withContext(Dispatchers.IO) { writeText(context, uri, text) }
                exportStatus = "Measurements CSV exported."
            } catch (e: Exception) {
                exportStatus = "CSV export failed: ${e.message}"
            }
        }
    }
    val csvImportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Cannot open the file")
                    com.fitnotesbetter.core.csv.WorkoutCsv.read(text)
                }
                if (result.log.sets.isEmpty()) {
                    exportStatus = "No sets imported. ${result.errors.firstOrNull() ?: "The file has no rows."}"
                } else {
                    withContext(Dispatchers.IO) {
                        store.replaceAll(com.fitnotesbetter.core.csv.WorkoutCsv.merge(store.snapshot(), result.log))
                    }
                    log = withContext(Dispatchers.IO) { store.snapshot() }
                    val skipped = if (result.errors.isEmpty()) "" else " ${result.errors.size} row(s) skipped, first: ${result.errors.first()}"
                    exportStatus = "Imported ${result.log.sets.size} set(s).$skipped"
                }
            } catch (e: Exception) {
                exportStatus = "CSV import failed: ${e.message}"
            }
        }
    }
    var suggestedWeight by remember { mutableStateOf<Double?>(null) }
    var restTimer by remember { mutableStateOf<com.fitnotesbetter.core.rest.RestTimer?>(null) }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var selectedDay by remember { mutableStateOf<LocalDate?>(null) }
    var activeWorkout by remember { mutableStateOf<com.fitnotesbetter.core.workout.ActiveWorkout?>(null) }
    // Ids of sets saved to the log while the timer runs, so cancelling the workout can take them out again.
    var workoutSetIds by remember { mutableStateOf(emptySet<Long>()) }
    val timerNow = remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeWorkout) {
        while (activeWorkout?.isFinished == false) { timerNow.value = System.currentTimeMillis(); kotlinx.coroutines.delay(1000) }
    }
    var logDate by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(restTimer) {
        while (restTimer?.isRunning(System.currentTimeMillis()) == true) {
            nowMillis = System.currentTimeMillis()
            kotlinx.coroutines.delay(500)
        }
        nowMillis = System.currentTimeMillis()
    }

    suspend fun reload() {
        log = withContext(Dispatchers.IO) { store.snapshot() }
        activeWorkout = activeWorkout?.syncWith(log)
    }

    // A new workout picks up today's sets that are not ticked yet.
    fun withUnticked(workout: com.fitnotesbetter.core.workout.ActiveWorkout) = workout.carryOver(log, LocalDate.now())

    fun editLog(change: WorkoutStore.() -> Unit) {
        scope.launch {
            withContext(Dispatchers.IO) { store.change() }
            reload()
        }
    }

    LaunchedEffect(Unit) {
        // A fresh install starts with FitNotes' default exercises, so the app is usable without an import.
        withContext(Dispatchers.IO) {
            if (!settingsStore.defaultsSeeded()) {
                if (com.fitnotesbetter.core.catalog.DefaultCatalog.isEmpty(store)) {
                    com.fitnotesbetter.core.catalog.DefaultCatalog.seed(store)
                }
                settingsStore.markDefaultsSeeded()
            }
        }
        reload()
    }

    when (destination) {
        Destination.Import -> {
            val picker = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
            ) { uri: Uri? ->
                if (uri == null) return@rememberLauncherForActivityResult
                importStatus = "Reading backup..."
                scope.launch {
                    try {
                        val backup = withContext(Dispatchers.IO) {
                            BackupImporter.import(context, uri).also { store.replaceAll(it.toWorkoutLog()) }
                        }
                        importSummary = backup
                        importStatus = "Imported."
                        reload()
                    } catch (e: Exception) {
                        importSummary = null
                        importStatus = "Import failed: ${e.message}"
                    }
                }
            }
            Column {
                ImportContent(status = importStatus, summary = importSummary, onPick = { picker.launch(arrayOf("*/*")) })
                OutlinedButton(onClick = { destination = Destination.Log }, modifier = Modifier.padding(24.dp)) {
                    Text("Back to log")
                }
            }
        }

        Destination.Log -> {
            val days = remember(log) { WorkoutAnalysis.workoutsByDate(log) }
            val names = remember(log) { log.exercises.associate { it.id to it.name } }
            val types = remember(log) { log.exercises.associate { it.id to it.type } }
            val colors = remember(log) { exerciseColors(log) }
            val previousDay = remember(days, logDate) { days.firstOrNull { it.first < logDate && it.second.isNotEmpty() } }
            val todayEmpty = days.none { it.first == logDate }
            HomeLogContent(
                days = days,
                exerciseNames = names,
                onAddSet = { destination = Destination.PickExercise },
                onToggleComplete = { setId, complete ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.setComplete(setId, complete) }
                        reload()
                    }
                },
                exerciseTypes = types,
                selectedDate = logDate,
                onDateChange = { logDate = it },
                onOpenCalendar = { destination = Destination.Calendar },
                onDeleteSets = { ids -> editLog { ids.forEach { deleteSet(it) } } },
                categoryColors = colors,
                workoutBannerText = {
                    // Read inside the banner, so only the banner recomposes each second.
                    activeWorkout?.let { w ->
                        if (w.isFinished) "Workout complete: see summary"
                        else "Workout in progress  " + com.fitnotesbetter.core.workout.formatElapsed(w.elapsedMillis(timerNow.value))
                    }
                },
                onWorkoutBanner = { destination = Destination.WorkoutTimer },
                menuItems = listOf(
                    "Workout timer" to { destination = Destination.WorkoutTimer },
                    "Exercises" to { destination = Destination.Exercises },
                    "Routines" to { destination = Destination.Routines },
                    "Analysis" to { destination = Destination.Analysis },
                    "Breakdown" to { destination = Destination.Breakdown },
                    "Strength scores" to { destination = Destination.Strength },
                    "Goals" to { destination = Destination.Goals },
                    "Body weight" to { destination = Destination.BodyWeight },
                    "Measurements" to { destination = Destination.Measurements },
                    "Tools" to { destination = Destination.Calculators },
                    "Barbells and plates" to { destination = Destination.Equipment },
                    "Import backup" to { destination = Destination.Import },
                    "Settings" to { destination = Destination.Settings },
                ),
                onStartNewWorkout = {
                    if (activeWorkout == null && logDate == LocalDate.now()) {
                        activeWorkout = withUnticked(com.fitnotesbetter.core.workout.ActiveWorkout.startFree(System.currentTimeMillis()))
                        workoutSetIds = emptySet()
                    }
                    destination = Destination.PickExercise
                },
                onCopyPrevious = if (todayEmpty && previousDay != null) {
                    {
                        val source = previousDay.second
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                val added = source.map { st ->
                                    store.addSet(st.exerciseId, logDate, st.weight, st.unit, st.reps, st.distance, st.durationSeconds).id
                                }
                                if (activeWorkout?.isFinished == false) workoutSetIds = workoutSetIds + added
                            }
                            reload()
                        }
                    }
                } else null,
            )
        }

        Destination.WorkoutTimer -> {
            WorkoutTimerScreen(
                workout = activeWorkout,
                onWorkoutChange = {
                    val starting = activeWorkout == null
                    if (starting) workoutSetIds = emptySet()
                    activeWorkout = if (starting) it?.let(::withUnticked) else it
                },
                onSetDoneInLog = { id, done -> editLog { setComplete(id, done) } },
                onUpdateSetInLog = { id, reps, weight -> editLog { updateSet(id, weight, reps) } },
                onDeleteSetsFromLog = { ids -> editLog { ids.forEach { deleteSet(it) } } },
                loggedDuringWorkout = log.sets.count { it.id in workoutSetIds },
                onCancelWorkout = {
                    val ids = workoutSetIds
                    // Sets that were there before the workout stay, unticked as they were.
                    val carried = activeWorkout?.exercises.orEmpty().flatMap { ex -> ex.sets.mapNotNull { it.logId } }
                    activeWorkout = null
                    workoutSetIds = emptySet()
                    destination = Destination.Log
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            carried.forEach { store.setComplete(it, false) }
                            ids.forEach { store.deleteSet(it) }
                        }
                        reload()
                    }
                },
                onBack = { destination = Destination.Log },
                history = remember(log) { log.toPriorSets() },
                setHistory = { name -> log.setHistory(name, settings.weightUnit) },
                exercises = log.exercises,
                categories = log.categories,
                unit = settings.weightUnit,
                onFinished = { finished ->
                    // Sets entered on the timer screen only live in memory, so save them to the log here.
                    val date = java.time.Instant.ofEpochMilli(finished.startedAtMillis)
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                    val byName = log.exercises.associateBy { it.name.trim().lowercase() }
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            finished.exercises.forEach { ex ->
                                val id = byName[ex.name.trim().lowercase()]?.id ?: return@forEach
                                // Carried-over sets are in the log already.
                                ex.sets.filter { it.logId == null }.forEach { st ->
                                    val added = store.addSet(id, date, st.weight, st.unit, st.reps)
                                    if (!st.done) store.setComplete(added.id, false)
                                }
                            }
                        }
                        reload()
                    }
                },
                onCreateExercise = { name, categoryId, type ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.addExercise(name, categoryId, type = type) }
                        reload()
                    }
                },
            )
        }

        Destination.Exercises -> {
            ExercisesContent(
                log = log,
                onAdd = { name, categoryId, type, weightUnit ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.addExercise(name, categoryId, type = type, weightUnit = weightUnit) }
                        reload()
                    }
                },
                onUpdate = { id, name, categoryId, type, weightUnit ->
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            store.updateExercise(id, name, categoryId, notes = null, type = type)
                            store.setExerciseWeightUnit(id, weightUnit)
                        }
                        reload()
                    }
                },
                onDelete = { id ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.deleteExercise(id) }
                        reload()
                    }
                },
                onHistory = { id -> historyExerciseId = id; destination = Destination.History },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.Calendar -> {
            val dayColors = remember(log) { calendarDayColors(log) }
            val key = remember(log, month) { calendarKey(log) { java.time.YearMonth.from(it) == month } }
            val dayExercises = remember(log, selectedDay) {
                val exercises = log.exercises.associateBy { it.id }
                val colors = exerciseColors(log)
                log.sets.filter { it.date == selectedDay }.groupBy { it.exerciseId }.map { (id, sets) ->
                    val type = exercises[id]?.type ?: com.fitnotesbetter.core.model.ExerciseType.WEIGHT_AND_REPS
                    CalendarExercise(
                        exercises[id]?.name ?: "Unknown exercise",
                        colors[id] ?: FnColors.Blue,
                        sets.map { com.fitnotesbetter.core.format.SetFormat.describe(it, type) },
                    )
                }
            }
            CalendarContent(
                month = month,
                dayColors = dayColors,
                firstDayOfWeek = settings.firstDayOfWeek,
                selectedDay = selectedDay,
                dayExercises = dayExercises,
                key = key,
                onDayClick = { selectedDay = it },
                onPrevious = { month = month.minusMonths(1) },
                onNext = { month = month.plusMonths(1) },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.History -> {
            val exercise = log.exercises.firstOrNull { it.id == historyExerciseId }
            if (exercise == null) {
                destination = Destination.Exercises
            } else {
                ExerciseHistoryContent(
                    log = log,
                    exercise = exercise,
                    onSaveDetails = { notes, favourite ->
                        scope.launch {
                            withContext(Dispatchers.IO) { store.setExerciseDetails(exercise.id, notes, favourite) }
                            reload()
                        }
                    },
                    onBack = { destination = Destination.Exercises },
                )
            }
        }

        Destination.StartWorkout -> {
            val routine = log.routines.firstOrNull { it.id == startRoutineId }
            if (routine == null) {
                destination = Destination.Routines
            } else {
                StartWorkoutContent(
                    routine = routine,
                    plan = com.fitnotesbetter.core.routine.RoutinePlanner.plan(routine, log),
                    exerciseNames = log.exercises.associate { it.id to it.name },
                    onPick = { p ->
                        chosenExercise = log.exercises.firstOrNull { it.id == p.exerciseId }
                        suggestedWeight = p.suggestedWeight
                        destination = Destination.EnterSet
                    },
                    onBack = { destination = Destination.Routines },
                )
            }
        }

        Destination.Calculators -> {
            val timer = restTimer
            CalculatorsContent(
                restSecondsLeft = timer?.remainingSeconds(nowMillis) ?: settings.restSeconds,
                restRunning = timer?.isRunning(nowMillis) == true,
                onStartRest = { seconds ->
                    restTimer = com.fitnotesbetter.core.rest.RestTimer(seconds).also { it.start(System.currentTimeMillis()) }
                    // The countdown also shows in the notification shade. Without the permission it still runs in the app.
                    if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(
                            context, android.Manifest.permission.POST_NOTIFICATIONS,
                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                    com.fitnotesbetter.app.rest.RestTimerService.start(context, seconds)
                },
                onStopRest = {
                    restTimer?.stop(); restTimer = null
                    com.fitnotesbetter.app.rest.RestTimerService.stop(context)
                },
                onBack = { destination = Destination.Log },
                availablePlates = com.fitnotesbetter.core.equipment.Equipment.enabledPlateWeightsKg(log.plates)
                    .ifEmpty { DefaultPlatesKg },
            )
        }

        Destination.Equipment -> {
            EquipmentContent(
                barbells = log.barbells,
                plates = log.plates,
                unit = settings.weightUnit,
                onAddBarbell = { weight ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.addBarbell(weight, settings.weightUnit) }
                        reload()
                    }
                },
                onDeleteBarbell = { id ->
                    scope.launch { withContext(Dispatchers.IO) { store.deleteBarbell(id) }; reload() }
                },
                onAddPlate = { weight, count ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.addPlate(weight, settings.weightUnit, count) }
                        reload()
                    }
                },
                onSetPlateEnabled = { id, enabled ->
                    scope.launch { withContext(Dispatchers.IO) { store.setPlateEnabled(id, enabled) }; reload() }
                },
                onDeletePlate = { id ->
                    scope.launch { withContext(Dispatchers.IO) { store.deletePlate(id) }; reload() }
                },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.Strength -> {
            StrengthContent(
                scores = com.fitnotesbetter.core.strength.StrengthScores.forExercises(log.sets, log.bodyWeights),
                exerciseNames = log.exercises.associate { it.id to it.name },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.Goals -> {
            GoalsContent(
                goals = log.goals.sortedBy { it.sortOrder },
                exerciseNames = log.exercises.associate { it.id to it.name },
                progress = { com.fitnotesbetter.core.goal.Goals.progress(it, log.sets) },
                unit = settings.weightUnit,
                onAdd = { exerciseId, weight, reps, title ->
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            store.addGoal(exerciseId, weight, reps, settings.weightUnit, title, startDate = null)
                        }
                        reload()
                    }
                },
                onUpdate = { goalId, weight, reps, title ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.updateGoal(goalId, weight, reps, title) }
                        reload()
                    }
                },
                onDelete = { goalId ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.deleteGoal(goalId) }
                        reload()
                    }
                },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.Measurements -> {
            MeasurementsContent(
                log = log,
                onAddType = { name, unit ->
                    scope.launch { withContext(Dispatchers.IO) { store.addMeasurementType(name, unit) }; reload() }
                },
                onAddRecord = { typeId, value ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.addMeasurementRecord(typeId, LocalDate.now(), value) }
                        reload()
                    }
                },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.Breakdown -> {
            BreakdownContent(log = log, today = LocalDate.now(), onBack = { destination = Destination.Log })
        }

        Destination.Analysis -> {
            AnalysisContent(
                log = log,
                selectedExerciseId = analysisExerciseId,
                onSelect = { analysisExerciseId = it },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.Routines -> {
            RoutinesContent(
                log = log,
                onAddRoutine = { name ->
                    scope.launch { withContext(Dispatchers.IO) { store.addRoutine(name) }; reload() }
                },
                onAddSection = { routineId, name ->
                    scope.launch { withContext(Dispatchers.IO) { store.addRoutineSection(routineId, name) }; reload() }
                },
                onAddExercise = { sectionId, exerciseId ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.addRoutineExercise(sectionId, exerciseId, targetSets = 3, targetReps = 8) }
                        reload()
                    }
                },
                onStart = { routineId ->
                    startRoutineId = routineId
                    destination = Destination.StartWorkout
                },
                onDelete = { routineId ->
                    scope.launch { withContext(Dispatchers.IO) { store.deleteRoutine(routineId) }; reload() }
                },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.Settings -> {
            SettingsContent(
                settings = settings,
                exportStatus = exportStatus,
                onExport = { exportLauncher.launch("FitNotes_Better_${LocalDate.now()}.fitnotes") },
                onExportWorkoutCsv = { csvExportLauncher.launch("FitNotes_Better_workouts_${LocalDate.now()}.csv") },
                onImportWorkoutCsv = { csvImportLauncher.launch(arrayOf("text/*")) },
                onExportMeasurementsCsv = { measurementCsvLauncher.launch("FitNotes_Better_measurements_${LocalDate.now()}.csv") },
                autoBackupFolder = autoBackupFolderName,
                onChooseAutoBackupFolder = { autoBackupFolderLauncher.launch(null) },
                onTurnOffAutoBackup = {
                    settingsStore.setAutoBackupFolder(null)
                    com.fitnotesbetter.app.backup.AutoBackupWorker.disable(context)
                    autoBackupFolderName = null
                    exportStatus = "Automatic backup is off."
                },
                onChange = { updated ->
                    onSettingsChange(updated)
                    settingsStore.save(updated)
                },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.BodyWeight -> {
            BodyWeightContent(
                entries = log.bodyWeights,
                onAdd = { weight, fat ->
                    scope.launch {
                        withContext(Dispatchers.IO) { store.addBodyWeight(LocalDate.now(), weight, fat, null) }
                        reload()
                    }
                },
                onBack = { destination = Destination.Log },
            )
        }

        Destination.PickExercise -> {
            ExercisePickerContent(
                exercises = log.exercises,
                categories = log.categories,
                log = log,
                onCreate = { name, categoryId, type ->
                    scope.launch {
                        val created = withContext(Dispatchers.IO) { store.addExercise(name, categoryId, type = type) }
                        reload()
                        chosenExercise = created; suggestedWeight = null; destination = Destination.EnterSet
                    }
                },
                onPick = { chosenExercise = it; suggestedWeight = null; destination = Destination.EnterSet },
                onCancel = { destination = Destination.Log },
            )
        }

        Destination.EnterSet -> {
            val exercise = chosenExercise
            if (exercise == null) {
                destination = Destination.Log
            } else {
                SetEntryContent(
                    exerciseName = exercise.name,
                    unit = exercise.weightUnit ?: settings.weightUnit,
                    type = exercise.type,
                    initialWeight = suggestedWeight?.let { com.fitnotesbetter.core.analysis.WorkoutAnalysis.formatWeight(it) } ?: "",
                    previousSet = log.sets.filter { it.exerciseId == exercise.id && exercise.type.usesWeight && exercise.type.usesReps }
                        .maxWithOrNull(compareBy<com.fitnotesbetter.core.model.LoggedSet> { it.date }.thenBy { it.id })
                        ?.let { last ->
                            val w = com.fitnotesbetter.core.equipment.Equipment.convert(last.weight, last.unit, exercise.weightUnit ?: settings.weightUnit)
                            com.fitnotesbetter.core.analysis.WorkoutAnalysis.formatWeight(w) to last.reps.toString()
                        },
                    onSave = { valid ->
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                val added = store.addSet(
                                    exercise.id, logDate, valid.weight, exercise.weightUnit ?: settings.weightUnit, valid.reps,
                                    valid.distance, valid.durationSeconds,
                                )
                                if (activeWorkout?.isFinished == false) workoutSetIds = workoutSetIds + added.id
                            }
                            reload()
                        }
                    },
                    loggedSets = log.sets.filter { it.exerciseId == exercise.id && it.date == logDate }.sortedBy { it.id }
                        .map { com.fitnotesbetter.core.format.SetFormat.describe(it, exercise.type) },
                    loggedSetIds = log.sets.filter { it.exerciseId == exercise.id && it.date == logDate }.sortedBy { it.id }.map { it.id },
                    onDeleteSet = { id ->
                        scope.launch {
                            withContext(Dispatchers.IO) { store.deleteSet(id) }
                            reload()
                        }
                    },
                    onCancel = { destination = Destination.Log },
                )
            }
        }
    }
}

/**
 * Lists exercises to pick from before entering a set, grouped by category with live search. When the search text
 * matches no exercise by name, a "Create" row lets the user add it (choosing category and type) and log it at once.
 */
@Composable
fun ExercisePickerContent(
    exercises: List<Exercise>,
    onPick: (Exercise) -> Unit,
    onCancel: () -> Unit,
    categories: List<com.fitnotesbetter.core.model.Category> = emptyList(),
    log: com.fitnotesbetter.core.model.WorkoutLog? = null,
    onCreate: ((name: String, categoryId: Long, type: com.fitnotesbetter.core.model.ExerciseType) -> Unit)? = null,
    initialQuery: String = "",
    initialCreateOpen: Boolean = false,
) {
    var query by remember { mutableStateOf(initialQuery) }
    var creating by remember { mutableStateOf(initialCreateOpen) }
    val grouped = remember(exercises, categories, query) {
        exercises.filter { it.name.contains(query.trim(), ignoreCase = true) }
            .groupBy { it.categoryId }
            .mapValues { (_, list) -> list.sortedBy { it.name.lowercase() } }
    }
    val catIndex = remember(categories) { categories.withIndex().associate { it.value.id to it.index } }
    val colors = remember(log) { log?.let { exerciseColors(it) } ?: emptyMap() }
    val trimmed = query.trim()
    val canCreate = onCreate != null && log != null && categories.isNotEmpty() && trimmed.isNotEmpty() &&
        exercises.none { it.name.equals(trimmed, ignoreCase = true) }
    Column(Modifier.fillMaxSize()) {
        FnTopBar(title = "Choose exercise", onBack = onCancel)
        androidx.compose.material3.OutlinedTextField(
            value = query, onValueChange = { query = it }, singleLine = true, label = { Text("Search or add exercise") },
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
        LazyColumn(Modifier.fillMaxSize()) {
            if (canCreate) {
                item(key = "create") {
                    FnListRow(
                        "Create \"$trimmed\"", subtitle = "Add as a new exercise and log it now",
                        dotColor = FnColors.Green, onClick = { creating = true },
                        trailing = { Text("+", color = FnColors.Green, fontSize = 26.sp, fontWeight = FontWeight.Bold) },
                    )
                }
            }
            if (grouped.isEmpty() && !canCreate) item(key = "none") { Text("No exercises found.", modifier = Modifier.padding(16.dp)) }
            grouped.forEach { (cid, list) ->
                item(key = "c$cid") { FnSectionHeader(categories.firstOrNull { it.id == cid }?.name ?: "Other") }
                items(list, key = { it.id }) { e ->
                    FnListRow(e.name, dotColor = colors[e.id] ?: categoryColor(catIndex[cid] ?: 0), onClick = { onPick(e) })
                }
            }
        }
    }
    if (creating && canCreate && log != null && onCreate != null) {
        var categoryId by remember { mutableStateOf(categories.first().id) }
        var type by remember { mutableStateOf(com.fitnotesbetter.core.model.ExerciseType.WEIGHT_AND_REPS) }
        var unit by remember { mutableStateOf<WeightUnit?>(null) }
        var error by remember { mutableStateOf<String?>(null) }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { creating = false },
            title = { Text("New exercise") },
            text = {
                ExerciseForm(log, trimmed, { }, error, categoryId, { categoryId = it }, type, { type = it }, unit, { unit = it }, nameEditable = false)
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    error = com.fitnotesbetter.core.catalog.ExerciseCatalog.validateNewExerciseName(trimmed, categoryId, log)
                    if (error == null) { creating = false; onCreate(trimmed, categoryId, type) }
                }) { Text("ADD AND LOG", color = FnColors.Blue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { creating = false }) { Text("CANCEL", color = FnColors.Blue) } },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

/** Writes [text] as UTF-8 to a document the user picked. */
private fun writeText(context: android.content.Context, uri: Uri, text: String) {
    context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray(Charsets.UTF_8)) }
        ?: error("Cannot open the file")
}
