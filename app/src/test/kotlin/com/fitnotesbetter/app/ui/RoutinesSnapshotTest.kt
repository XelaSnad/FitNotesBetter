package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.routine.Routine
import com.fitnotesbetter.core.routine.RoutineExercise
import com.fitnotesbetter.core.routine.RoutineSection
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class RoutinesSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val log = WorkoutLog(
        categories = listOf(Category(1, "Chest", 0, 0)),
        exercises = listOf(Exercise(1, "Bench Press", 1, null, false), Exercise(2, "Dips", 1, null, false)),
        sets = listOf(LoggedSet(1, 1, LocalDate.of(2026, 12, 10), 80.0, WeightUnit.KG, 8, true, false)),
        routines = listOf(
            Routine(
                1, "Push", null,
                listOf(RoutineSection(1, "Main", listOf(RoutineExercise(1, 1, 3, 8), RoutineExercise(2, 2, 3, 10)))),
            ),
        ),
    )

    @Test
    fun routinesCollapsed() {
        paparazzi.snapshot {
            FitNotesTheme {
                RoutinesContent(
                    log = log,
                    onAddRoutine = {}, onAddSection = { _, _ -> }, onAddExercise = { _, _ -> },
                    onDelete = {}, onBack = {},
                )
            }
        }
    }
}
