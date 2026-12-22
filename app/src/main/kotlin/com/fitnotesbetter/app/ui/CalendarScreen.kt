package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnotesbetter.core.calendar.CalendarCell
import com.fitnotesbetter.core.calendar.CalendarMonth
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** One exercise on the selected day, with its category colour and its sets already formatted. */
data class CalendarExercise(val name: String, val color: Color, val sets: List<String>)

/** Month grid with days that have workouts marked. Stateless: the caller holds the month. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarContent(
    month: YearMonth,
    /** Days with a workout, each with the colour of the body part trained most that day. */
    dayColors: Map<LocalDate, Color>,
    firstDayOfWeek: DayOfWeek,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    selectedDay: LocalDate? = null,
    dayExercises: List<CalendarExercise> = emptyList(),
    /** Name and colour of the body parts that appear as dots this month. */
    key: List<Pair<String, Color>> = emptyList(),
    onDayClick: (LocalDate) -> Unit = {},
    today: LocalDate = LocalDate.now(),
) {
    val cells = CalendarMonth.build(month, dayColors.keys, firstDayOfWeek)
    Column(Modifier.fillMaxSize()) {
        FnTopBar(title = "Calendar", onBack = onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month", tint = FnColors.Blue)
                    }
                    Text(
                        "${month.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${month.year}",
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                        fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(onClick = onNext) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month", tint = FnColors.Blue)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    (0 until 7).forEach { i ->
                        val day = firstDayOfWeek.plus(i.toLong())
                        Text(
                            day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).uppercase(),
                            modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    cells.chunked(7).forEach { week ->
                        Row(Modifier.fillMaxWidth()) {
                            week.forEach { cell -> DayCell(cell, dayColors[cell.date], cell.date == selectedDay, cell.date == today, onDayClick) }
                        }
                    }
                }
                if (key.isNotEmpty()) {
                    FlowRow(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        key.forEach { (name, color) ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CategoryDot(color, 10.dp)
                                Text(name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.5.dp)
            }
            if (selectedDay != null) {
                FnSectionHeader(selectedDay.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)))
                if (dayExercises.isEmpty()) {
                    FnListRow(title = "No sets logged")
                } else {
                    dayExercises.forEach { exercise ->
                        ExerciseCard(exercise.name, exercise.color) {
                            exercise.sets.forEachIndexed { i, set ->
                                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp)) {
                                    Text("${i + 1}", Modifier.width(28.dp), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(set, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    Box(Modifier.height(16.dp))
                }
            } else {
                FnSectionHeader("Select a day")
                FnListRow(title = "Tap a day to see its workout")
            }
        }
    }
}

@Composable
private fun RowScope.DayCell(
    cell: CalendarCell,
    color: Color?,
    selected: Boolean,
    isToday: Boolean,
    onDayClick: (LocalDate) -> Unit,
) {
    val date = cell.date
    Box(
        Modifier.weight(1f).height(48.dp)
            .let { m -> if (date != null) m.clickable { onDayClick(date) } else m },
        contentAlignment = Alignment.Center,
    ) {
        if (date != null) {
            // The selected day is outlined and today is tinted, so the dot always shows its true colour.
            Column(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(if (isToday) FnColors.Blue.copy(alpha = 0.18f) else Color.Transparent)
                    .let { if (selected) it.border(2.dp, FnColors.Blue, CircleShape) else it },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    date.dayOfMonth.toString(), fontSize = 15.sp,
                    fontWeight = if (isToday || selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) FnColors.Blue else MaterialTheme.colorScheme.onSurface,
                )
                Box(Modifier.padding(top = 2.dp).size(8.dp).clip(CircleShape).background(color ?: Color.Transparent))
            }
        }
    }
}
