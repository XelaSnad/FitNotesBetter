package com.fitnotesbetter.core.settings

import com.fitnotesbetter.core.model.WeightUnit
import java.time.DayOfWeek

/** Light, dark, or follow the system. */
enum class AppTheme {
    SYSTEM, LIGHT, DARK;

    /** Whether to use the dark colour scheme, given whether the system is dark. */
    fun isDark(systemIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemIsDark
        LIGHT -> false
        DARK -> true
    }
}

/** User preferences. Persisted by the app, which keeps this class free of Android types. */
data class AppSettings(
    val weightUnit: WeightUnit = WeightUnit.KG,
    val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val theme: AppTheme = AppTheme.SYSTEM,
    /** Default rest period in seconds, between 1 and 1800. */
    val restSeconds: Int = DEFAULT_REST_SECONDS,
) {
    companion object {
        const val DEFAULT_REST_SECONDS = 90
        const val MIN_REST_SECONDS = 1
        const val MAX_REST_SECONDS = 1800

        /** Parses stored values. Unknown or missing values fall back to the defaults. */
        fun from(
            unit: String?,
            firstDay: String?,
            theme: String? = null,
            restSeconds: Int? = null,
        ): AppSettings = AppSettings(
            weightUnit = unit?.let { WeightUnit.fromSymbol(it) } ?: WeightUnit.KG,
            firstDayOfWeek = runCatching { DayOfWeek.valueOf(firstDay ?: "") }.getOrDefault(DayOfWeek.MONDAY),
            theme = runCatching { AppTheme.valueOf(theme ?: "") }.getOrDefault(AppTheme.SYSTEM),
            restSeconds = restSeconds?.takeIf { it in MIN_REST_SECONDS..MAX_REST_SECONDS } ?: DEFAULT_REST_SECONDS,
        )
    }
}
