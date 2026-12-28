package com.likeclockwork.app.ui.now

import androidx.compose.runtime.Composable
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.vm.now.TagEditVm
import zone.ien.hig.CupertinoText
import zone.ien.hig.ExperimentalCupertinoApi
import zone.ien.hig.section.items
import zone.ien.hig.section.link
import zone.ien.hig.section.section
import zone.ien.hig.section.sectionTitle
import zone.ien.hig.theme.CupertinoTheme

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun TagEditScreen(
    tagName: String,
    onBack: () -> Unit,
) {
    val (vm, state) = rememberVm(tagName) {
        TagEditVm(tagName)
    }
    val tag = state.tag

    NowScaffold(title = tagName, onBack = onBack) { padding ->
        NowLazyList(padding) {
            val currentActivityId = tag?.activity_id
            val currentProjectId = tag?.project_id
            section(
                title = {
                    CupertinoText(text = "ACTIVITY".sectionTitle())
                },
            ) {
                items(
                    items = state.activities.filter { !it.isArchived },
                    key = { activity -> activity.id },
                ) { activity, rowPadding ->
                    NowActionableRow(
                        title = activity.name,
                        actionLabel = if (currentActivityId == activity.id) "✓" else "",
                        padding = rowPadding,
                        onClick = { vm.mapToActivity(activity.id) },
                    )
                }
            }
            section(
                title = {
                    CupertinoText(text = "PROJECT".sectionTitle())
                },
            ) {
                items(
                    items = state.projects.filter { !it.isArchived },
                    key = { project -> project.id },
                ) { project, rowPadding ->
                    NowActionableRow(
                        title = project.name,
                        actionLabel = if (currentProjectId == project.id) "✓" else "",
                        padding = rowPadding,
                        onClick = { vm.mapToProject(project.id) },
                    )
                }
            }
            if (tag != null && (tag.activity_id != null || tag.project_id != null)) {
                section {
                    link(
                        onClick = { vm.clearMapping() },
                        title = {
                            CupertinoText(
                                text = "Clear Mapping",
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
