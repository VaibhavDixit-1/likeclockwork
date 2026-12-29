package com.likeclockwork.app.ui.calendar.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.calendar.CalendarItem
import com.likeclockwork.app.ui.calendar.calendarItemsForDay
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.app.ui.history.form.HistoryFormFs
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.shared.db.IntervalDb

@Composable
fun CalendarTimeEntryCard(interval: IntervalDb) {
    val navigationFs = LocalNavigationFs.current
    val item = rememberCalendarItem(interval)
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .semantics { contentDescription = "Edit time entry" },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainerHigh,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        onClick = {
            navigationFs.push {
                HistoryFormFs(initIntervalDb = interval, withNoteAutoFocus = false)
            }
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppIcon(
                icon = AppIcons.clock,
                contentDescription = null,
                tint = colors.primary,
                size = 18.dp,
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
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.primaryContainer,
            ) {
                Text(
                    text = item.timeLabel,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun rememberCalendarItem(interval: IntervalDb): CalendarItem {
    val day = interval.unixTime().localDay
    return calendarItemsForDay(emptyList(), listOf(interval), day).first()
}
