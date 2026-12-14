package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.model.Backup

/** Import screen. Stateless so screenshot tests can render it with sample data. */
@Composable
fun ImportContent(status: String, summary: Backup?, onPick: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("FitNotes Better", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onPick) { Text("Import FitNotes backup") }
        Text(status, style = MaterialTheme.typography.bodyMedium)
        summary?.let { b ->
            Text("Categories: ${b.categories.size}")
            Text("Exercises: ${b.exercises.size}")
            Text("Logged sets: ${b.sets.size}")
            Text("Weight unit: ${b.weightUnit.symbol}")
            if (b.skippedTables.isNotEmpty()) {
                Text("Not imported yet: " + b.skippedTables.entries.joinToString { "${it.key} (${it.value})" })
            }
        }
    }
}
