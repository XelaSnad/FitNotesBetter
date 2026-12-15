package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.strength.StrengthScore
import java.util.Locale

/** Strength scores per exercise. Scores come from [com.fitnotesbetter.core.strength.StrengthScores]. */
@Composable
fun StrengthContent(
    scores: List<StrengthScore>,
    exerciseNames: Map<Long, String>,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FnTopBar("Strength", onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            FnSectionHeader("Estimated 1RM")
            if (scores.isEmpty()) FnListRow("No sets logged yet.")
            scores.forEachIndexed { i, score ->
                val name = exerciseNames[score.exerciseId] ?: "Unknown exercise"
                val ratio = score.bodyWeightRatio?.let { String.format(Locale.US, "%.2fx body weight", it) }
                    ?: "Add a body weight entry for a ratio"
                FnListRow(
                    name, subtitle = ratio, dotColor = categoryColor(i),
                    trailing = {
                        Text(
                            String.format(Locale.US, "%.1f kg", score.bestOneRmKg),
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue,
                        )
                    },
                )
            }
        }
    }
}
