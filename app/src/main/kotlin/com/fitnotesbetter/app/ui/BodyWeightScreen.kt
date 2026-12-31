package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.progress.SeriesPoint
import com.fitnotesbetter.core.weight.BodyWeightInput

/** Body weight history, newest first, with an add form. Stateless apart from the form fields. */
@Composable
fun BodyWeightContent(entries: List<BodyWeightEntry>, onAdd: (weight: Double, bodyFat: Double) -> Unit, onBack: () -> Unit) {
    var weightText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val sorted = entries.sortedByDescending { it.date }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FnTopBar("Body weight", onBack = onBack)
        LazyColumn(Modifier.fillMaxSize()) {
            item { FnSectionHeader("Add entry") }
            item {
                Column(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it; error = null },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = fatText,
                            onValueChange = { fatText = it; error = null },
                            label = { Text("Body fat %") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    error?.let { Text(it, color = FnColors.Red, fontSize = 13.sp) }
                    FnButton("Save entry", onClick = {
                        val (valid, err) = BodyWeightInput.validate(weightText, fatText)
                        error = err
                        if (valid != null) {
                            onAdd(valid.weight, valid.bodyFatPercent)
                            weightText = ""
                            fatText = ""
                        }
                    })
                }
            }
            if (sorted.size >= 2) {
                item { FnSectionHeader("Trend") }
                item {
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 12.dp, vertical = 8.dp)) {
                        LineChart(sorted.reversed().map { SeriesPoint(it.date, it.weight) })
                    }
                }
            }
            item { FnSectionHeader("History") }
            if (sorted.isEmpty()) item { FnListRow("No entries yet.") }
            items(sorted) { entry ->
                FnListRow(
                    friendlyDate(entry.date),
                    subtitle = if (entry.bodyFatPercent > 0) "${WorkoutAnalysis.formatWeight(entry.bodyFatPercent)}% body fat" else null,
                    trailing = {
                        Text("${WorkoutAnalysis.formatWeight(entry.weight)} kg", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = FnColors.Blue)
                    },
                )
            }
        }
    }
}
