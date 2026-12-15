package com.fitnotesbetter.app.ui

import com.fitnotesbetter.core.workout.toPriorSets
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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
    var timerNow by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeWorkout) {
        while (activeWorkout?.isFinished == false) { timerNow = System.currentTimeMillis(); kotlinx.coroutines.delay(1000) }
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
            val days = WorkoutAnalysis.workoutsByDate(log)
            val names = log.exercises.associate { it.id to it.name }
            val drawerState = androidx.compose.material3.rememberDrawerState(androidx.compose.material3.DrawerValue.Closed)
            val categoryIndex = log.categories.withIndex().associate { it.value.id to it.index }
            val colors = log.exercises.associate { it.id to categoryColor(categoryIndex[it.categoryId] ?: 0) }
            val go: (Destination) -> Unit = { d -> scope.launch { drawerState.close() }; destination = d }
            androidx.compose.material3.ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    androidx.compose.material3.ModalDrawerSheet {
                        Column(Modifier.fillMaxWidth().background(FnColors.Blue).padding(20.dp)) {
                            Text("FitNotes Better", color = androidx.compose.ui.graphics.Color.White, fontSize = 22.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
                            Text("Workout log", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                        }
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            listOf(
                                "Workout" to Destination.Log, "Workout timer" to Destination.WorkoutTimer, "Calendar" to Destination.Calendar, "Exercises" to Destination.Exercises,
                                "Routines" to Destination.Routines, "Analysis" to Destination.Analysis, "Breakdown" to Destination.Breakdown,
                                "Strength scores" to Destination.Strength, "Goals" to Destination.Goals, "Body weight" to Destination.BodyWeight,
                                "Measurements" to Destination.Measurements, "Tools" to Destination.Calculators, "Barbells and plates" to Destination.Equipment,
                                "Import backup" to Destination.Import, "Settings" to Destination.Settings,
                            ).forEach { (label, d) ->
                                androidx.compose.material3.NavigationDrawerItem(
                                    label = { Text(label) }, selected = d == Destination.Log, onClick = { go(d) },
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                )
                            }
                        }
                    }
                },
            ) {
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
                    exerciseTypes = log.exercises.associate { it.id to it.type },
                    selectedDate = logDate,
                    onDateChange = { logDate = it },
                    onMenu = { scope.launch { drawerState.open() } },
                    onOpenCalendar = { destination = Destination.Calendar },
                    categoryColors = colors,
                    workoutBanner = activeWorkout.let { w ->
                        when {
                            w == null -> "Start workout"
                            w.isFinished -> "Workout complete: see summary"
                            else -> "Workout in progress  " + com.fitnotesbetter.core.workout.formatElapsed(w.elapsedMillis(timerNow))
                        }
                    },
                    onWorkoutBanner = { destination = Destination.WorkoutTimer },
                )
            }
        }

        Destination.WorkoutTimer -> {
            WorkoutTimerScreen(
                workout = activeWorkout,
                onWorkoutChange = { activeWorkout = it },
                onBack = { destination = Destination.Log },
                history = remember(log) { log.toPriorSets() },
                exercises = log.exercises,
                categories = log.categories,
                unit = settings.weightUnit,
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
            CalendarContent(
                month = month,
                workoutDates = log.sets.map { it.date }.toSet(),
                firstDayOfWeek = settings.firstDayOfWeek,
                selectedDay = selectedDay,
                daySummary = selectedDay?.let { day ->
                    val names = log.exercises.associate { it.id to it.name }
                    log.sets.filter { it.date == day }.groupBy { it.exerciseId }.map { (id, sets) ->
                        "${names[id] ?: "Unknown"}: " + sets.joinToString(", ") { "${WorkoutAnalysis.formatWeight(it.weight)} ${it.unit.symbol} x ${it.reps}" }
                    }
                } ?: emptyList(),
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
                                store.addSet(
                                    exercise.id, LocalDate.now(), valid.weight, exercise.weightUnit ?: settings.weightUnit, valid.reps,
                                    valid.distance, valid.durationSeconds,
                                )
                            }
                            reload()
                            destination = Destination.Log
                        }
                    },
                    onCancel = { destination = Destination.Log },
                )
            }
        }
    }
}

/** Lists exercises to pick from before entering a set, grouped by category with live search. */
@Composable
fun ExercisePickerContent(exercises: List<Exercise>, onPick: (Exercise) -> Unit, onCancel: () -> Unit, categories: List<com.fitnotesbetter.core.model.Category> = emptyList()) {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        FnTopBar(title = "Choose exercise", onBack = onCancel)
        androidx.compose.material3.OutlinedTextField(
            value = query, onValueChange = { query = it }, singleLine = true, label = { Text("Search exercises") },
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
        val shown = exercises.filter { it.name.contains(query, ignoreCase = true) }
        if (shown.isEmpty()) Text("No exercises found.", modifier = Modifier.padding(16.dp))
        val catIndex = categories.withIndex().associate { it.value.id to it.index }
        LazyColumn {
            shown.groupBy { it.categoryId }.forEach { (cid, list) ->
                item(key = "c$cid") { FnSectionHeader(categories.firstOrNull { it.id == cid }?.name ?: "Other") }
                items(list.sortedBy { it.name }, key = { it.id }) { e ->
                    FnListRow(e.name, dotColor = categoryColor(catIndex[cid] ?: 0), onClick = { onPick(e) })
                }
            }
        }
    }
}

/** Writes [text] as UTF-8 to a document the user picked. */
private fun writeText(context: android.content.Context, uri: Uri, text: String) {
    context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray(Charsets.UTF_8)) }
        ?: error("Cannot open the file")
}
