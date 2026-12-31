package com.fitnotesbetter.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.progress.GraphSeries
import com.fitnotesbetter.core.progress.GraphType
import com.fitnotesbetter.core.progress.Progress
import com.fitnotesbetter.core.progress.SeriesPoint
import com.fitnotesbetter.core.progress.TimePeriod

/** Progress graph and rep-max grid for one exercise. Stateless: the caller holds the selection. */
@Composable
fun AnalysisContent(log: WorkoutLog, selectedExerciseId: Long?, onSelect: (Long) -> Unit, onBack: () -> Unit) {
    val mostLogged = remember(log) {
        log.sets.groupingBy { it.exerciseId }.eachCount().maxByOrNull { it.value }?.key
    }
    val selected = log.exercises.firstOrNull { it.id == (selectedExerciseId ?: mostLogged) } ?: log.exercises.firstOrNull()
    var graphType by remember { mutableStateOf(GraphType.ESTIMATED_1RM) }
    var timePeriod by remember { mutableStateOf(TimePeriod.ALL) }
    var choosing by remember { mutableStateOf(false) }
    // Computed once per selection, not on every recomposition of the list.
    val series = remember(log.sets, selected?.id, graphType, timePeriod) {
        selected?.let { GraphSeries.build(log.sets, it.id, graphType, timePeriod, java.time.LocalDate.now()) } ?: emptyList()
    }
    val grid = remember(log.sets, selected?.id) {
        selected?.let { Progress.repMaxGrid(log.sets, it.id, listOf(1, 3, 5, 8, 10, 12)) } ?: emptyMap()
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FnTopBar("Analysis", subtitle = selected?.name, onBack = onBack)
        LazyColumn(Modifier.fillMaxSize()) {
            item { FnSectionHeader("Exercise") }
            if (log.exercises.isEmpty()) {
                item { FnListRow("No exercises yet.") }
            }
            if (selected != null) {
                item(key = "chooser") {
                    FnListRow(
                        selected.name, subtitle = if (choosing) "Tap an exercise below" else "Tap to change exercise",
                        dotColor = log.categories.firstOrNull { it.id == selected.categoryId }?.let { categoryDotColor(log, it) } ?: FnColors.Blue,
                        onClick = { choosing = !choosing },
                        trailing = { Text(if (choosing) "CLOSE" else "CHANGE", color = FnColors.Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    )
                }
            }
            (if (choosing) log.exercises else emptyList()).forEach { exercise: Exercise ->
                item(key = "ex${exercise.id}") {
                    val cat = log.categories.firstOrNull { it.id == exercise.categoryId }
                    val isSel = exercise.id == selected?.id
                    FnListRow(
                        exercise.name,
                        dotColor = cat?.let { categoryDotColor(log, it) } ?: FnColors.Blue,
                        onClick = { onSelect(exercise.id); choosing = false },
                        trailing = { if (isSel) Text("SELECTED", color = FnColors.Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    )
                }
            }
            if (selected != null) {
                
                item { FnSectionHeader("Progress") }
                item {
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(bottom = 12.dp)) {
                        FnTabChips(GraphType.entries.map { it to it.label }, graphType, { graphType = it })
                        FnTabChips(TimePeriod.entries.map { it to it.label }, timePeriod, { timePeriod = it })
                        Text(
                            "${graphType.label}: ${selected.name} (kg)",
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                        LineChart(series, Modifier.padding(horizontal = 12.dp))
                    }
                }
                
                item { FnSectionHeader("Rep max") }
                if (grid.isEmpty()) item { FnListRow("No sets logged for this exercise.") }
                grid.entries.toList().forEach { (reps, weight) ->
                    item(key = "rm$reps") {
                        FnListRow(
                            "$reps rep${if (reps == 1) "" else "s"}",
                            trailing = { Text("${WorkoutAnalysis.formatWeight(weight)} kg", fontWeight = FontWeight.Bold, color = FnColors.Blue) },
                        )
                    }
                }
            }
        }
    }
}

/** Flat tab-like chip row: the selected option has a solid blue underline and blue text. */
@Composable
internal fun <T> FnTabChips(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
        options.forEach { (value, label) ->
            val isSel = value == selected
            Column(
                Modifier.clickable { onSelect(value) }.padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    label.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    color = if (isSel) FnColors.Blue else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
                )
                Box(Modifier.height(3.dp).fillMaxWidth().background(if (isSel) FnColors.Blue else Color.Transparent))
            }
        }
    }
}

/** Line chart of values by date with light gridlines and axis labels. Draws only a hint with fewer than two points. */
@Composable
fun LineChart(points: List<SeriesPoint>, modifier: Modifier = Modifier, color: Color = FnColors.Blue) {
    val measurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 10.sp, color = Color(0xFF888888))
    val grid = MaterialTheme.colorScheme.outline
    val surface = MaterialTheme.colorScheme.surface
    Canvas(modifier.fillMaxWidth().height(180.dp)) {
        if (points.size < 2) {
            val t = measurer.measure("Not enough data yet", labelStyle.copy(fontSize = 13.sp))
            drawText(t, topLeft = Offset((size.width - t.size.width) / 2f, (size.height - t.size.height) / 2f))
            return@Canvas
        }
        val minRaw = points.minOf { it.value }
        val maxRaw = points.maxOf { it.value }
        val pad = ((maxRaw - minRaw) * 0.1).takeIf { it > 0 } ?: 1.0
        val minV = if (minRaw >= 0) maxOf(0.0, minRaw - pad) else minRaw - pad
        val maxV = maxRaw + pad
        val range = maxV - minV
        val left = 44.dp.toPx()
        val right = 12.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = 22.dp.toPx()
        val w = size.width - left - right
        val h = size.height - top - bottom
        val ticks = 4
        for (i in 0..ticks) {
            val y = top + h * i / ticks
            drawLine(grid, Offset(left, y), Offset(size.width - right, y), strokeWidth = 1f)
            val v = maxV - range * i / ticks
            val t = measurer.measure(WorkoutAnalysis.formatWeight(Math.round(v * 10) / 10.0), labelStyle)
            drawText(t, topLeft = Offset(left - 6.dp.toPx() - t.size.width, y - t.size.height / 2f))
        }
        val first = points.first().date.toEpochDay()
        val span = (points.last().date.toEpochDay() - first).takeIf { it > 0 } ?: 1L
        val coords = points.map { p ->
            Offset(
                left + w * ((p.date.toEpochDay() - first).toFloat() / span),
                top + h * (1f - ((p.value - minV) / range).toFloat()),
            )
        }
        val path = Path().apply { coords.forEachIndexed { i, o -> if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) } }
        drawPath(path, color, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
        coords.forEach {
            drawCircle(color, radius = 4.dp.toPx(), center = it)
            drawCircle(surface, radius = 2.dp.toPx(), center = it)
        }
        val a = measurer.measure(friendlyDate(points.first().date), labelStyle)
        val b = measurer.measure(friendlyDate(points.last().date), labelStyle)
        val ly = size.height - bottom + 5.dp.toPx()
        drawText(a, topLeft = Offset(left, ly))
        drawText(b, topLeft = Offset(size.width - right - b.size.width, ly))
    }
}
