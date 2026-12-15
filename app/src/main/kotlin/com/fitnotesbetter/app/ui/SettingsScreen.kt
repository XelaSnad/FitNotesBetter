package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.settings.AppSettings
import com.fitnotesbetter.core.settings.AppTheme
import java.time.DayOfWeek

/** Preferences-style settings list. Stateless; changes go through [onChange]. */
@Composable
fun SettingsContent(
    settings: AppSettings,
    onChange: (AppSettings) -> Unit,
    onExport: () -> Unit = {},
    onExportWorkoutCsv: () -> Unit = {},
    onImportWorkoutCsv: () -> Unit = {},
    onExportMeasurementsCsv: () -> Unit = {},
    /** Name of the folder the automatic backup writes to, or null when it is off. */
    autoBackupFolder: String? = null,
    onChooseAutoBackupFolder: () -> Unit = {},
    onTurnOffAutoBackup: () -> Unit = {},
    exportStatus: String? = null,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        FnTopBar("Settings", onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            FnSectionHeader("General")
            ChoiceRow(
                "Weight unit", "Used for every weight you log",
                WeightUnit.entries.map { it.symbol to (it == settings.weightUnit) },
            ) { i -> onChange(settings.copy(weightUnit = WeightUnit.entries[i])) }
            val days = listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY)
            ChoiceRow(
                "First day of the week", "Where the calendar week starts",
                days.map { (if (it == DayOfWeek.MONDAY) "Mon" else "Sun") to (it == settings.firstDayOfWeek) },
            ) { i -> onChange(settings.copy(firstDayOfWeek = days[i])) }
            val themes = listOf(AppTheme.SYSTEM to "System", AppTheme.LIGHT to "Light", AppTheme.DARK to "Dark")
            ChoiceRow(
                "Theme", "Follow the device or force light or dark",
                themes.map { it.second to (it.first == settings.theme) },
            ) { i -> onChange(settings.copy(theme = themes[i].first)) }
            val rests = listOf(60, 90, 120, 180)
            ChoiceRow(
                "Default rest timer", "Starts after you log a set",
                rests.map { "${it}s" to (it == settings.restSeconds) },
            ) { i -> onChange(settings.copy(restSeconds = rests[i])) }

            FnSectionHeader("Backup")
            SwitchRow(
                "Automatic backup",
                if (autoBackupFolder == null) "Off. Save a backup to a folder once a day"
                else "Daily backup to $autoBackupFolder",
                checked = autoBackupFolder != null,
            ) { if (it) onChooseAutoBackupFolder() else onTurnOffAutoBackup() }
            if (autoBackupFolder != null) {
                FnListRow("Change backup folder", subtitle = "Currently $autoBackupFolder", onClick = onChooseAutoBackupFolder)
            }
            FnListRow("Export backup", subtitle = "Save everything as a .fitnotes file", onClick = onExport)

            FnSectionHeader("Data")
            FnListRow("Export workouts CSV", subtitle = "One row per logged set", onClick = onExportWorkoutCsv)
            FnListRow("Import workouts CSV", subtitle = "Add sets from a CSV file", onClick = onImportWorkoutCsv)
            FnListRow("Export measurements CSV", subtitle = "Body weight and measurements", onClick = onExportMeasurementsCsv)
            exportStatus?.let {
                Text(it, fontSize = 13.sp, color = FnColors.Blue, modifier = Modifier.padding(16.dp))
            }
            Column(Modifier.height(24.dp)) {}
        }
    }
}

/** Preference row with a title, a one-line summary, and a flat segmented choice underneath. */
@Composable
private fun ChoiceRow(title: String, summary: String, options: List<Pair<String, Boolean>>, onSelect: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(title, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(summary, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEachIndexed { i, (label, selected) ->
                    val shape = RoundedCornerShape(3.dp)
                    Text(
                        label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clip(shape)
                            .background(if (selected) FnColors.Blue else Color.Transparent)
                            .border(1.dp, if (selected) FnColors.Blue else MaterialTheme.colorScheme.outline, shape)
                            .clickable { onSelect(i) }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.5.dp)
    }
}

@Composable
private fun SwitchRow(title: String, summary: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    FnListRow(title, subtitle = summary, onClick = { onToggle(!checked) }) {
        Switch(
            checked = checked, onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedTrackColor = FnColors.Blue, checkedThumbColor = Color.White),
        )
    }
}
