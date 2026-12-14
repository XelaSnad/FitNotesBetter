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
class AnalysisSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val log = WorkoutLog(
        categories = listOf(Category(1, "Chest", 0, 0)),
        exercises = listOf(Exercise(1, "Bench Press", 1, null, false)),
        sets = listOf(
            LoggedSet(1, 1, LocalDate.of(2026, 10, 1), 70.0, WeightUnit.KG, 8, true, false),
            LoggedSet(2, 1, LocalDate.of(2026, 11, 1), 75.0, WeightUnit.KG, 6, true, false),
            LoggedSet(3, 1, LocalDate.of(2026, 12, 1), 80.0, WeightUnit.KG, 5, true, false),
        ),
    )

    @Test
    fun analysisForSelectedExercise() {
        paparazzi.snapshot { FitNotesTheme { AnalysisContent(log, selectedExerciseId = 1, onSelect = {}, onBack = {}) } }
    }
}
