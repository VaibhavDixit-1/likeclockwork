package com.likeclockwork.app.ui.now

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.vm.now.TaskEditVm
import zone.ien.hig.CupertinoText
import zone.ien.hig.ExperimentalCupertinoApi
import zone.ien.hig.section.items
import zone.ien.hig.section.link
import zone.ien.hig.section.section
import zone.ien.hig.section.sectionTitle
import zone.ien.hig.section.textField
import zone.ien.hig.theme.CupertinoTheme

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun TaskEditScreen(
    taskId: String,
    onBack: () -> Unit,
) {
    val (vm, state) = rememberVm(taskId) {
        TaskEditVm(taskId)
    }
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isInitialized by remember { mutableStateOf(false) }
    var newSubtask by remember { mutableStateOf("") }
    var newTag by remember { mutableStateOf("") }

    LaunchedEffect(state.task?.id) {
        val task = state.task
        if (task != null && !isInitialized) {
            title = task.title
            notes = task.notes.orEmpty()
            isInitialized = true
        }
    }

    NowScaffold(
        title = "Task",
        onBack = onBack,
        actionTitle = "Save",
        actionEnabled = isInitialized && title.isNotBlank(),
        onAction = {
            vm.updateTask(title, notes)
            onBack()
        },
    ) { padding ->
        NowLazyList(padding) {
            val task = state.task
            if (task == null) {
                section {
                    item {
                        CupertinoText(
                            text = "Task not found",
                            color = CupertinoTheme.colorScheme.secondaryLabel,
                        )
                    }
                }
                return@NowLazyList
            }
            section {
                textField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { CupertinoText(text = "Title") },
                    singleLine = true,
                )
                textField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = { CupertinoText(text = "Notes") },
                    minLines = 2,
                    maxLines = 6,
                )
            }
            section(
                title = {
                    CupertinoText(text = "SUBTASKS".sectionTitle())
                },
            ) {
                textField(
                    value = newSubtask,
                    onValueChange = { newSubtask = it },
                    placeholder = { CupertinoText(text = "New subtask") },
                    singleLine = true,
                )
                link(
                    onClick = {
                        vm.addSubtask(newSubtask)
                        newSubtask = ""
                    },
                    enabled = newSubtask.isNotBlank(),
                    title = {
                        CupertinoText(
                            text = "Add Subtask",
                            color = CupertinoTheme.colorScheme.accent,
                        )
                    },
                    trailingIcon = {},
                )
                items(
                    items = state.subtasks,
                    key = { subtask -> subtask.id },
                ) { subtask, rowPadding ->
                    NowTaskRow(
                        title = subtask.title,
                        checked = subtask.isCompleted,
                        padding = rowPadding,
                        onToggle = { completed -> vm.setSubtaskCompleted(subtask, completed) },
                        onOpen = {},
                    )
                }
            }
            section(
                title = {
                    CupertinoText(text = "TAGS".sectionTitle())
                },
            ) {
                textField(
                    value = newTag,
                    onValueChange = { newTag = it },
                    placeholder = { CupertinoText(text = "tag_name") },
                    singleLine = true,
                )
                link(
                    onClick = {
                        vm.addTag(newTag)
                        newTag = ""
                    },
                    enabled = newTag.isNotBlank(),
                    title = {
                        CupertinoText(
                            text = "Add Tag",
                            color = CupertinoTheme.colorScheme.accent,
                        )
                    },
                    trailingIcon = {},
                )
                items(
                    items = state.tags,
                    key = { tag -> tag },
                ) { tag, rowPadding ->
                    NowTagRow(
                        tag = tag,
                        padding = rowPadding,
                        onRemove = { vm.removeTag(tag) },
                    )
                }
            }
            section(
                title = {
                    CupertinoText(text = "TIME ENTRIES".sectionTitle())
                },
                caption = {
                    CupertinoText(
                        text = "Tap an entry to attach or detach this task",
                        color = CupertinoTheme.colorScheme.secondaryLabel,
                    )
                },
            ) {
                items(
                    items = state.intervals,
                    key = { option -> "interval_${option.intervalDb.id}" },
                ) { option, rowPadding ->
                    NowAttachRow(
                        title = option.title,
                        subtitle = option.subtitle,
                        attached = option.isAttached,
                        padding = rowPadding,
                        onClick = {
                            if (option.isAttached)
                                vm.detach(option.intervalDb.id)
                            else
                                vm.attach(option.intervalDb.id)
                        },
                    )
                }
            }
            val error = state.error
            if (error != null) {
                section {
                    link(
                        onClick = { vm.clearError() },
                        title = {
                            CupertinoText(
                                text = error,
                                color = CupertinoTheme.colorScheme.accent,
                            )
                        },
                        trailingIcon = {},
                    )
                }
            }
        }
    }
}
