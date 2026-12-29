package com.likeclockwork.app.ui.now

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.likeclockwork.shared.textFeatures
import com.likeclockwork.shared.vm.now.ProjectsVm

@Composable
fun ProjectsTabContent(
    vm: ProjectsVm,
    contentPadding: PaddingValues,
    onOpenProject: (String) -> Unit,
) {
    val state by vm.state.collectAsState()
    val activitiesById = state.activities.associateBy { it.id }
    val active = state.projects.filter { !it.isArchived }
    val archived = state.projects.filter { it.isArchived }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        nowErrorSection(state.error, vm::clearError)

        if (active.isNotEmpty()) {
            item { NowSectionHeader("Active") }
            itemsIndexed(active, key = { _, project -> project.id }) { index, project ->
                val activityName = activitiesById[project.activity_id]
                    ?.name?.textFeatures()?.textNoFeatures
                Column {
                    if (index > 0) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                    NowNavRow(
                        title = project.name,
                        caption = listOfNotNull(activityName, project.due_date)
                            .joinToString(" · ").ifEmpty { null },
                        onClick = { onOpenProject(project.id) },
                    )
                }
            }
        }

        if (archived.isNotEmpty()) {
            item { NowSectionHeader("Archived") }
            itemsIndexed(archived, key = { _, project -> project.id }) { index, project ->
                val activityName = activitiesById[project.activity_id]
                    ?.name?.textFeatures()?.textNoFeatures
                Column {
                    if (index > 0) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                    NowNavRow(
                        title = project.name,
                        caption = listOfNotNull(activityName, project.due_date)
                            .joinToString(" · ").ifEmpty { null },
                        onClick = { onOpenProject(project.id) },
                    )
                }
            }
        }

        if (state.projects.isEmpty()) {
            item {
                Text(
                    text = "No projects yet. Tap + below to create one.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
