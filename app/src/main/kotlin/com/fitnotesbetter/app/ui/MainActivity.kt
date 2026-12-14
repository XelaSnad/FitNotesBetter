package com.fitnotesbetter.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.app.data.BackupImporter
import com.fitnotesbetter.core.model.Backup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitNotesTheme { ImportScreen() }
        }
    }
}

@Composable
private fun ImportScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Pick a .fitnotes backup to import.") }
    var summary by remember { mutableStateOf<Backup?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        status = "Reading backup..."
        scope.launch {
            try {
                val backup = withContext(Dispatchers.IO) { BackupImporter.import(context, uri) }
                summary = backup
                status = "Imported."
            } catch (e: Exception) {
                summary = null
                status = "Import failed: ${e.message}"
            }
        }
    }

    ImportContent(status = status, summary = summary, onPick = { picker.launch(arrayOf("*/*")) })
}

/** Stateless so screenshot tests can render it with sample data. */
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
