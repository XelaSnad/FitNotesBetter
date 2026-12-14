package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class ExerciseHistorySnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val exercise = Exercise(1, "Bench Press", 1, "Pause on chest", true)
    private val log = WorkoutLog(
        categories = listOf(Category(1, "Chest", 0, 0)),
        exercises = listOf(exercise),
        sets = listOf(
            LoggedSet(1, 1, LocalDate.of(2026, 11, 1), 75.0, WeightUnit.KG, 8, true, false),
            LoggedSet(2, 1, LocalDate.of(2026, 12, 1), 80.0, WeightUnit.KG, 5, true, false),
        ),
    )

    @Test
    fun historyWithPersonalRecordMarked() {
        paparazzi.snapshot { FitNotesTheme { ExerciseHistoryContent(log, exercise, onSaveDetails = { _, _ -> }, onBack = {}) } }
    }
}
