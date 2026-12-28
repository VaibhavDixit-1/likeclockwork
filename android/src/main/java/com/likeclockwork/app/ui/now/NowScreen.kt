package com.likeclockwork.app.ui.now

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import zone.ien.hig.CupertinoText
import zone.ien.hig.ExperimentalCupertinoApi
import zone.ien.hig.section.link
import zone.ien.hig.section.section
import zone.ien.hig.section.sectionTitle
import zone.ien.hig.theme.CupertinoTheme
import zone.ien.hig.theme.darkColorScheme

private sealed interface NowPage {
    data object Root : NowPage
    data object Tasks : NowPage
    data class TaskEdit(val taskId: String) : NowPage
    data object Projects : NowPage
    data class ProjectEdit(val projectId: String?) : NowPage
    data object Activities : NowPage
    data object Tags : NowPage
    data class TagEdit(val tagName: String) : NowPage
}

private fun NowPage.parent(): NowPage? = when (this) {
    NowPage.Root -> null
    NowPage.Tasks -> NowPage.Root
    is NowPage.TaskEdit -> NowPage.Tasks
    NowPage.Projects -> NowPage.Root
    is NowPage.ProjectEdit -> NowPage.Projects
    NowPage.Activities -> NowPage.Root
    NowPage.Tags -> NowPage.Root
    is NowPage.TagEdit -> NowPage.Tags
}

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun NowScreen() {
    val navigationLayer = LocalNavigationLayer.current
    var page by remember { mutableStateOf<NowPage>(NowPage.Root) }

    fun back() {
        val parent = page.parent()
        if (parent == null) navigationLayer.close() else page = parent
    }

    BackHandler {
        back()
    }

    CupertinoTheme(colorScheme = darkColorScheme()) {
        when (val current = page) {
            NowPage.Root -> NowRootScreen(
                onBack = { navigationLayer.close() },
                onOpen = { page = it },
            )
            NowPage.Tasks -> TasksScreen(
                onBack = { page = NowPage.Root },
                onOpenTask = { taskId -> page = NowPage.TaskEdit(taskId) },
            )
            is NowPage.TaskEdit -> TaskEditScreen(
                taskId = current.taskId,
                onBack = { page = NowPage.Tasks },
            )
            NowPage.Projects -> ProjectsScreen(
                onBack = { page = NowPage.Root },
                onOpenProject = { projectId -> page = NowPage.ProjectEdit(projectId) },
                onNewProject = { page = NowPage.ProjectEdit(null) },
            )
            is NowPage.ProjectEdit -> ProjectEditScreen(
                projectId = current.projectId,
                onBack = { page = NowPage.Projects },
            )
            NowPage.Activities -> ActivitiesScreen(
                onBack = { page = NowPage.Root },
            )
            NowPage.Tags -> TagsScreen(
                onBack = { page = NowPage.Root },
                onOpenTag = { tagName -> page = NowPage.TagEdit(tagName) },
            )
            is NowPage.TagEdit -> TagEditScreen(
                tagName = current.tagName,
                onBack = { page = NowPage.Tags },
            )
        }
    }
}

@OptIn(ExperimentalCupertinoApi::class)
@Composable
private fun NowRootScreen(
    onBack: () -> Unit,
    onOpen: (NowPage) -> Unit,
) {
    NowScaffold(title = "Now", onBack = onBack) { padding ->
        NowLazyList(padding) {
            section(
                title = {
                    CupertinoText(text = "PLAN".sectionTitle())
                },
            ) {
                link(
                    onClick = { onOpen(NowPage.Tasks) },
                    title = { CupertinoText(text = "Tasks") },
                )
                link(
                    onClick = { onOpen(NowPage.Projects) },
                    title = { CupertinoText(text = "Projects") },
                )
            }
            section(
                title = {
                    CupertinoText(text = "ORGANIZE".sectionTitle())
                },
            ) {
                link(
                    onClick = { onOpen(NowPage.Tags) },
                    title = { CupertinoText(text = "Tags") },
                )
                link(
                    onClick = { onOpen(NowPage.Activities) },
                    title = { CupertinoText(text = "Activities") },
                )
            }
        }
    }
}
