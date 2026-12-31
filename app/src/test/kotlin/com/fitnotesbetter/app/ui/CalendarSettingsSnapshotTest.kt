package com.fitnotesbetter.app.ui

import androidx.compose.ui.graphics.Color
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

    // The default catalogue's colours for these body parts.
    private val chest = Color(0xFFC0392B)
    private val back = Color(0xFF2980B9)
    private val legs = Color(0xFF54B2B6)

    @Test
    fun calendarMonth() {
        val workouts = mapOf(
            LocalDate.of(2026, 12, 3) to chest, LocalDate.of(2026, 12, 8) to back,
            LocalDate.of(2026, 12, 14) to legs, LocalDate.of(2026, 12, 15) to chest,
        )
        paparazzi.snapshot {
            FitNotesTheme {
                CalendarContent(
                    month = YearMonth.of(2026, 12),
                    dayColors = workouts,
                    key = listOf("Chest" to chest, "Back" to back, "Legs" to legs),
                    firstDayOfWeek = DayOfWeek.MONDAY,
                    onPrevious = {}, onNext = {}, onBack = {},
                    today = LocalDate.of(2026, 12, 15),
                )
            }
        }
    }

    @Test
    fun calendarSelectedDay() {
        val workouts = mapOf(
            LocalDate.of(2026, 12, 3) to chest, LocalDate.of(2026, 12, 8) to back,
            LocalDate.of(2026, 12, 14) to legs, LocalDate.of(2026, 12, 15) to chest,
        )
        paparazzi.snapshot {
            FitNotesTheme {
                CalendarContent(
                    month = YearMonth.of(2026, 12),
                    dayColors = workouts,
                    key = listOf("Chest" to chest, "Back" to back, "Legs" to legs),
                    firstDayOfWeek = DayOfWeek.MONDAY,
                    onPrevious = {}, onNext = {}, onBack = {},
                    selectedDay = LocalDate.of(2026, 12, 8),
                    dayExercises = listOf(
                        CalendarExercise("Deadlift", back, listOf("140 kg x 5", "140 kg x 5", "150 kg x 3")),
                        CalendarExercise("Bench Press", chest, listOf("80 kg x 8", "80 kg x 8")),
                    ),
                    today = LocalDate.of(2026, 12, 15),
                )
            }
        }
    }

    @Test
    fun calendarSelectedDayDark() {
        paparazzi.snapshot {
            FitNotesTheme(darkTheme = true) {
                CalendarContent(
                    month = YearMonth.of(2026, 12),
                    dayColors = mapOf(LocalDate.of(2026, 12, 3) to chest, LocalDate.of(2026, 12, 8) to back, LocalDate.of(2026, 12, 14) to legs),
                    key = listOf("Chest" to chest, "Back" to back, "Legs" to legs),
                    firstDayOfWeek = DayOfWeek.MONDAY,
                    onPrevious = {}, onNext = {}, onBack = {},
                    selectedDay = LocalDate.of(2026, 12, 8),
                    dayExercises = listOf(CalendarExercise("Deadlift", back, listOf("140 kg x 5", "150 kg x 3"))),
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
