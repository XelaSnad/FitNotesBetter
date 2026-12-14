package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.workout.ActiveWorkout
import org.junit.Rule
import org.junit.Test

/** Renders the workout timer in each state on the JVM, with synthetic data only. Run: gradle -PincludeApp :app:recordPaparazziDebug */
class WorkoutTimerSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val start = 0L

    private val running = ActiveWorkout.startFree(start)
        .addSet("Squat", 5, 100.0, WeightUnit.KG)
        .addSet("Close-grip bench press", 8, 60.0, WeightUnit.KG)
        .addSet("Close-grip bench press", 8, 60.0, WeightUnit.KG)
        .addSet("Close-grip bench press", 6, 65.0, WeightUnit.KG)

    private val finished = running.finish(52 * 60_000L)

    @Test
    fun idle() {
        paparazzi.snapshot {
            FitNotesTheme {
                WorkoutTimerContent(
                    workout = null, nowMillis = start, error = null,
                    onStartFree = {}, onAddSet = { _, _, _ -> }, onFinish = {}, onDone = {},
                )
            }
        }
    }

    @Test
    fun running() {
        paparazzi.snapshot {
            FitNotesTheme {
                WorkoutTimerContent(
                    workout = running, nowMillis = 65_000L, error = null,
                    onStartFree = {}, onAddSet = { _, _, _ -> }, onFinish = {}, onDone = {},
                )
            }
        }
    }

    @Test
    fun finished() {
        paparazzi.snapshot {
            FitNotesTheme {
                WorkoutTimerContent(
                    workout = finished, nowMillis = 999_000L, error = null,
                    onStartFree = {}, onAddSet = { _, _, _ -> }, onFinish = {}, onDone = {},
                )
            }
        }
    }
}
