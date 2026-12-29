package com.likeclockwork.app.ui.now

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.shared.vm.now.TasksVm

@Composable
fun TasksTabContent(
    vm: TasksVm,
    contentPadding: PaddingValues,
    onOpenTask: (String) -> Unit,
) {
    val state by vm.state.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        nowErrorSection(state.error, vm::clearError)

        if (state.openRows.isNotEmpty()) {
            item { NowSectionHeader("Open") }
            items(
                items = state.openRows,
                key = { row -> "open_${row.task.id}" },
            ) { row ->
                TaskSwipeRow(
                    row = row,
                    onToggle = { vm.setCompleted(row, !row.task.isCompleted) },
                    onDelete = { vm.deleteTask(row) },
                    onClick = { onOpenTask(row.task.id) },
                )
            }
        } else if (state.completedRows.isEmpty()) {
            item {
                Text(
                    text = "No tasks yet. Add one below.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.completedRows.isNotEmpty()) {
            item { NowSectionHeader("Completed") }
            items(
                items = state.completedRows,
                key = { row -> "done_${row.task.id}" },
            ) { row ->
                TaskSwipeRow(
                    row = row,
                    onToggle = { vm.setCompleted(row, !row.task.isCompleted) },
                    onDelete = { vm.deleteTask(row) },
                    onClick = { onOpenTask(row.task.id) },
                )
            }
        }
    }
}

@Composable
private fun TaskSwipeRow(
    row: TasksVm.Row,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    val task = row.task
    val subtitle = buildList {
        if (task.priority > 0) add("P${task.priority}")
        task.due_date?.let { due ->
            add(if (task.end_date != null) "$due → ${task.end_date}" else due)
        }
    }.joinToString(" · ")

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> onToggle()
                SwipeToDismissBoxValue.EndToStart -> onDelete()
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val containerColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd ->
                    MaterialTheme.colorScheme.primaryContainer
                SwipeToDismissBoxValue.EndToStart ->
                    MaterialTheme.colorScheme.errorContainer
                SwipeToDismissBoxValue.Settled ->
                    MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val contentColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd ->
                    MaterialTheme.colorScheme.onPrimaryContainer
                SwipeToDismissBoxValue.EndToStart ->
                    MaterialTheme.colorScheme.onErrorContainer
                SwipeToDismissBoxValue.Settled ->
                    MaterialTheme.colorScheme.onSurfaceVariant
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.small)
                    .background(containerColor)
                    .padding(horizontal = 16.dp),
                contentAlignment = if (direction == SwipeToDismissBoxValue.EndToStart) {
                    Alignment.CenterEnd
                } else {
                    Alignment.CenterStart
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(
                        icon = if (direction == SwipeToDismissBoxValue.EndToStart) {
                            AppIcons.delete
                        } else {
                            AppIcons.check
                        },
                        contentDescription = null,
                        tint = contentColor,
                        size = 18.dp,
                    )
                    Text(
                        text = when (direction) {
                            SwipeToDismissBoxValue.EndToStart -> "Delete"
                            else -> if (task.isCompleted) "Reopen" else "Done"
                        },
                        modifier = Modifier.padding(start = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor,
                    )
                }
            }
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.background)
                .clickable(onClick = onClick)
                .padding(start = 8.dp + (row.depth * 16).dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                ),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (task.isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            AppIcon(
                icon = AppIcons.chevronRight,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                size = 18.dp,
            )
        }
    }
}
