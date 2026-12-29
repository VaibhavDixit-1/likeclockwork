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
import com.likeclockwork.shared.vm.now.TagsVm

@Composable
fun TagsTabContent(
    vm: TagsVm,
    contentPadding: PaddingValues,
    onOpenTag: (String) -> Unit,
) {
    val state by vm.state.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        nowErrorSection(state.error, vm::clearError)

        item { NowSectionHeader("Tags") }
        if (state.tags.isEmpty()) {
            item {
                Text(
                    text = "No tags yet. Add one below.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            itemsIndexed(state.tags, key = { _, row -> row.tag.name }) { index, row ->
                val countLabel = if (row.taskCount == 1) "1 task" else "${row.taskCount} tasks"
                Column {
                    if (index > 0) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                    NowNavRow(
                        title = "#${row.tag.name}",
                        caption = "${row.mapping} · $countLabel",
                        onClick = { onOpenTag(row.tag.name) },
                    )
                }
            }
        }
    }
}
