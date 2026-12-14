package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.goal.Goal
import com.fitnotesbetter.core.goal.GoalProgress

/** Goals with their progress. [progress] is computed by the caller from the logged sets. */
@Composable
fun GoalsContent(
    goals: List<Goal>,
    exerciseNames: Map<Long, String>,
    progress: (Goal) -> GoalProgress,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text("Goals")
        }
        if (goals.isEmpty()) {
            Text("No goals yet. Goals imported from a backup appear here.")
        }
        goals.forEach { goal ->
            val name = goal.title ?: exerciseNames[goal.exerciseId] ?: "Unknown exercise"
            val target = "${WorkoutAnalysis.formatWeight(goal.weight)} ${goal.unit.symbol} x ${goal.reps}"
            val status = when (val p = progress(goal)) {
                is GoalProgress.Achieved -> "Reached on ${p.date}"
                is GoalProgress.InProgress -> "${(p.fraction * 100).toInt()}% of target"
            }
            Column {
                Text(name)
                Text("$target. $status")
            }
        }
    }
}
