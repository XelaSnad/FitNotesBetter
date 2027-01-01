package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class HomeLogSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    private val names = mapOf(1L to "Bench Press", 2L to "Squat")
    private val days = listOf(
        LocalDate.of(2026, 8, 8) to listOf(
            LoggedSet(1, 1, LocalDate.of(2026, 8, 8), 80.0, WeightUnit.KG, 8, true, false),
            LoggedSet(2, 1, LocalDate.of(2026, 8, 8), 82.5, WeightUnit.KG, 6, true, false),
            LoggedSet(3, 2, LocalDate.of(2026, 8, 8), 100.0, WeightUnit.KG, 5, true, true),
        ),
        LocalDate.of(2026, 8, 5) to listOf(
            LoggedSet(4, 1, LocalDate.of(2026, 8, 5), 75.0, WeightUnit.KG, 10, true, false),
        ),
    )

    @Test
    fun homeLogWithSets() {
        paparazzi.snapshot { FitNotesTheme { HomeLogContent(days, names, onAddSet = {}) } }
    }

    @Test
    fun homeLogSingleDay() {
        paparazzi.snapshot {
            FitNotesTheme { HomeLogContent(days, names, onAddSet = {}, selectedDate = LocalDate.of(2026, 8, 8)) }
        }
    }

    @Test
    fun homeLogStartWorkoutBanner() {
        paparazzi.snapshot {
            FitNotesTheme { HomeLogContent(days, names, onAddSet = {}, selectedDate = LocalDate.of(2026, 8, 8), workoutBanner = "Start workout") }
        }
    }

    @Test
    fun homeLogEmptyDayDark() {
        paparazzi.snapshot {
            FitNotesTheme(darkTheme = true) {
                HomeLogContent(emptyList(), names, onAddSet = {}, selectedDate = LocalDate.now(), onCopyPrevious = {})
            }
        }
    }

    @Test
    fun homeLogSingleDayDark() {
        paparazzi.snapshot {
            FitNotesTheme(darkTheme = true) {
                HomeLogContent(days, names, onAddSet = {}, selectedDate = LocalDate.of(2026, 8, 8))
            }
        }
    }

    @Test
    fun homeLogSearch() {
        paparazzi.snapshot { FitNotesTheme { HomeLogContent(days, names, onAddSet = {}, initialQuery = "bench") } }
    }

    @Test
    fun homeLogEmpty() {
        paparazzi.snapshot { FitNotesTheme { HomeLogContent(emptyList(), names, onAddSet = {}) } }
    }

    @Test
    fun homeLogSelectingExercise() {
        paparazzi.snapshot {
            FitNotesTheme {
                HomeLogContent(days, names, onAddSet = {}, selectedDate = LocalDate.of(2026, 8, 8), onDeleteSets = {}, initialSelected = setOf(1L, 2L))
            }
        }
    }

    @Test
    fun setEntryInitial() {
        paparazzi.snapshot {
            FitNotesTheme {
                SetEntryContent(
                    exerciseName = "Bench Press", initialWeight = "", initialReps = "0",
                    unit = WeightUnit.KG, onSave = {}, onCancel = {},
                )
            }
        }
    }
}
