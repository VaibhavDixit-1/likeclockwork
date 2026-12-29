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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.shared.textFeatures
import com.likeclockwork.shared.vm.now.ProjectEditVm

@Composable
fun ProjectEditSheet(
    projectId: String?,
    onClose: () -> Unit,
) {
    val vm = remember(projectId) { ProjectEditVm(projectId) }
    val state by vm.state.collectAsState()

    var name by remember(projectId) { mutableStateOf("") }
    var dueDate by remember(projectId) { mutableStateOf("") }
    var activityId by remember(projectId) { mutableStateOf<Int?>(null) }
    var showActivityMenu by remember(projectId) { mutableStateOf(false) }
    var initialized by remember(projectId) { mutableStateOf(false) }

    LaunchedEffect(state.project) {
        val project = state.project
        if (project != null && !initialized) {
            name = project.name
            dueDate = project.due_date ?: ""
            activityId = project.activity_id
            initialized = true
        }
    }

    val selectedActivityName = state.activities
        .firstOrNull { it.id == activityId }
        ?.name?.textFeatures()?.textNoFeatures ?: "None"

    Column(Modifier.fillMaxSize()) {
        NowSheetHeader(
            title = if (projectId == null) "New project" else (state.project?.name ?: "Project"),
            titleStyle = MaterialTheme.typography.titleLarge,
            onClose = onClose,
        ) {
            FilledIconButton(
                onClick = {
                    vm.save(
                        name = name,
                        activityId = activityId,
                        dueDate = dueDate.ifBlank { null },
                    )
                    onClose()
                },
                enabled = name.isNotBlank(),
            ) {
                AppIcon(
                    icon = AppIcons.check,
                    contentDescription = "Save project",
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }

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
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Project name",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    NowOutlinedField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        placeholder = "Due date (YYYY-MM-DD)",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item { NowSectionHeader("Activity") }
            item {
                Box(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showActivityMenu = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Activity",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = selectedActivityName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DropdownMenu(
                        expanded = showActivityMenu,
                        onDismissRequest = { showActivityMenu = false },
                    ) {
                        NowDropdownItem(
                            text = "None",
                            selected = activityId == null,
                            onClick = {
                                activityId = null
                                showActivityMenu = false
                            },
                        )
                        state.activities.forEach { act ->
                            NowDropdownItem(
                                text = act.name.textFeatures().textNoFeatures,
                                selected = activityId == act.id,
                                onClick = {
                                    activityId = act.id
                                    showActivityMenu = false
                                },
                            )
                        }
                    }
                }
            }

            state.project?.let { project ->
                item { NowSectionHeader("Status") }
                item {
                    Column {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Archived",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Switch(
                                checked = project.isArchived,
                                onCheckedChange = {
                                    if (project.isArchived) vm.unarchive() else vm.archive()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
