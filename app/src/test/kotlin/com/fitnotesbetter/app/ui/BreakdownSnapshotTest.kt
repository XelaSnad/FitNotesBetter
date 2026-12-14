package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class BreakdownSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val log = WorkoutLog(
        categories = listOf(Category(1, "Chest", 0, 0), Category(2, "Legs", 0, 1), Category(3, "Back", 0, 2)),
        exercises = listOf(Exercise(1, "Bench", 1, null, false), Exercise(2, "Squat", 2, null, false)),
        sets = listOf(
            LoggedSet(1, 1, LocalDate.of(2026, 12, 10), 80.0, WeightUnit.KG, 8, true, false),
            LoggedSet(2, 2, LocalDate.of(2026, 12, 12), 100.0, WeightUnit.KG, 5, true, false),
        ),
    )

    @Test
    fun breakdownLast30Days() {
        paparazzi.snapshot { FitNotesTheme { BreakdownContent(log, LocalDate.of(2026, 12, 14), onBack = {}) } }
    }
}
