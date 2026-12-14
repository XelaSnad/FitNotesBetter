package com.fitnotesbetter.app.settings

import android.content.Context
import com.fitnotesbetter.core.settings.AppSettings

/** Stores [AppSettings] in SharedPreferences. Small, synchronous reads and writes. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("fitnotes_better_settings", Context.MODE_PRIVATE)

    fun load(): AppSettings = AppSettings.from(
        unit = prefs.getString("weight_unit", null),
        firstDay = prefs.getString("first_day_of_week", null),
    )

    fun save(settings: AppSettings) {
        prefs.edit()
            .putString("weight_unit", settings.weightUnit.symbol)
            .putString("first_day_of_week", settings.firstDayOfWeek.name)
            .apply()
    }
}
