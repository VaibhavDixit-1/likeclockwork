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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.shared.textFeatures
import com.likeclockwork.shared.vm.now.TagEditVm

private enum class TagTargetMode(val label: String) {
    None("None"),
    Activity("Activity"),
    Project("Project"),
}

@Composable
fun TagEditSheet(
    tagName: String,
    onClose: () -> Unit,
) {
    val vm = remember(tagName) { TagEditVm(tagName) }
    val state by vm.state.collectAsState()

    var mode by remember(tagName) { mutableStateOf(TagTargetMode.None) }
    var selectedActivityId by remember(tagName) { mutableStateOf<Int?>(null) }
    var selectedProjectId by remember(tagName) { mutableStateOf<String?>(null) }
    var showTargetMenu by remember(tagName) { mutableStateOf(false) }
    var showDeleteConfirm by remember(tagName) { mutableStateOf(false) }
    var initialized by remember(tagName) { mutableStateOf(false) }

    LaunchedEffect(state.tag) {
        val tag = state.tag
        if (tag != null && !initialized) {
            selectedActivityId = tag.activity_id
            selectedProjectId = tag.project_id
            mode = when {
                tag.activity_id != null -> TagTargetMode.Activity
                tag.project_id != null -> TagTargetMode.Project
                else -> TagTargetMode.None
            }
            initialized = true
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = "Delete #$tagName?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                Text(
                    text = "This removes #$tagName from all tasks.",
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
                        vm.deleteTag()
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
            title = "#$tagName",
            titleStyle = MaterialTheme.typography.headlineSmall,
            onClose = onClose,
        ) {
            IconButton(onClick = { showDeleteConfirm = true }) {
                AppIcon(
                    icon = AppIcons.delete,
                    contentDescription = "Delete tag",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
            FilledIconButton(
                onClick = {
                    when (mode) {
                        TagTargetMode.Activity ->
                            selectedActivityId?.let { vm.mapToActivity(it) }
                        TagTargetMode.Project ->
                            selectedProjectId?.let { vm.mapToProject(it) }
                        TagTargetMode.None -> vm.clearMapping()
                    }
                    onClose()
                },
            ) {
                AppIcon(
                    icon = AppIcons.check,
                    contentDescription = "Save tag mapping",
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            nowErrorSection(state.error, vm::clearError)

            item { NowSectionHeader("Map tag to") }
            item {
                val modes = TagTargetMode.entries
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    modes.forEachIndexed { index, option ->
                        SegmentedButton(
                            selected = mode == option,
                            onClick = { mode = option },
                            shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }

            if (mode != TagTargetMode.None) {
                val targetLabel = when (mode) {
                    TagTargetMode.Activity -> state.activities
                        .firstOrNull { it.id == selectedActivityId }
                        ?.name?.textFeatures()?.textNoFeatures ?: "Choose activity"
                    TagTargetMode.Project -> state.projects
                        .firstOrNull { it.id == selectedProjectId }?.name ?: "Choose project"
                    TagTargetMode.None -> ""
                }

                item { NowSectionHeader(mode.label) }
                item {
                    Box(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTargetMenu = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = targetLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        DropdownMenu(
                            expanded = showTargetMenu,
                            onDismissRequest = { showTargetMenu = false },
                        ) {
                            if (mode == TagTargetMode.Activity) {
                                state.activities.forEach { act ->
                                    NowDropdownItem(
                                        text = act.name.textFeatures().textNoFeatures,
                                        selected = selectedActivityId == act.id,
                                        onClick = {
                                            selectedActivityId = act.id
                                            selectedProjectId = null
                                            showTargetMenu = false
                                        },
                                    )
                                }
                            } else if (mode == TagTargetMode.Project) {
                                state.projects.forEach { project ->
                                    NowDropdownItem(
                                        text = project.name,
                                        selected = selectedProjectId == project.id,
                                        onClick = {
                                            selectedProjectId = project.id
                                            selectedActivityId = null
                                            showTargetMenu = false
                                        },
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
