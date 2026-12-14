package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.measure.MeasurementRecord
import com.fitnotesbetter.core.measure.MeasurementType
import com.fitnotesbetter.core.measure.MeasurementUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class MeasurementsSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val log = WorkoutLog(
        categories = emptyList(),
        exercises = emptyList(),
        sets = emptyList(),
        measurementTypes = listOf(MeasurementType(1, "Waist", MeasurementUnit.CM), MeasurementType(2, "Neck", MeasurementUnit.CM)),
        measurementRecords = listOf(
            MeasurementRecord(1, 1, LocalDate.of(2026, 11, 1), 86.0),
            MeasurementRecord(2, 1, LocalDate.of(2026, 12, 1), 84.5),
        ),
    )

    @Test
    fun measurementsWithLatestReadings() {
        paparazzi.snapshot { FitNotesTheme { MeasurementsContent(log, onAddType = { _, _ -> }, onAddRecord = { _, _ -> }, onBack = {}) } }
    }
}
