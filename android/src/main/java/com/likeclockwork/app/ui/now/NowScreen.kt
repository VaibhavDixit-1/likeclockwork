package com.likeclockwork.app.ui.now

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.theme.LikeClockworkTheme
import com.likeclockwork.shared.vm.now.ProjectsVm
import com.likeclockwork.shared.vm.now.TagsVm
import com.likeclockwork.shared.vm.now.TasksVm
import kotlinx.coroutines.launch

private enum class NowTab(val label: String) {
    Tasks("Tasks"),
    Projects("Projects"),
    Tags("Tags"),
    Activities("Activities"),
}

private sealed interface NowSheet {
    data class Task(val taskId: String) : NowSheet
    data class Project(val projectId: String?) : NowSheet
    data class Tag(val tagName: String) : NowSheet
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowScreen() {
    LikeClockworkTheme {
        val navigationLayer = LocalNavigationLayer.current
        val scope = rememberCoroutineScope()
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        var selectedTab by remember { mutableStateOf(NowTab.Tasks) }
        var activeSheet by remember { mutableStateOf<NowSheet?>(null) }
        var quickInput by remember { mutableStateOf("") }

        val tasksVm = remember { TasksVm() }
        val projectsVm = remember { ProjectsVm() }
        val tagsVm = remember { TagsVm() }

        fun closeSheet() {
            scope.launch {
                if (sheetState.isVisible) sheetState.hide()
            }
        }

        BackHandler {
            if (activeSheet != null) {
                closeSheet()
            } else {
                navigationLayer.close()
            }
        }

        val topPadding = rememberNowTopPadding()

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 0.dp,
                ) {
                    IconButton(onClick = { navigationLayer.close() }) {
                        AppIcon(
                            icon = AppIcons.close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    when (selectedTab) {
                        NowTab.Tasks, NowTab.Tags -> {
                            OutlinedTextField(
                                value = quickInput,
                                onValueChange = { quickInput = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = if (selectedTab == NowTab.Tasks) "New task" else "New tag",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium,
                                shape = RoundedCornerShape(50),
                            )
                        }
                        NowTab.Projects, NowTab.Activities -> {
                            Text(
                                text = selectedTab.label,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    when (selectedTab) {
                        NowTab.Tasks -> {
                            FilledIconButton(
                                onClick = {
                                    val text = quickInput.trim()
                                    if (text.isNotEmpty()) {
                                        tasksVm.addTask(text)
                                        quickInput = ""
                                    }
                                },
                                enabled = quickInput.isNotBlank(),
                            ) {
                                AppIcon(
                                    icon = AppIcons.plus,
                                    contentDescription = "Add task",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                        NowTab.Tags -> {
                            FilledIconButton(
                                onClick = {
                                    val text = quickInput.trim()
                                    if (text.isNotEmpty()) {
                                        tagsVm.addTag(text)
                                        quickInput = ""
                                    }
                                },
                                enabled = quickInput.isNotBlank(),
                            ) {
                                AppIcon(
                                    icon = AppIcons.plus,
                                    contentDescription = "Add tag",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                        NowTab.Projects -> {
                            FilledIconButton(
                                onClick = { activeSheet = NowSheet.Project(null) },
                            ) {
                                AppIcon(
                                    icon = AppIcons.plus,
                                    contentDescription = "New project",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                        NowTab.Activities -> Unit
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topPadding),
            ) {
                val tabs = NowTab.entries
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    tabs.forEachIndexed { index, tab ->
                        SegmentedButton(
                            selected = selectedTab == tab,
                            onClick = {
                                selectedTab = tab
                                quickInput = ""
                            },
                            shape = SegmentedButtonDefaults.itemShape(index, tabs.size),
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                    }
                }

                val listPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 12.dp)
                when (selectedTab) {
                    NowTab.Tasks -> TasksTabContent(
                        vm = tasksVm,
                        contentPadding = listPadding,
                        onOpenTask = { activeSheet = NowSheet.Task(it) },
                    )
                    NowTab.Projects -> ProjectsTabContent(
                        vm = projectsVm,
                        contentPadding = listPadding,
                        onOpenProject = { activeSheet = NowSheet.Project(it) },
                    )
                    NowTab.Tags -> TagsTabContent(
                        vm = tagsVm,
                        contentPadding = listPadding,
                        onOpenTag = { activeSheet = NowSheet.Tag(it) },
                    )
                    NowTab.Activities -> ActivitiesTabContent(
                        contentPadding = listPadding,
                    )
                }
            }
        }

        if (activeSheet != null) {
            ModalBottomSheet(
                onDismissRequest = { activeSheet = null },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Box(Modifier.fillMaxHeight(0.92f)) {
                    when (val sheet = activeSheet) {
                        is NowSheet.Task -> TaskEditSheet(
                            taskId = sheet.taskId,
                            onSelectTask = { nextId -> activeSheet = NowSheet.Task(nextId) },
                            onClose = { closeSheet() },
                        )
                        is NowSheet.Project -> ProjectEditSheet(
                            projectId = sheet.projectId,
                            onClose = { closeSheet() },
                        )
                        is NowSheet.Tag -> TagEditSheet(
                            tagName = sheet.tagName,
                            onClose = { closeSheet() },
                        )
                        null -> Box(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}
