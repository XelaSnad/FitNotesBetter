package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.workout.ActiveWorkout
import com.fitnotesbetter.core.workout.PersonalBests
import com.fitnotesbetter.core.workout.PriorSet
import org.junit.Rule
import org.junit.Test

/** Renders the finished-workout page: summary with and without the personal best pop-up. Synthetic data only. */
class WorkoutSummarySnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val history = listOf(
        PriorSet("Close-grip bench press", 55.0, 8),
        PriorSet("Squat", 110.0, 5),
    )

    private val finished = ActiveWorkout.startFree(0L)
        .addSet("Squat", 5, 100.0, WeightUnit.KG)
        .addSet("Close-grip bench press", 8, 60.0, WeightUnit.KG)
        .addSet("Close-grip bench press", 8, 60.0, WeightUnit.KG)
        .addSet("Close-grip bench press", 6, 65.0, WeightUnit.KG)
        .finish(52 * 60_000L)

    private val bests = PersonalBests.detect(finished, history)

    @Test
    fun summaryWithPersonalBestsListed() {
        paparazzi.snapshot { FitNotesTheme { content(showPopup = false) } }
    }

    @Test
    fun personalBestPopup() {
        paparazzi.snapshot { FitNotesTheme { content(showPopup = true) } }
    }

    @Test
    fun summaryInPounds() {
        paparazzi.snapshot { FitNotesTheme { content(showPopup = false, unit = WeightUnit.LB) } }
    }

    @androidx.compose.runtime.Composable
    private fun content(showPopup: Boolean, unit: WeightUnit = WeightUnit.KG) {
        WorkoutTimerContent(
            workout = finished, nowMillis = 999_000L, error = null,
            onStartFree = {}, onAddSet = { _, _, _ -> }, onFinish = {}, onDone = {},
            personalBests = bests, showPersonalBests = showPopup, onDismissPersonalBests = {}, unit = unit,
        )
    }
}
