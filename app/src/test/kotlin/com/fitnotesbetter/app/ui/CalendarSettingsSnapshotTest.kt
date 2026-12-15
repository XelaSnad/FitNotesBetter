package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.settings.AppSettings
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Rule
import org.junit.Test

/** Synthetic data only. Baselines are recorded with: gradle -PincludeApp :app:recordPaparazziDebug */
class CalendarSettingsSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun calendarMonth() {
        val workouts = setOf(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 14))
        paparazzi.snapshot {
            FitNotesTheme {
                CalendarContent(
                    month = YearMonth.of(2026, 12),
                    workoutDates = workouts,
                    firstDayOfWeek = DayOfWeek.MONDAY,
                    onPrevious = {}, onNext = {}, onBack = {},
                    today = LocalDate.of(2026, 12, 15),
                )
            }
        }
    }

    @Test
    fun calendarSelectedDay() {
        val workouts = setOf(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 14))
        paparazzi.snapshot {
            FitNotesTheme {
                CalendarContent(
                    month = YearMonth.of(2026, 12),
                    workoutDates = workouts,
                    firstDayOfWeek = DayOfWeek.MONDAY,
                    onPrevious = {}, onNext = {}, onBack = {},
                    selectedDay = LocalDate.of(2026, 12, 8),
                    daySummary = listOf("Bench Press: 80 kg x 8, 80 kg x 8", "Dips: 10 reps x 3"),
                    today = LocalDate.of(2026, 12, 15),
                )
            }
        }
    }

    @Test
    fun settings() {
        paparazzi.snapshot { FitNotesTheme { SettingsContent(AppSettings(), onChange = {}, onBack = {}) } }
    }
}
