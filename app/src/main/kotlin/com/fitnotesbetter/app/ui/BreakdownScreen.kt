package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.progress.Progress
import java.time.LocalDate

/**
 * Volume (weight x reps) per category over the last N days, as a share of the total.
 * The caller supplies [today] so the screen is deterministic in tests.
 */
@Composable
fun BreakdownContent(log: WorkoutLog, today: LocalDate, onBack: () -> Unit) {
    var windowDays by remember { mutableStateOf(30) }
    var graphCategoryId by remember { mutableStateOf(log.categories.firstOrNull()?.id) }
    val from = today.minusDays(windowDays.toLong() - 1)
    val volumes = WorkoutAnalysis.volumeByCategory(log, from, today)
    val total = volumes.values.sum()
    val rows = log.categories
        .map { it.name to (volumes[it.id] ?: 0.0) }
        .sortedByDescending { it.second }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Breakdown by category", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 30, 365).forEach { days ->
                OutlinedButton(onClick = { windowDays = days }) {
                    Text(if (days == windowDays) "[${days}d]" else "${days}d")
                }
            }
        }
        if (total <= 0.0) {
            Text("No sets in the last $windowDays days.")
        }
        rows.forEach { (name, volume) ->
            val share = if (total > 0) volume / total else 0.0
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$name: ${WorkoutAnalysis.formatWeight(volume)} kg total (${(share * 100).toInt()}%)")
                LinearProgressIndicator(progress = { share.toFloat() }, modifier = Modifier.fillMaxWidth())
            }
        }
        val graphCategory = log.categories.firstOrNull { it.id == graphCategoryId }
        if (graphCategory != null) {
            Text("Weekly volume: ${graphCategory.name}", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                log.categories.forEach { c ->
                    OutlinedButton(onClick = { graphCategoryId = c.id }) {
                        Text(if (c.id == graphCategory.id) "[${c.name}]" else c.name)
                    }
                }
            }
            LineChart(Progress.weeklyVolumeForCategory(log, graphCategory.id, today, weeks = 8))
        }
        OutlinedButton(onClick = onBack) { Text("Back to log") }
    }
}
