package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.Backup
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/** Renders the import screen to PNG on the JVM, with synthetic data only. Run: gradle -PincludeApp :app:recordPaparazziDebug */
class ImportScreenSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val sample = Backup(
        weightUnit = WeightUnit.KG,
        categories = listOf(Category(1, "Chest", 0, 0), Category(2, "Legs", 0, 1)),
        exercises = listOf(Exercise(1, "Bench Press", 1, null, true), Exercise(2, "Squat", 2, null, false)),
        sets = listOf(
            LoggedSet(1, 1, LocalDate.of(2026, 8, 5), 80.0, WeightUnit.KG, 8, true, false),
            LoggedSet(2, 2, LocalDate.of(2026, 8, 5), 100.0, WeightUnit.KG, 5, true, true),
        ),
        bodyWeights = emptyList(),
        workoutComments = emptyList(),
        skippedTables = mapOf("Barbell" to 2, "Plate" to 23),
    )

    @Test
    fun emptyState() {
        paparazzi.snapshot { FitNotesTheme { ImportContent(status = "Pick a .fitnotes backup to import.", summary = null, onPick = {}) } }
    }

    @Test
    fun importedState() {
        paparazzi.snapshot { FitNotesTheme { ImportContent(status = "Imported.", summary = sample, onPick = {}) } }
    }
}
