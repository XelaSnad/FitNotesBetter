package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        .mapIndexed { i, c -> Triple(c.name, volumes[c.id] ?: 0.0, i) }
        .sortedByDescending { it.second }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FnTopBar("Breakdown", subtitle = "Volume by category", onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                FnTabChips(listOf(7, 30, 365).map { it to "${it}d" }, windowDays, { windowDays = it })
            }
            FnSectionHeader("Volume share")
            if (total <= 0.0) FnListRow("No sets in the last $windowDays days.")
            rows.forEach { (name, volume, idx) ->
                val share = if (total > 0) volume / total else 0.0
                val color = categoryColor(idx)
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                    FnListRow(
                        name, dotColor = color,
                        trailing = {
                            Text(
                                "${WorkoutAnalysis.formatWeight(volume)} kg  ${(share * 100).toInt()}%",
                                fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                    Box(Modifier.fillMaxWidth().height(4.dp).background(Color0)) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(share.toFloat().coerceIn(0f, 1f)).background(color))
                    }
                }
            }
            val graphCategory = log.categories.firstOrNull { it.id == graphCategoryId }
            if (graphCategory != null) {
                FnSectionHeader("Weekly volume: ${graphCategory.name}")
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(bottom = 12.dp)) {
                    FnTabChips(log.categories.map { it.id to it.name }, graphCategory.id, { graphCategoryId = it })
                    val idx = log.categories.indexOf(graphCategory)
                    LineChart(
                        Progress.weeklyVolumeForCategory(log, graphCategory.id, today, weeks = 8),
                        Modifier.padding(horizontal = 12.dp, vertical = 8.dp), categoryColor(idx),
                    )
                }
            }
        }
    }
}

private val Color0 = androidx.compose.ui.graphics.Color(0xFFEEEEEE)
