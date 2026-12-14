package com.fitnotesbetter.core.settings

import com.fitnotesbetter.core.model.WeightUnit
import java.time.DayOfWeek
import kotlin.test.Test
import kotlin.test.assertEquals

class AppSettingsTest {
    @Test
    fun readsStoredValuesAndFallsBackToDefaults() {
        assertEquals(AppSettings(WeightUnit.LB, DayOfWeek.SUNDAY), AppSettings.from("lb", "SUNDAY"))
        assertEquals(AppSettings(), AppSettings.from(null, null))
        assertEquals(AppSettings(), AppSettings.from("stone", "FUNDAY"))
    }

    @Test
    fun readsThemeAndRestSeconds() {
        val s = AppSettings.from("kg", "MONDAY", theme = "DARK", restSeconds = 120)
        assertEquals(AppTheme.DARK, s.theme)
        assertEquals(120, s.restSeconds)
        assertEquals(AppSettings.DEFAULT_REST_SECONDS, AppSettings.from(null, null, restSeconds = 0).restSeconds)
        assertEquals(AppTheme.SYSTEM, AppSettings.from(null, null, theme = "PURPLE").theme)
    }

    @Test
    fun themeFollowsTheSystemOnlyWhenAsked() {
        assertEquals(true, AppTheme.SYSTEM.isDark(systemIsDark = true))
        assertEquals(false, AppTheme.LIGHT.isDark(systemIsDark = true))
        assertEquals(true, AppTheme.DARK.isDark(systemIsDark = false))
    }
}
