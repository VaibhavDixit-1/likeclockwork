package com.likeclockwork.app.ui.calendar.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.db.TaskDb
import com.likeclockwork.shared.vm.calendar.CalendarVm
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class AgendaDay(
    val unixDay: Int,
    val tasks: List<TaskDb>,
    val intervals: List<IntervalDb>,
)

@Composable
fun CalendarListView(modifier: Modifier) {
    val (_, state) = rememberVm { CalendarVm() }
    val today = UnixTime().localDay
    val firstDay = today - 30
    val lastDay = today + 120
    val tasksByDay = (firstDay..lastDay).associateWith { day ->
        com.likeclockwork.app.ui.calendar.tasksOnDay(state.tasks, day)
    }
    val intervalsByDay = state.intervals
        .filter { it.unixTime().localDay in firstDay..lastDay }
        .groupBy { it.unixTime().localDay }
    val days = (firstDay..lastDay).mapNotNull { day ->
        val tasks = tasksByDay[day].orEmpty()
        val intervals = intervalsByDay[day].orEmpty()
        if (tasks.isEmpty() && intervals.isEmpty()) null else AgendaDay(day, tasks, intervals)
    }
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(days, key = { it.unixDay }) { day ->
            val date = LocalDate.ofEpochDay(day.unixDay.toLong())
            val (title, isNear) = when (day.unixDay) {
                today -> "Today" to true
                today + 1 -> "Tomorrow" to true
                else -> date.format(
                    DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()),
                ) to false
            }
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Text(
                    text = title,
                    style = if (isNear) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.labelLarge
                    },
                    color = if (isNear) colors.onSurface else colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
                day.tasks.forEach { task ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppIcon(
                            icon = AppIcons.unselected,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            size = 18.dp,
                        )
                        task.due_time?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                            )
                        }
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                        )
                    }
                }
                day.intervals.forEach { interval -> CalendarTimeEntryCard(interval) }
            }
        }
    }
}
