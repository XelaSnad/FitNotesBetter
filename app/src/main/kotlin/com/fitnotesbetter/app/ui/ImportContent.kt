package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.model.Backup

/** Import screen. Stateless so screenshot tests can render it with sample data. */
@Composable
fun ImportContent(status: String, summary: Backup?, onPick: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        FnTopBar("FitNotes Better")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FnButton("Import FitNotes backup", onPick)
            Text(status, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        summary?.let { b ->
            FnSectionHeader("Backup contents")
            FnListRow("Categories", trailing = { Count(b.categories.size.toString()) })
            FnListRow("Exercises", trailing = { Count(b.exercises.size.toString()) })
            FnListRow("Logged sets", trailing = { Count(b.sets.size.toString()) })
            FnListRow("Weight unit", trailing = { Count(b.weightUnit.symbol) })
            if (b.skippedTables.isNotEmpty()) {
                FnListRow(
                    "Not imported yet",
                    subtitle = b.skippedTables.entries.joinToString { "${it.key} (${it.value})" },
                )
            }
        }
    }
}

@Composable
private fun Count(text: String) = Text(text, fontSize = 16.sp, color = FnColors.Blue)
