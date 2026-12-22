package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.workout.ActiveWorkout
import org.junit.Rule
import org.junit.Test

/** Renders the timer's exercise selection: the form with an exercise chosen, and the picker opened from it. */
class WorkoutExercisePickerSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val categories = listOf(Category(1, "Chest", 0, 0), Category(2, "Legs", 0, 1), Category(3, "Back", 0, 2))
    private val exercises = listOf(
        Exercise(1, "Close-grip bench press", 1, null, false),
        Exercise(2, "Flat barbell bench press", 1, null, true),
        Exercise(3, "Squat", 2, null, false),
        Exercise(4, "Deadlift", 3, null, false),
    )

    private val running = ActiveWorkout.startFree(0L)
        .addSet("Close-grip bench press", 8, 60.0, WeightUnit.KG)

    @Test
    fun exerciseChosen() {
        paparazzi.snapshot { FitNotesTheme { content(picking = false) } }
    }

    @Test
    fun pickerOpen() {
        paparazzi.snapshot { FitNotesTheme { content(picking = true) } }
    }

    @Test
    fun cancelConfirmation() {
        paparazzi.snapshot { FitNotesTheme { content(picking = false, cancelling = true) } }
    }

    @androidx.compose.runtime.Composable
    private fun content(picking: Boolean, cancelling: Boolean = false) {
        WorkoutTimerContent(
            workout = running, nowMillis = 125_000L, error = null,
            onStartFree = {}, onAddSet = { _, _, _ -> }, onFinish = {}, onDone = {},
            exercises = exercises, categories = categories,
            initialExercise = "Close-grip bench press", initialPicking = picking,
            loggedDuringWorkout = 2, initialConfirmingCancel = cancelling,
        )
    }
}
