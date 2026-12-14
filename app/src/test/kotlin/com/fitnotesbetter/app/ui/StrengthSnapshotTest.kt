package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.strength.StrengthScore
import org.junit.Rule
import org.junit.Test

class StrengthSnapshotTest {
    @get:Rule val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun strengthScores() {
        paparazzi.snapshot {
            FitNotesTheme {
                StrengthContent(
                    scores = listOf(StrengthScore(1, 93.3, 1.17), StrengthScore(2, 60.0, null)),
                    exerciseNames = mapOf(1L to "Bench press", 2L to "Row"),
                    onBack = {},
                )
            }
        }
    }
}
