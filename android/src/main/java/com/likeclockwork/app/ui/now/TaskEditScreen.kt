package com.likeclockwork.app.ui.now

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.vm.now.TaskEditVm

private val priorityLevels = listOf(0 to "None", 1 to "Low", 3 to "Med", 5 to "High")

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TaskEditSheet(
    taskId: String,
    onSelectTask: (String) -> Unit,
    onClose: () -> Unit,
) {
    val vm = remember(taskId) { TaskEditVm(taskId) }
    val state by vm.state.collectAsState()
    val task = state.task

    var title by remember(taskId) { mutableStateOf("") }
    var notes by remember(taskId) { mutableStateOf("") }
    var dueDate by remember(taskId) { mutableStateOf("") }
    var endDate by remember(taskId) { mutableStateOf("") }
    var priority by remember(taskId) { mutableIntStateOf(0) }
    var newChecklistText by remember(taskId) { mutableStateOf("") }
    var newSubtaskText by remember(taskId) { mutableStateOf("") }
    var newTagText by remember(taskId) { mutableStateOf("") }
    var showListMenu by remember(taskId) { mutableStateOf(false) }
    var showSectionMenu by remember(taskId) { mutableStateOf(false) }
    var showTagMenu by remember(taskId) { mutableStateOf(false) }
    var showDeleteConfirm by remember(taskId) { mutableStateOf(false) }
    var initializedForId by remember(taskId) { mutableStateOf<String?>(null) }

    LaunchedEffect(task) {
        if (task != null && initializedForId != task.id) {
            title = task.title
            notes = task.notes ?: ""
            dueDate = task.due_date ?: ""
            endDate = task.end_date ?: ""
            priority = task.priority
            initializedForId = task.id
        }
    }

    if (showDeleteConfirm && task != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = "Delete task?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                Text(
                    text = "\"${task.title}\" will be moved to deleted.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        vm.deleteTask()
                        onClose()
                    },
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
        )
    }

    Column(Modifier.fillMaxSize()) {
        NowSheetHeader(
            title = "Task",
            titleStyle = MaterialTheme.typography.titleMedium,
            onClose = onClose,
        ) {
            if (task != null) {
                IconButton(onClick = { showDeleteConfirm = true }) {
                    AppIcon(
                        icon = AppIcons.delete,
                        contentDescription = "Delete task",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
                FilledIconButton(
                    onClick = {
                        vm.updateTask(
                            title = title,
                            notes = notes,
                            dueDate = dueDate.ifBlank { null },
                            endDate = endDate.ifBlank { null },
                            priority = priority,
                        )
                        onClose()
                    },
                    enabled = title.isNotBlank(),
                ) {
                    AppIcon(
                        icon = AppIcons.check,
                        contentDescription = "Save task",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }

        if (state.isLoading && task == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Column
        }

        if (task == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Task not found",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }

        val currentList = state.lists.firstOrNull { it.id == task.list_id }
        val listSections = state.sections.filter { it.list_id == task.list_id }
        val currentSection = listSections.firstOrNull { it.id == task.section_id }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            nowErrorSection(state.error, vm::clearError)

            item { NowSectionHeader("Details") }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NowOutlinedField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "Title",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    NowOutlinedField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Notes",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                    )
                }
            }

            item { NowSectionHeader("Priority") }
            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    priorityLevels.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = priority == value,
                            onClick = { priority = value },
                            shape = SegmentedButtonDefaults.itemShape(index, priorityLevels.size),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            item { NowSectionHeader("List & Section") }
            item {
                Box(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showListMenu = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "List",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = currentList?.name ?: task.list_id,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DropdownMenu(
                        expanded = showListMenu,
                        onDismissRequest = { showListMenu = false },
                    ) {
                        state.lists.forEach { list ->
                            NowDropdownItem(
                                text = list.name,
                                selected = list.id == task.list_id,
                                onClick = {
                                    showListMenu = false
                                    vm.updateListSection(list.id, null)
                                },
                            )
                        }
                    }
                }
            }
            if (listSections.isNotEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showSectionMenu = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Section",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = currentSection?.name ?: "None",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        DropdownMenu(
                            expanded = showSectionMenu,
                            onDismissRequest = { showSectionMenu = false },
                        ) {
                            NowDropdownItem(
                                text = "None",
                                selected = task.section_id == null,
                                onClick = {
                                    showSectionMenu = false
                                    vm.updateListSection(task.list_id, null)
                                },
                            )
                            listSections.forEach { sec ->
                                NowDropdownItem(
                                    text = sec.name,
                                    selected = sec.id == task.section_id,
                                    onClick = {
                                        showSectionMenu = false
                                        vm.updateListSection(task.list_id, sec.id)
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item { NowSectionHeader("Schedule") }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NowOutlinedField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        placeholder = "Due date (YYYY-MM-DD)",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = { dueDate = dateStringForLocalDay(UnixTime().localDay) },
                        ) {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        TextButton(
                            onClick = {
                                dueDate = dateStringForLocalDay(UnixTime().localDay + 1)
                            },
                        ) {
                            Text(
                                text = "Tomorrow",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        if (dueDate.isNotEmpty() || endDate.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    dueDate = ""
                                    endDate = ""
                                },
                            ) {
                                Text(
                                    text = "Clear",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                    NowOutlinedField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        placeholder = "End date (optional YYYY-MM-DD)",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item { NowSectionHeader("Checklist") }
            items(state.checklistItems, key = { item -> "chk_${item.id}" }) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = item.isCompleted,
                        onCheckedChange = { vm.toggleChecklistItem(item) },
                    )
                    Text(
                        text = item.title,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(onClick = { vm.deleteChecklistItem(item) }) {
                        AppIcon(
                            icon = AppIcons.close,
                            contentDescription = "Remove checklist item",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 18.dp,
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NowOutlinedField(
                        value = newChecklistText,
                        onValueChange = { newChecklistText = it },
                        placeholder = "Add checklist item",
                        modifier = Modifier.weight(1f),
                    )
                    FilledIconButton(
                        onClick = {
                            val text = newChecklistText.trim()
                            if (text.isNotEmpty()) {
                                vm.addChecklistItem(text)
                                newChecklistText = ""
                            }
                        },
                        enabled = newChecklistText.isNotBlank(),
                    ) {
                        AppIcon(
                            icon = AppIcons.plus,
                            contentDescription = "Add checklist item",
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }

            item { NowSectionHeader("Subtasks") }
            items(state.subtasks, key = { subtask -> "sub_${subtask.id}" }) { subtask ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectTask(subtask.id) }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = subtask.isCompleted,
                        onCheckedChange = {
                            vm.setSubtaskCompleted(subtask, !subtask.isCompleted)
                        },
                    )
                    Text(
                        text = subtask.title,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AppIcon(
                        icon = AppIcons.chevronRight,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 18.dp,
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NowOutlinedField(
                        value = newSubtaskText,
                        onValueChange = { newSubtaskText = it },
                        placeholder = "Add subtask",
                        modifier = Modifier.weight(1f),
                    )
                    FilledIconButton(
                        onClick = {
                            val text = newSubtaskText.trim()
                            if (text.isNotEmpty()) {
                                vm.addSubtask(text)
                                newSubtaskText = ""
                            }
                        },
                        enabled = newSubtaskText.isNotBlank(),
                    ) {
                        AppIcon(
                            icon = AppIcons.plus,
                            contentDescription = "Add subtask",
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }

            item { NowSectionHeader("Tags") }
            items(state.tags, key = { tag -> "tag_$tag" }) { tag ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "#$tag",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(onClick = { vm.removeTag(tag) }) {
                        AppIcon(
                            icon = AppIcons.close,
                            contentDescription = "Remove tag $tag",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 18.dp,
                        )
                    }
                }
            }
            if (state.availableTags.isNotEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth()) {
                        NowActionableRow(
                            title = "Attach existing tag",
                            actionLabel = "Choose",
                            onClick = { showTagMenu = true },
                        )
                        DropdownMenu(
                            expanded = showTagMenu,
                            onDismissRequest = { showTagMenu = false },
                        ) {
                            state.availableTags.forEach { available ->
                                NowDropdownItem(
                                    text = "#$available",
                                    selected = false,
                                    onClick = {
                                        showTagMenu = false
                                        vm.addTag(available)
                                    },
                                )
                            }
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NowOutlinedField(
                        value = newTagText,
                        onValueChange = { newTagText = it },
                        placeholder = "Add tag",
                        modifier = Modifier.weight(1f),
                    )
                    FilledIconButton(
                        onClick = {
                            val text = newTagText.trim()
                            if (text.isNotEmpty()) {
                                vm.addTag(text)
                                newTagText = ""
                            }
                        },
                        enabled = newTagText.isNotBlank(),
                    ) {
                        AppIcon(
                            icon = AppIcons.plus,
                            contentDescription = "Add tag",
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }

            item { NowSectionHeader("Time entries") }
            items(state.intervals, key = { option -> "interval_${option.intervalDb.id}" }) { option ->
                NowActionableRow(
                    title = option.title,
                    caption = option.subtitle,
                    actionLabel = if (option.isAttached) "Detach" else "Attach",
                    onClick = {
                        if (option.isAttached) {
                            vm.detach(option.intervalDb.id)
                        } else {
                            vm.attach(option.intervalDb.id)
                        }
                    },
                )
            }
        }
    }
}
