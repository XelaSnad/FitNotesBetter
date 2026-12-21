package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.model.WeightUnit
import org.junit.Rule
import org.junit.Test

class SetEntryTypesSnapshotTest {
    @get:Rule val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun timeOnlyEntry() {
        paparazzi.snapshot {
            FitNotesTheme {
                SetEntryContent(exerciseName = "Plank", unit = WeightUnit.KG, type = ExerciseType.TIME, onSave = {}, onCancel = {})
            }
        }
    }

    @Test
    fun distanceAndTimeEntry() {
        paparazzi.snapshot {
            FitNotesTheme {
                SetEntryContent(exerciseName = "Cycling", unit = WeightUnit.KG, type = ExerciseType.DISTANCE_AND_TIME, onSave = {}, onCancel = {})
            }
        }
    }

    @Test
    fun weightAndTimeWithLoggedSets() {
        paparazzi.snapshot {
            FitNotesTheme(darkTheme = true) {
                SetEntryContent(
                    exerciseName = "Bar hang", unit = WeightUnit.KG, type = ExerciseType.WEIGHT_AND_TIME,
                    loggedSets = listOf("0 kg x 0:45", "10 kg x 0:30"), loggedSetIds = listOf(1L, 2L), onDeleteSet = {}, onSave = {}, onCancel = {},
                )
            }
        }
    }

    @Test
    fun weightAndDistanceEntry() {
        paparazzi.snapshot {
            FitNotesTheme { SetEntryContent(exerciseName = "Walking lunges", unit = WeightUnit.KG, type = ExerciseType.WEIGHT_AND_DISTANCE, onSave = {}, onCancel = {}) }
        }
    }
}
