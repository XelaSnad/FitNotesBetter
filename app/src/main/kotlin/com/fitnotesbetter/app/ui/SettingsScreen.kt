package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.settings.AppSettings
import java.time.DayOfWeek

/** Settings screen: weight unit and first day of the week. Stateless; changes go through [onChange]. */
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
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        Text("Weight unit", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WeightUnit.entries.forEach { unit ->
                val label = unit.symbol
                if (unit == settings.weightUnit) {
                    Button(onClick = {}) { Text(label) }
                } else {
                    OutlinedButton(onClick = { onChange(settings.copy(weightUnit = unit)) }) { Text(label) }
                }
            }
        }

        Text("First day of the week", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY).forEach { day ->
                val label = if (day == DayOfWeek.MONDAY) "Monday" else "Sunday"
                if (day == settings.firstDayOfWeek) {
                    Button(onClick = {}) { Text(label) }
                } else {
                    OutlinedButton(onClick = { onChange(settings.copy(firstDayOfWeek = day)) }) { Text(label) }
                }
            }
        }

        Text("Theme", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(com.fitnotesbetter.core.settings.AppTheme.SYSTEM to "System",
                com.fitnotesbetter.core.settings.AppTheme.LIGHT to "Light",
                com.fitnotesbetter.core.settings.AppTheme.DARK to "Dark").forEach { (theme, label) ->
                if (theme == settings.theme) {
                    Button(onClick = {}) { Text(label) }
                } else {
                    OutlinedButton(onClick = { onChange(settings.copy(theme = theme)) }) { Text(label) }
                }
            }
        }

        Text("Default rest timer", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(60, 90, 120, 180).forEach { seconds ->
                if (seconds == settings.restSeconds) {
                    Button(onClick = {}) { Text("${seconds}s") }
                } else {
                    OutlinedButton(onClick = { onChange(settings.copy(restSeconds = seconds)) }) { Text("${seconds}s") }
                }
            }
        }

        Text("Data", style = MaterialTheme.typography.titleMedium)
        Button(onClick = onExport) { Text("Export .fitnotes backup") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onExportWorkoutCsv) { Text("Export workouts CSV") }
            OutlinedButton(onClick = onImportWorkoutCsv) { Text("Import workouts CSV") }
        }
        OutlinedButton(onClick = onExportMeasurementsCsv) { Text("Export measurements CSV") }

        Text("Automatic backup", style = MaterialTheme.typography.titleMedium)
        Text(
            if (autoBackupFolder == null) "Off. Choose a folder to save a backup there once a day."
            else "Daily backup to $autoBackupFolder",
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onChooseAutoBackupFolder) { Text(if (autoBackupFolder == null) "Choose folder" else "Change folder") }
            if (autoBackupFolder != null) {
                OutlinedButton(onClick = onTurnOffAutoBackup) { Text("Turn off") }
            }
        }
        exportStatus?.let { Text(it) }

        OutlinedButton(onClick = onBack) { Text("Back to log") }
    }
}
