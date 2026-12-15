package com.fitnotesbetter.app.settings

import android.content.Context
import com.fitnotesbetter.core.settings.AppSettings

/** Stores [AppSettings] in SharedPreferences. Small, synchronous reads and writes. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("fitnotes_better_settings", Context.MODE_PRIVATE)

    fun load(): AppSettings = AppSettings.from(
        unit = prefs.getString("weight_unit", null),
        firstDay = prefs.getString("first_day_of_week", null),
        theme = prefs.getString("theme", null),
        restSeconds = if (prefs.contains("rest_seconds")) prefs.getInt("rest_seconds", AppSettings.DEFAULT_REST_SECONDS) else null,
    )

    /** The folder the automatic backup writes to, as a content URI string, or null when it is off. */
    fun autoBackupFolder(): String? = prefs.getString("auto_backup_folder", null)

    fun setAutoBackupFolder(uri: String?) {
        prefs.edit().putString("auto_backup_folder", uri).apply()
    }

    /** True once the default categories and exercises were added (or skipped because data existed). */
    fun defaultsSeeded(): Boolean = prefs.getBoolean("defaults_seeded", false)

    fun markDefaultsSeeded() {
        prefs.edit().putBoolean("defaults_seeded", true).apply()
    }

    fun save(settings: AppSettings) {
        prefs.edit()
            .putString("weight_unit", settings.weightUnit.symbol)
            .putString("first_day_of_week", settings.firstDayOfWeek.name)
            .putString("theme", settings.theme.name)
            .putInt("rest_seconds", settings.restSeconds)
            .apply()
    }
}
