package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.goal.Goal
import com.fitnotesbetter.core.goal.GoalProgress
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

class GoalsSnapshotTest {
    @get:Rule val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun goalsWithProgress() {
        val goals = listOf(
            Goal(1, 1, 0, 100.0, 5, WeightUnit.KG, title = null),
            Goal(2, 2, 0, 60.0, 8, WeightUnit.KG, title = "Pull-up push"),
        )
        paparazzi.snapshot {
            FitNotesTheme {
                GoalsContent(
                    goals = goals,
                    exerciseNames = mapOf(1L to "Bench press", 2L to "Row"),
                    progress = { if (it.id == 1L) GoalProgress.Achieved(LocalDate.of(2026, 11, 1)) else GoalProgress.InProgress(0.6) },
                    onBack = {},
                )
            }
        }
    }
}
