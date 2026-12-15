package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WorkoutLog
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.model.ExerciseType
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class ExercisesSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val log = WorkoutLog(
        categories = listOf(Category(1, "Chest", 0, 0), Category(2, "Legs", 0, 1)),
        exercises = listOf(
            Exercise(1, "Bench Press", 1, null, true),
            Exercise(2, "Incline Dumbbell Press", 1, null, false),
            Exercise(3, "Squat", 2, null, false),
        ),
        sets = emptyList(),
    )

    @Test
    fun exercisesGroupedByCategory() {
        paparazzi.snapshot { FitNotesTheme { ExercisesContent(log, onAdd = { _, _, _, _ -> }, onBack = {}) } }
    }

    @Test
    fun exercisesFilteredBySearch() {
        paparazzi.snapshot { FitNotesTheme { ExercisesContent(log, onAdd = { _, _, _, _ -> }, onBack = {}, initialQuery = "press") } }
    }

    @Test
    fun exerciseFormInDialog() {
        paparazzi.snapshot {
            FitNotesTheme {
                androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(24.dp)) {
                    ExerciseForm(log, "Bench", {}, "Name already exists", 1, {}, ExerciseType.WEIGHT_AND_REPS, {}, null, {})
                }
            }
        }
    }
}
