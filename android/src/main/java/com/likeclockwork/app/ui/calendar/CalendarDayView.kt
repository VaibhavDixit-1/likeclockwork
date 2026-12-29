package com.likeclockwork.app.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.calendar.list.CalendarTimeEntryCard
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.db.TaskDb

@Composable
fun CalendarDayView(
    unixDay: Int,
    tasks: List<TaskDb>,
    intervals: List<IntervalDb>,
    modifier: Modifier = Modifier,
) {
    val items = calendarItemsForDay(tasks, intervals, unixDay)
    val colors = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
        if (items.isEmpty()) {
            Text(
                text = "Nothing scheduled",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(
                    items,
                    key = { item -> item.interval?.id ?: "${item.title}:${item.timeLabel}" },
                ) { item ->
                    if (item.interval != null) {
                        CalendarTimeEntryCard(item.interval)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AppIcon(
                                icon = AppIcons.unselected,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                size = 18.dp,
                            )
                            Text(
                                text = item.timeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface,
                                )
                                item.detail?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
