package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.routine.PlannedExercise
import com.fitnotesbetter.core.routine.Routine
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class StartWorkoutSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun startWorkoutFromRoutine() {
        val routine = Routine(1, "Push Day", null, emptyList())
        val plan = listOf(
            PlannedExercise("Main", 1, 3, 8, 80.0),
            PlannedExercise("Main", 2, 3, 10, null),
        )
        paparazzi.snapshot {
            FitNotesTheme {
                StartWorkoutContent(routine, plan, mapOf(1L to "Bench Press", 2L to "Dips"), onPick = {}, onBack = {})
            }
        }
    }
}
