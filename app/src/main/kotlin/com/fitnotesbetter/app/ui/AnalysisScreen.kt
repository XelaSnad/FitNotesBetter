package com.fitnotesbetter.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.progress.Progress
import com.fitnotesbetter.core.progress.SeriesPoint

/** Progress graph and rep-max grid for one exercise. Stateless: the caller holds the selection. */
@Composable
fun AnalysisContent(log: WorkoutLog, selectedExerciseId: Long?, onSelect: (Long) -> Unit, onBack: () -> Unit) {
    val selected = log.exercises.firstOrNull { it.id == selectedExerciseId }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Analysis", style = MaterialTheme.typography.headlineSmall) }
        if (log.exercises.isEmpty()) {
            item { Text("No exercises yet.") }
        }
        items(log.exercises) { exercise: Exercise ->
            OutlinedButton(onClick = { onSelect(exercise.id) }) {
                Text(if (exercise.id == selected?.id) "[${exercise.name}]" else exercise.name)
            }
        }
        if (selected != null) {
            val series = Progress.estimatedOneRmByDate(log.sets, selected.id)
            item { Text("Estimated 1RM: ${selected.name}", style = MaterialTheme.typography.titleMedium) }
            item { LineChart(series) }
            val grid = Progress.repMaxGrid(log.sets, selected.id, listOf(1, 3, 5, 8, 10, 12))
            item { Text("Rep max", style = MaterialTheme.typography.titleMedium) }
            if (grid.isEmpty()) item { Text("No sets logged for this exercise.") }
            items(grid.entries.toList()) { (reps, weight) ->
                Text("$reps rep${if (reps == 1) "" else "s"}: ${WorkoutAnalysis.formatWeight(weight)} kg")
            }
        }
        item { OutlinedButton(onClick = onBack) { Text("Back to log") } }
    }
}

/** Simple line chart of values by date. Draws nothing useful with fewer than two points. */
@Composable
fun LineChart(points: List<SeriesPoint>, color: Color = Color(0xFF6750A4)) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(Modifier.fillMaxWidth().height(160.dp)) {
            if (points.size < 2) return@Canvas
            val minV = points.minOf { it.value }
            val maxV = points.maxOf { it.value }
            val range = (maxV - minV).takeIf { it > 0 } ?: 1.0
            val first = points.first().date.toEpochDay()
            val span = (points.last().date.toEpochDay() - first).takeIf { it > 0 } ?: 1L
            val coords = points.map { p ->
                val x = size.width * ((p.date.toEpochDay() - first).toFloat() / span)
                val y = size.height * (1f - ((p.value - minV) / range).toFloat())
                Offset(x, y)
            }
            coords.zipWithNext().forEach { (a, b) ->
                drawLine(color, a, b, strokeWidth = 4f)
            }
            coords.forEach { drawCircle(color, radius = 6f, center = it) }
        }
        if (points.isNotEmpty()) {
            Text("${points.first().date} to ${points.last().date}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
