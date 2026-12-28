package com.likeclockwork.app.ui.now

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.vm.now.ProjectEditVm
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
fun ProjectEditScreen(
    projectId: String?,
    onBack: () -> Unit,
) {
    val (vm, state) = rememberVm(projectId) {
        ProjectEditVm(projectId)
    }
    var name by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var activityId by remember { mutableStateOf<Int?>(null) }
    var isInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(state.project?.id, projectId) {
        val project = state.project
        if (projectId == null) {
            if (!isInitialized)
                isInitialized = true
            return@LaunchedEffect
        }
        if (project != null && !isInitialized) {
            name = project.name
            dueDate = project.due_date.orEmpty()
            activityId = project.activity_id
            isInitialized = true
        }
    }

    val isDueDateValid = dueDate.isBlank() || Regex("\\d{4}-\\d{2}-\\d{2}").matches(dueDate.trim())
    val today = UnixTime().localDay

    NowScaffold(
        title = if (projectId == null) "New Project" else "Project",
        onBack = onBack,
        actionTitle = "Save",
        actionEnabled = isInitialized && name.isNotBlank() && isDueDateValid,
        onAction = {
            vm.save(name, activityId, dueDate)
            onBack()
        },
    ) { padding ->
        NowLazyList(padding) {
            section {
                textField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { CupertinoText(text = "Name") },
                    singleLine = true,
                )
                textField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    placeholder = { CupertinoText(text = "YYYY-MM-DD") },
                    singleLine = true,
                )
                if (!isDueDateValid) {
                    link(
                        onClick = {},
                        enabled = false,
                        title = {
                            CupertinoText(
                                text = "Use YYYY-MM-DD",
                                color = CupertinoTheme.colorScheme.secondaryLabel,
                            )
                        },
                        trailingIcon = {},
                    )
                }
                link(
                    onClick = { dueDate = dateStringForLocalDay(today) },
                    title = { CupertinoText(text = "Today") },
                    trailingIcon = {},
                )
                link(
                    onClick = { dueDate = dateStringForLocalDay(today + 1) },
                    title = { CupertinoText(text = "Tomorrow") },
                    trailingIcon = {},
                )
                link(
                    onClick = { dueDate = "" },
                    title = { CupertinoText(text = "Clear due date") },
                    trailingIcon = {},
                )
            }
            section(
                title = {
                    CupertinoText(text = "ACTIVITY".sectionTitle())
                },
            ) {
                item {
                    val rowPadding = it
                    NowActionableRow(
                        title = "None",
                        actionLabel = if (activityId == null) "✓" else "",
                        padding = rowPadding,
                        onClick = { activityId = null },
                    )
                }
                items(
                    items = state.activities,
                    key = { activity -> activity.id },
                ) { activity, rowPadding ->
                    NowActionableRow(
                        title = activity.name,
                        actionLabel = if (activityId == activity.id) "✓" else "",
                        padding = rowPadding,
                        onClick = { activityId = activity.id },
                    )
                }
            }
            val project = state.project
            if (project != null) {
                section {
                    link(
                        onClick = {
                            if (project.isArchived) vm.unarchive() else vm.archive()
                            onBack()
                        },
                        title = {
                            CupertinoText(
                                text = if (project.isArchived) "Unarchive Project" else "Archive Project",
                                color = CupertinoTheme.colorScheme.accent,
                            )
                        },
                        trailingIcon = {},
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
