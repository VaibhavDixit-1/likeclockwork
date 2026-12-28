package com.likeclockwork.app.ui.now

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.db.ProjectDb
import com.likeclockwork.shared.vm.now.ProjectsVm
import zone.ien.hig.CupertinoText
import zone.ien.hig.ExperimentalCupertinoApi
import zone.ien.hig.section.items
import zone.ien.hig.section.section
import zone.ien.hig.section.sectionTitle
import zone.ien.hig.theme.CupertinoTheme

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun ProjectsScreen(
    onBack: () -> Unit,
    onOpenProject: (String) -> Unit,
    onNewProject: () -> Unit,
) {
    val (_, state) = rememberVm {
        ProjectsVm()
    }
    val activitiesById = state.activities.associateBy { it.id }

    fun caption(project: ProjectDb): String {
        val activityName = project.activity_id?.let { activitiesById[it]?.name } ?: "No activity"
        val due = project.due_date?.let { "due $it" } ?: "no due date"
        return "$activityName · $due"
    }

    NowScaffold(
        title = "Projects",
        onBack = onBack,
        actionTitle = "New",
        onAction = onNewProject,
    ) { padding ->
        NowLazyList(padding) {
            val activeProjects = state.projects.filter { !it.isArchived }
            val archivedProjects = state.projects.filter { it.isArchived }
            section(
                title = {
                    CupertinoText(text = "ACTIVE".sectionTitle())
                },
            ) {
                items(
                    items = activeProjects,
                    key = { project -> project.id },
                ) { project, rowPadding ->
                    NowNavRow(
                        title = project.name,
                        caption = caption(project),
                        padding = rowPadding,
                        onClick = { onOpenProject(project.id) },
                    )
                }
                if (activeProjects.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(it),
                        ) {
                            CupertinoText(
                                text = "No active projects",
                                color = CupertinoTheme.colorScheme.secondaryLabel,
                            )
                        }
                    }
                }
            }
            if (archivedProjects.isNotEmpty()) {
                section(
                    title = {
                        CupertinoText(text = "ARCHIVED".sectionTitle())
                    },
                ) {
                    items(
                        items = archivedProjects,
                        key = { project -> "archived_${project.id}" },
                    ) { project, rowPadding ->
                        NowNavRow(
                            title = project.name,
                            caption = caption(project),
                            padding = rowPadding,
                            onClick = { onOpenProject(project.id) },
                        )
                    }
                }
            }
        }
    }
}
