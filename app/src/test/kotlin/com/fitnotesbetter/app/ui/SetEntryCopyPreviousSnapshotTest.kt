package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.WeightUnit
import org.junit.Rule
import org.junit.Test

class SetEntryCopyPreviousSnapshotTest {
    @get:Rule val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun setEntryWithPreviousSet() {
        paparazzi.snapshot {
            FitNotesTheme {
                SetEntryContent(
                    exerciseName = "Bench press",
                    unit = WeightUnit.KG,
                    previousSet = "82.5" to "5",
                    onSave = {},
                    onCancel = {},
                )
            }
        }
    }
}
