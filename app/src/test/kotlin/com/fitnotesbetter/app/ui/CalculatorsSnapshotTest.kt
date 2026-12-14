package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/** Synthetic values only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class CalculatorsSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun calculatorsWithRestRunning() {
        paparazzi.snapshot {
            FitNotesTheme { CalculatorsContent(restSecondsLeft = 42, restRunning = true, onStartRest = {}, onStopRest = {}, onBack = {}) }
        }
    }
}
