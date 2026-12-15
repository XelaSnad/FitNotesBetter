package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.routine.PlannedExercise
import com.fitnotesbetter.core.routine.Routine

/**
 * Today's workout from a routine: each planned exercise with its target and suggested weight.
 * Tapping one opens set entry for that exercise, with the suggested weight filled in.
 */
@Composable
fun StartWorkoutContent(
    routine: Routine,
    plan: List<PlannedExercise>,
    exerciseNames: Map<Long, String>,
    onPick: (PlannedExercise) -> Unit,
    onBack: () -> Unit,
) {
    val sections = plan.map { it.sectionName }.distinct()
    Column(Modifier.fillMaxSize()) {
        FnTopBar(title = routine.name, subtitle = "Start workout", onBack = onBack)
        LazyColumn(Modifier.fillMaxSize()) {
            if (plan.isEmpty()) {
                item {
                    Text(
                        "This routine has no exercises yet.",
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp,
                    )
                }
            }
            sections.forEachIndexed { si, section ->
                item(key = "h$si") { FnSectionHeader(section) }
                val rows = plan.filter { it.sectionName == section }
                run {
                    items(rows.size) { i ->
                        val p = rows[i]
                        FnListRow(
                            title = exerciseNames[p.exerciseId] ?: "Unknown exercise",
                            subtitle = "${p.targetSets} x ${p.targetReps}",
                            dotColor = categoryColor(si),
                            onClick = { onPick(p) },
                            trailing = {
                                p.suggestedWeight?.let {
                                    Text(
                                        "${WorkoutAnalysis.formatWeight(it)} kg",
                                        color = FnColors.Blue, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
