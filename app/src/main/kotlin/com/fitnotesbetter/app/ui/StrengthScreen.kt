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
import com.fitnotesbetter.core.strength.StrengthScore
import java.util.Locale

/** Strength scores per exercise. Scores come from [com.fitnotesbetter.core.strength.StrengthScores]. */
@Composable
fun StrengthContent(
    scores: List<StrengthScore>,
    exerciseNames: Map<Long, String>,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text("Strength")
        }
        if (scores.isEmpty()) {
            Text("No sets logged yet.")
        }
        scores.forEach { score ->
            val name = exerciseNames[score.exerciseId] ?: "Unknown exercise"
            val oneRm = String.format(Locale.US, "%.1f kg estimated 1RM", score.bestOneRmKg)
            val ratio = score.bodyWeightRatio?.let { String.format(Locale.US, "%.2fx body weight", it) }
                ?: "Add a body weight entry for a ratio"
            Column {
                Text(name)
                Text("$oneRm, $ratio")
            }
        }
    }
}
