package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fitnotesbetter.core.calendar.CalendarCell
import com.fitnotesbetter.core.calendar.CalendarMonth
import java.time.DayOfWeek
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** Month grid with days that have workouts marked. Stateless: the caller holds the month. */
@Composable
fun CalendarContent(
    month: YearMonth,
    workoutDates: Set<java.time.LocalDate>,
    firstDayOfWeek: DayOfWeek,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    val cells = CalendarMonth.build(month, workoutDates, firstDayOfWeek)
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = onPrevious) { Text("<") }
            Text("${month.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${month.year}", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = onNext) { Text(">") }
        }
        Row(Modifier.fillMaxWidth()) {
            (0 until 7).forEach { i ->
                val day = firstDayOfWeek.plus(i.toLong())
                Text(day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH), modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
            }
        }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { cell -> DayCell(cell) }
            }
        }
        OutlinedButton(onClick = onBack) { Text("Back to log") }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.DayCell(cell: CalendarCell) {
    Column(
        Modifier.weight(1f).padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        cell.date?.let {
            Text(it.dayOfMonth.toString(), style = MaterialTheme.typography.bodyMedium)
            if (cell.hasWorkout) {
                Text("•", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
