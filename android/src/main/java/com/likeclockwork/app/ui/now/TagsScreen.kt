package com.likeclockwork.app.ui.now

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.vm.now.TagsVm
import zone.ien.hig.CupertinoText
import zone.ien.hig.ExperimentalCupertinoApi
import zone.ien.hig.section.items
import zone.ien.hig.section.section
import zone.ien.hig.section.sectionTitle
import zone.ien.hig.theme.CupertinoTheme

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun TagsScreen(
    onBack: () -> Unit,
    onOpenTag: (String) -> Unit,
) {
    val (_, state) = rememberVm {
        TagsVm()
    }

    NowScaffold(title = "Tags", onBack = onBack) { padding ->
        NowLazyList(padding) {
            section(
                title = {
                    CupertinoText(text = "MAPPING".sectionTitle())
                },
                caption = {
                    CupertinoText(
                        text = "Map a tag to an activity or a project",
                        color = CupertinoTheme.colorScheme.secondaryLabel,
                    )
                },
            ) {
                items(
                    items = state.tags,
                    key = { row -> row.tag.name },
                ) { row, rowPadding ->
                    NowNavRow(
                        title = row.tag.name,
                        caption = row.mapping,
                        padding = rowPadding,
                        onClick = { onOpenTag(row.tag.name) },
                    )
                }
                if (state.tags.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(it),
                        ) {
                            CupertinoText(
                                text = "Add a tag to a task first",
                                color = CupertinoTheme.colorScheme.secondaryLabel,
                            )
                        }
                    }
                }
            }
        }
    }
}
