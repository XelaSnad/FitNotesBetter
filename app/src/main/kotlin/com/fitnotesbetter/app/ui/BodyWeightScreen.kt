package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.weight.BodyWeightInput
import com.fitnotesbetter.core.analysis.WorkoutAnalysis

/** Body weight history, newest first, with an add form. Stateless apart from the form fields. */
@Composable
fun BodyWeightContent(entries: List<BodyWeightEntry>, onAdd: (weight: Double, bodyFat: Double) -> Unit, onBack: () -> Unit) {
    var weightText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Body weight", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it; error = null },
                label = { Text("Weight (kg)") },
                singleLine = true,
            )
            OutlinedTextField(
                value = fatText,
                onValueChange = { fatText = it; error = null },
                label = { Text("Body fat %") },
                singleLine = true,
            )
        }
        error?.let { Text(it) }
        Button(onClick = {
            val (valid, err) = BodyWeightInput.validate(weightText, fatText)
            error = err
            if (valid != null) {
                onAdd(valid.weight, valid.bodyFatPercent)
                weightText = ""
                fatText = ""
            }
        }) { Text("Save entry") }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(entries.sortedByDescending { it.date }) { entry ->
                val fat = if (entry.bodyFatPercent > 0) ", ${WorkoutAnalysis.formatWeight(entry.bodyFatPercent)}% fat" else ""
                Text("${entry.date}: ${WorkoutAnalysis.formatWeight(entry.weight)} kg$fat")
            }
        }

        OutlinedButton(onClick = onBack) { Text("Back to log") }
    }
}
