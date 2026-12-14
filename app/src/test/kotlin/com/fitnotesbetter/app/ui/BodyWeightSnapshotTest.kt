package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.BodyWeightEntry
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class BodyWeightSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun bodyWeightHistory() {
        val entries = listOf(
            BodyWeightEntry(1, LocalDate.of(2026, 8, 1), 82.0, 0.0, null),
            BodyWeightEntry(2, LocalDate.of(2026, 8, 8), 81.4, 14.5, null),
        )
        paparazzi.snapshot { FitNotesTheme { BodyWeightContent(entries, onAdd = { _, _ -> }, onBack = {}) } }
    }
}
