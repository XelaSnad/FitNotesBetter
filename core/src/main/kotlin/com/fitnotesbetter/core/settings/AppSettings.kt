package com.fitnotesbetter.core.settings

import com.fitnotesbetter.core.model.WeightUnit
import java.time.DayOfWeek

/** User preferences. Persisted by the app, which keeps this class free of Android types. */
data class AppSettings(
    val weightUnit: WeightUnit = WeightUnit.KG,
    val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
) {
    /** Parses stored values. Unknown or missing values fall back to the defaults. */
    companion object {
        fun from(unit: String?, firstDay: String?): AppSettings = AppSettings(
            weightUnit = unit?.let { WeightUnit.fromSymbol(it) } ?: WeightUnit.KG,
            firstDayOfWeek = runCatching { DayOfWeek.valueOf(firstDay ?: "") }.getOrDefault(DayOfWeek.MONDAY),
        )
    }
}
