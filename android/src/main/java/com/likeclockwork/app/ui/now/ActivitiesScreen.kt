package com.likeclockwork.app.ui.now

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.vm.now.ActivitiesVm
import zone.ien.hig.CupertinoText
import zone.ien.hig.ExperimentalCupertinoApi
import zone.ien.hig.section.items
import zone.ien.hig.section.section
import zone.ien.hig.section.sectionTitle
import zone.ien.hig.theme.CupertinoTheme

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun ActivitiesScreen(
    onBack: () -> Unit,
) {
    val (vm, state) = rememberVm {
        ActivitiesVm()
    }
    val activeActivities = state.activities.filter { !it.isArchived }
    val archivedActivities = state.activities.filter { it.isArchived }

    NowScaffold(title = "Activities", onBack = onBack) { padding ->
        NowLazyList(padding) {
            section(
                title = {
                    CupertinoText(text = "ACTIVE".sectionTitle())
                },
            ) {
                items(
                    items = activeActivities,
                    key = { activity -> activity.id },
                ) { activity, rowPadding ->
                    NowActionableRow(
                        title = activity.name,
                        actionLabel = if (activity.isOther) "System" else "Archive",
                        padding = rowPadding,
                        enabled = !activity.isOther,
                        onClick = { vm.archive(activity) },
                    )
                }
                if (activeActivities.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(it),
                        ) {
                            CupertinoText(
                                text = "No active activities",
                                color = CupertinoTheme.colorScheme.secondaryLabel,
                            )
                        }
                    }
                }
            }
            if (archivedActivities.isNotEmpty()) {
                section(
                    title = {
                        CupertinoText(text = "ARCHIVED".sectionTitle())
                    },
                ) {
                    items(
                        items = archivedActivities,
                        key = { activity -> "archived_${activity.id}" },
                    ) { activity, rowPadding ->
                        NowActionableRow(
                            title = activity.name,
                            actionLabel = "Unarchive",
                            padding = rowPadding,
                            onClick = { vm.unarchive(activity) },
                        )
                    }
                }
            }
            val error = state.error
            if (error != null) {
                section {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(it),
                        ) {
                            CupertinoText(
                                text = error,
                                color = CupertinoTheme.colorScheme.accent,
                            )
                        }
                    }
                }
            }
        }
    }
}
