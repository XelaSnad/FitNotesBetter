package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.model.WorkoutLog
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. */
class ExercisePickerSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val categories = listOf(Category(1, "Chest", 0, 0), Category(2, "Legs", 0, 1), Category(3, "Back", 0, 2))
    private val exercises = listOf(
        Exercise(1, "Bench Press", 1, null, false, ExerciseType.WEIGHT_AND_REPS, null),
        Exercise(2, "Incline Dumbbell Press", 1, null, false, ExerciseType.WEIGHT_AND_REPS, null),
        Exercise(3, "Squat", 2, null, false, ExerciseType.WEIGHT_AND_REPS, null),
    )
    private val log = WorkoutLog(categories, exercises, emptyList())

    @Test
    fun pickerWithCreateRow() {
        paparazzi.snapshot {
            FitNotesTheme(darkTheme = true) {
                ExercisePickerContent(exercises, onPick = {}, onCancel = {}, categories = categories, log = log, onCreate = { _, _, _ -> }, initialQuery = "Pushup")
            }
        }
    }

    @Test
    fun createDialog() {
        paparazzi.snapshot {
            FitNotesTheme(darkTheme = true) {
                ExercisePickerContent(exercises, onPick = {}, onCancel = {}, categories = categories, log = log, onCreate = { _, _, _ -> }, initialQuery = "Pushup", initialCreateOpen = true)
            }
        }
    }

    @Test
    fun pickerNoCreateRowWhenNameExists() {
        paparazzi.snapshot {
            FitNotesTheme {
                ExercisePickerContent(exercises, onPick = {}, onCancel = {}, categories = categories, log = log, onCreate = { _, _, _ -> }, initialQuery = "squat")
            }
        }
    }
}
