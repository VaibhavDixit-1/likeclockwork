package com.likeclockwork.app.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.WeekCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.compose.weekcalendar.rememberWeekCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.app.ui.theme.LikeClockworkTheme
import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.db.TaskDb
import com.likeclockwork.shared.textFeatures
import com.likeclockwork.shared.vm.calendar.CalendarVm
import com.likeclockwork.app.ui.rememberVm
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class CalendarRange(val label: String, val dayCount: Int) {
    Day("Day", 1),
    ThreeDays("3d", 3),
    Week("Week", 7),
    Month("Month", 1),
}

@Composable
fun CalendarTheme(content: @Composable () -> Unit) {
    LikeClockworkTheme(content = content)
}

@Composable
fun CalendarView(
    modifier: Modifier,
    monthOnly: Boolean = false,
    selectedDays: Set<Int>? = null,
    onDateSelected: ((UnixTime) -> Unit)? = null,
) {
    val (_, state) = rememberVm {
        CalendarVm()
    }
    val rangeState = remember { mutableIntStateOf(CalendarRange.Month.ordinal) }
    val selectedDayState = remember { mutableIntStateOf(UnixTime().localDay) }
    val range = CalendarRange.entries[rangeState.intValue]
    val selectedDay = selectedDayState.intValue

    CalendarTheme {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
        ) {
            if (!monthOnly) {
                val ranges = CalendarRange.entries
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                ) {
                    ranges.forEachIndexed { index, option ->
                        SegmentedButton(
                            selected = rangeState.intValue == index,
                            onClick = { rangeState.intValue = index },
                            shape = SegmentedButtonDefaults.itemShape(index, ranges.size),
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            when {
                monthOnly -> MonthCalendar(
                    tasks = state.tasks,
                    intervals = state.intervals,
                    selectedDays = selectedDays,
                    onDateSelected = onDateSelected,
                    modifier = Modifier.weight(1f),
                )

                range == CalendarRange.Month -> {
                    MonthCalendar(
                        tasks = state.tasks,
                        intervals = state.intervals,
                        selectedDays = setOf(selectedDay),
                        onDateSelected = { selectedDayState.intValue = it.localDay },
                        modifier = Modifier.weight(1f),
                    )
                    CalendarDayView(
                        unixDay = selectedDay,
                        tasks = state.tasks,
                        intervals = state.intervals,
                        modifier = Modifier.weight(1f),
                    )
                }

                range == CalendarRange.Week -> {
                    WeekStrip(
                        selectedDay = selectedDay,
                        tasks = state.tasks,
                        intervals = state.intervals,
                        onDaySelected = { selectedDayState.intValue = it },
                    )
                    CalendarDayView(
                        unixDay = selectedDay,
                        tasks = state.tasks,
                        intervals = state.intervals,
                        modifier = Modifier.weight(1f),
                    )
                }

                else -> {
                    DayRangeHeader(
                        selectedDay = selectedDay,
                        range = range,
                        onSelectDay = { selectedDayState.intValue = it },
                    )
                    ScheduleGrid(
                        startDay = selectedDay,
                        dayCount = range.dayCount,
                        tasks = state.tasks,
                        intervals = state.intervals,
                        modifier = Modifier.weight(1f),
                        onDaySelected = { selectedDayState.intValue = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun DayRangeHeader(
    selectedDay: Int,
    range: CalendarRange,
    onSelectDay: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        OutlinedIconButton(
            onClick = { onSelectDay(selectedDay - range.dayCount) },
            modifier = Modifier.size(40.dp),
        ) {
            AppIcon(
                icon = AppIcons.caretLeft,
                contentDescription = "Previous ${range.label}",
                tint = MaterialTheme.colorScheme.onSurface,
                size = 18.dp,
            )
        }
        FilledTonalButton(
            onClick = { onSelectDay(UnixTime().localDay) },
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            AppIcon(
                icon = AppIcons.calendar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                size = 18.dp,
            )
            Text(
                text = "Today",
                modifier = Modifier.padding(start = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        OutlinedIconButton(
            onClick = { onSelectDay(selectedDay + range.dayCount) },
            modifier = Modifier.size(40.dp),
        ) {
            AppIcon(
                icon = AppIcons.caretRight,
                contentDescription = "Next ${range.label}",
                tint = MaterialTheme.colorScheme.onSurface,
                size = 18.dp,
            )
        }
    }
}

@Composable
private fun MonthCalendar(
    tasks: List<TaskDb>,
    intervals: List<IntervalDb>,
    selectedDays: Set<Int>?,
    onDateSelected: ((UnixTime) -> Unit)?,
    modifier: Modifier,
) {
    val currentMonth = remember { YearMonth.now() }
    val firstDayOfWeek = remember { firstDayOfWeekFromLocale() }
    val state = rememberCalendarState(
        startMonth = currentMonth.minusMonths(120),
        endMonth = currentMonth.plusMonths(120),
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = firstDayOfWeek,
    )
    val weekDays = remember(firstDayOfWeek) { daysOfWeek(firstDayOfWeek) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }

    Column(modifier = modifier) {
        HorizontalCalendar(
            state = state,
            monthHeader = { month ->
                Column {
                    Text(
                        text = month.yearMonth.format(dateFormatter),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekDays.forEach { dayOfWeek ->
                            Text(
                                text = dayOfWeek.name.take(2),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            },
            dayContent = { day ->
                MonthDayCell(
                    day = day,
                    selectedDays = selectedDays,
                    taskCount = tasksOnDay(tasks, day.date.toEpochDay().toInt()).size,
                    intervalCount = intervalsOnDay(intervals, day.date.toEpochDay().toInt()).size,
                    onClick = {
                        onDateSelected?.invoke(
                            UnixTime.byLocalDay(day.date.toEpochDay().toInt()),
                        )
                    },
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MonthDayCell(
    day: CalendarDay,
    selectedDays: Set<Int>?,
    taskCount: Int,
    intervalCount: Int,
    onClick: () -> Unit,
) {
    val unixDay = day.date.toEpochDay().toInt()
    val selected = selectedDays?.contains(unixDay) == true
    val today = unixDay == UnixTime().localDay
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(1.dp)
            .clip(MaterialTheme.shapes.small)
            .background(
                when {
                    selected -> colors.primary
                    today -> colors.primaryContainer
                    else -> Color.Transparent
                },
            )
            .clickable(enabled = day.position == DayPosition.MonthDate, onClick = onClick)
            .padding(top = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = when {
                day.position != DayPosition.MonthDate ->
                    colors.onSurfaceVariant.copy(alpha = 0.45f)
                selected -> colors.onPrimary
                today -> colors.primary
                else -> colors.onSurface
            },
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (taskCount > 0) Dot(if (selected) colors.onPrimary else colors.primary)
            if (intervalCount > 0) Dot(if (selected) colors.onPrimary else colors.tertiary)
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(Modifier.size(4.dp).clip(CircleShape).background(color))
}

@Composable
private fun WeekStrip(
    selectedDay: Int,
    tasks: List<TaskDb>,
    intervals: List<IntervalDb>,
    onDaySelected: (Int) -> Unit,
) {
    val selectedDate = remember(selectedDay) { LocalDate.ofEpochDay(selectedDay.toLong()) }
    val firstDayOfWeek = remember { firstDayOfWeekFromLocale() }
    val weekState = rememberWeekCalendarState(
        startDate = selectedDate.minusYears(10),
        endDate = selectedDate.plusYears(10),
        firstVisibleWeekDate = selectedDate,
        firstDayOfWeek = firstDayOfWeek,
    )
    val firstVisibleDays = weekState.firstVisibleWeek.days.map { it.date.toEpochDay().toInt() }
    LaunchedEffect(firstVisibleDays, selectedDay) {
        if (selectedDay !in firstVisibleDays) {
            firstVisibleDays.firstOrNull()?.let(onDaySelected)
        }
    }

    WeekCalendar(
        state = weekState,
        dayContent = { day ->
            val unixDay = day.date.toEpochDay().toInt()
            val selected = unixDay == selectedDay
            val colors = MaterialTheme.colorScheme
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(if (selected) colors.primary else Color.Transparent)
                    .clickable { onDaySelected(unixDay) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = day.date.dayOfWeek.name.take(1),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) {
                        colors.onPrimary.copy(alpha = 0.75f)
                    } else {
                        colors.onSurfaceVariant
                    },
                )
                Text(
                    text = day.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) colors.onPrimary else colors.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (tasksOnDay(tasks, unixDay).isNotEmpty()) {
                        Dot(if (selected) colors.onPrimary else colors.primary)
                    }
                    if (intervalsOnDay(intervals, unixDay).isNotEmpty()) {
                        Dot(if (selected) colors.onPrimary else colors.tertiary)
                    }
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ScheduleGrid(
    startDay: Int,
    dayCount: Int,
    tasks: List<TaskDb>,
    intervals: List<IntervalDb>,
    modifier: Modifier,
    onDaySelected: (Int) -> Unit,
) {
    val itemsByDay = remember(tasks, intervals, startDay, dayCount) {
        (startDay until startDay + dayCount).associateWith { day ->
            calendarItemsForDay(tasks, intervals, day)
        }
    }
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.width(44.dp))
            repeat(dayCount) { offset ->
                val day = startDay + offset
                val date = LocalDate.ofEpochDay(day.toLong())
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onDaySelected(day) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = date.dayOfWeek.name.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                }
            }
        }
        HorizontalDivider(
            color = colors.surfaceContainerHigh,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(24) { hour ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (dayCount == 1) 58.dp else 66.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = "%02d:00".format(hour),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.width(44.dp).padding(top = 3.dp),
                    )
                    repeat(dayCount) { offset ->
                        val day = startDay + offset
                        val entries = itemsByDay[day].orEmpty().filter { entry ->
                            if (entry.timeLabel == "All day") hour == 8
                            else entry.timeLabel.substringBefore(':').toIntOrNull() == hour
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .padding(start = 3.dp, end = 3.dp, bottom = 4.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .background(colors.surfaceContainer)
                                .padding(horizontal = 5.dp, vertical = 3.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            entries.take(if (dayCount == 1) 3 else 2).forEach { entry ->
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (entry.isTask) {
                                        colors.primary
                                    } else {
                                        colors.onSurface
                                    },
                                    maxLines = 1,
                                )
                            }
                            if (entries.size > if (dayCount == 1) 3 else 2) {
                                Text(
                                    text = "+${entries.size - if (dayCount == 1) 3 else 2}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal data class CalendarItem(
    val title: String,
    val timeLabel: String,
    val detail: String?,
    val isTask: Boolean,
    val interval: IntervalDb? = null,
)

internal fun tasksOnDay(tasks: List<TaskDb>, unixDay: Int): List<TaskDb> = tasks.filter { task ->
    val start = task.due_date?.toEpochDayOrNull() ?: return@filter false
    val endExclusive = task.end_date?.toEpochDayOrNull()?.plus(1) ?: start + 1
    unixDay in start until endExclusive
}

internal fun intervalsOnDay(intervals: List<IntervalDb>, unixDay: Int): List<IntervalDb> =
    intervals.filter { UnixTime(it.time).localDay == unixDay }

internal fun calendarItemsForDay(
    tasks: List<TaskDb>,
    intervals: List<IntervalDb>,
    unixDay: Int,
): List<CalendarItem> {
    val taskItems = tasksOnDay(tasks, unixDay).map { task ->
        CalendarItem(
            title = task.title,
            timeLabel = task.due_time ?: "All day",
            detail = task.notes?.takeIf { it.isNotBlank() },
            isTask = true,
        )
    }
    val indexedIntervals = intervals.withIndex().associate { it.value.id to it.index }
    val intervalItems = intervalsOnDay(intervals, unixDay).map { interval ->
        val next = indexedIntervals[interval.id]?.let { intervals.getOrNull(it + 1) }
        val end = next?.time ?: UnixTime().time
        val durationSeconds = (end - interval.time).coerceAtLeast(0)
        val activityName = interval.selectActivityDbCached().name.textFeatures().textNoFeatures
        val linkedTask = interval.task_id?.let { id -> tasks.firstOrNull { it.id == id }?.title }
        CalendarItem(
            title = activityName,
            timeLabel = UnixTime(interval.time).getStringByComponents(UnixTime.StringComponent.hhmm24),
            detail = linkedTask ?: interval.note?.textFeatures()?.textNoFeatures
                ?: durationLabel(durationSeconds),
            isTask = false,
            interval = interval,
        )
    }
    return (taskItems + intervalItems).sortedWith(
        compareBy<CalendarItem> { it.timeLabel == "All day" }.thenBy { it.timeLabel },
    )
}

private fun durationLabel(seconds: Int): String {
    val minutes = seconds / 60
    return when {
        minutes < 60 -> "${minutes}m"
        minutes % 60 == 0 -> "${minutes / 60}h"
        else -> "${minutes / 60}h ${minutes % 60}m"
    }
}

private fun String.toEpochDayOrNull(): Int? =
    runCatching { LocalDate.parse(this).toEpochDay().toInt() }.getOrNull()
