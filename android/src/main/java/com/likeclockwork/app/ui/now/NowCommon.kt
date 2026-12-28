package com.likeclockwork.app.ui.now

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import zone.ien.hig.CupertinoCheckBox
import zone.ien.hig.CupertinoScaffold
import zone.ien.hig.CupertinoText
import zone.ien.hig.CupertinoTopAppBar
import zone.ien.hig.ExperimentalCupertinoApi
import com.likeclockwork.shared.UnixTime
import zone.ien.hig.theme.CupertinoTheme

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun NowScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actionTitle: String? = null,
    actionEnabled: Boolean = true,
    onAction: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    CupertinoScaffold(
        topBar = {
            CupertinoTopAppBar(
                title = {
                    CupertinoText(
                        text = title,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        CupertinoText(
                            text = "Back",
                            modifier = Modifier
                                .clickable(onClick = onBack)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            color = CupertinoTheme.colorScheme.accent,
                        )
                    }
                },
                actions = {
                    if (actionTitle != null && onAction != null) {
                        CupertinoText(
                            text = actionTitle,
                            modifier = Modifier
                                .clickable(enabled = actionEnabled, onClick = onAction)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            color = if (actionEnabled)
                                CupertinoTheme.colorScheme.accent
                            else
                                CupertinoTheme.colorScheme.tertiaryLabel,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
            )
        },
    ) { padding ->
        content(padding)
    }
}

fun dateStringForLocalDay(localDay: Int): String {
    val unixTime = UnixTime.byLocalDay(localDay)
    return listOf(
        unixTime.year().toString().padStart(4, '0'),
        unixTime.month().toString().padStart(2, '0'),
        unixTime.dayOfMonth().toString().padStart(2, '0'),
    ).joinToString("-")
}

@Composable
fun NowLazyList(
    padding: PaddingValues,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(bottom = 24.dp),
        content = content,
    )
}

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun NowNavRow(
    title: String,
    caption: String? = null,
    padding: PaddingValues = PaddingValues(),
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(padding)
            .padding(top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            CupertinoText(
                text = title,
                color = if (enabled) CupertinoTheme.colorScheme.label else CupertinoTheme.colorScheme.secondaryLabel,
            )
            if (caption != null) {
                CupertinoText(
                    text = caption,
                    color = CupertinoTheme.colorScheme.secondaryLabel,
                )
            }
        }
        CupertinoText(
            text = "›",
            color = CupertinoTheme.colorScheme.tertiaryLabel,
        )
    }
}

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun NowActionableRow(
    title: String,
    caption: String? = null,
    actionLabel: String,
    padding: PaddingValues = PaddingValues(),
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(padding)
            .padding(top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            CupertinoText(
                text = title,
                color = if (enabled) CupertinoTheme.colorScheme.label else CupertinoTheme.colorScheme.secondaryLabel,
            )
            if (caption != null) {
                CupertinoText(
                    text = caption,
                    color = CupertinoTheme.colorScheme.secondaryLabel,
                )
            }
        }
        CupertinoText(
            text = actionLabel,
            color = if (enabled) CupertinoTheme.colorScheme.accent else CupertinoTheme.colorScheme.tertiaryLabel,
        )
    }
}

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun NowTagRow(
    tag: String,
    padding: PaddingValues = PaddingValues(),
    onRemove: () -> Unit,
) {
    NowActionableRow(
        title = tag,
        actionLabel = "Remove",
        padding = padding,
        onClick = onRemove,
    )
}

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun NowCheckRow(
    title: String,
    checked: Boolean,
    depth: Int = 0,
    padding: PaddingValues = PaddingValues(),
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(padding)
            .padding(
                start = (depth * 20).dp,
                end = 0.dp,
                top = 6.dp,
                bottom = 6.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CupertinoCheckBox(
            checked = checked,
            onCheckedChange = null,
        )
        CupertinoText(
            text = title,
            modifier = Modifier.padding(start = 12.dp),
            color = if (checked) CupertinoTheme.colorScheme.tertiaryLabel else CupertinoTheme.colorScheme.label,
        )
    }
}

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun NowTaskRow(
    title: String,
    checked: Boolean,
    depth: Int = 0,
    padding: PaddingValues = PaddingValues(),
    onToggle: (Boolean) -> Unit,
    onOpen: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(padding)
            .padding(
                start = (depth * 20).dp,
                end = 0.dp,
                top = 2.dp,
                bottom = 2.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CupertinoCheckBox(
            checked = checked,
            onCheckedChange = onToggle,
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onOpen)
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
        ) {
            CupertinoText(
                text = title,
                color = if (checked) CupertinoTheme.colorScheme.tertiaryLabel else CupertinoTheme.colorScheme.label,
            )
        }
    }
}

@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun NowAttachRow(
    title: String,
    subtitle: String,
    attached: Boolean,
    padding: PaddingValues = PaddingValues(),
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(padding)
            .padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            CupertinoText(text = title)
            CupertinoText(
                text = subtitle,
                color = CupertinoTheme.colorScheme.secondaryLabel,
            )
        }
        if (attached) {
            CupertinoText(
                text = "Attached",
                color = CupertinoTheme.colorScheme.accent,
            )
        }
    }
}
