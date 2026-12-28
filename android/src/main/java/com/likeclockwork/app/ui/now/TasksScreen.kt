package com.likeclockwork.app.ui.now

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.vm.now.TasksVm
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
fun TasksScreen(
    onBack: () -> Unit,
    onOpenTask: (String) -> Unit,
) {
    val (vm, state) = rememberVm {
        TasksVm()
    }
    var newTitle by remember { mutableStateOf("") }

    fun addTask() {
        if (newTitle.isBlank())
            return
        vm.addTask(newTitle)
        newTitle = ""
    }

    NowScaffold(title = "Tasks", onBack = onBack) { padding ->
        NowLazyList(padding) {
            section {
                textField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    placeholder = {
                        CupertinoText(
                            text = "New task",
                            color = CupertinoTheme.colorScheme.secondaryLabel,
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addTask() }),
                )
                link(
                    onClick = { addTask() },
                    enabled = newTitle.isNotBlank(),
                    title = {
                        CupertinoText(
                            text = "Add Task",
                            color = CupertinoTheme.colorScheme.accent,
                        )
                    },
                    trailingIcon = {},
                )
            }
            section(
                title = {
                    CupertinoText(text = "OPEN".sectionTitle())
                },
            ) {
                items(
                    items = state.openRows,
                    key = { row -> row.task.id },
                ) { row, rowPadding ->
                    NowTaskRow(
                        title = row.task.title,
                        checked = false,
                        depth = row.depth,
                        padding = rowPadding,
                        onToggle = { completed -> vm.setCompleted(row, completed) },
                        onOpen = { onOpenTask(row.task.id) },
                    )
                }
                if (state.openRows.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(it),
                        ) {
                            CupertinoText(
                                text = "No open tasks",
                                color = CupertinoTheme.colorScheme.secondaryLabel,
                            )
                        }
                    }
                }
            }
            val completedRows = state.completedRows
            if (completedRows.isNotEmpty()) {
                section(
                    title = {
                        CupertinoText(text = "COMPLETED".sectionTitle())
                    },
                ) {
                    items(
                        items = completedRows,
                        key = { row -> "completed_${row.task.id}" },
                    ) { row, rowPadding ->
                        NowTaskRow(
                            title = row.task.title,
                            checked = true,
                            padding = rowPadding,
                            onToggle = { completed -> vm.setCompleted(row, completed) },
                            onOpen = { onOpenTask(row.task.id) },
                        )
                    }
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
