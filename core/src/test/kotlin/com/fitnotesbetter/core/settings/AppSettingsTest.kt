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
}
