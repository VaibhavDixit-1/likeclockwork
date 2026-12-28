package com.likeclockwork.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.checklists.ChecklistScreen
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIconRef
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.shared.db.ChecklistDb
import com.likeclockwork.shared.db.ShortcutDb
import com.likeclockwork.shared.performUi

private val iconShape = RoundedCornerShape(6.dp)

@Composable
fun TriggersIconsView(
    checklistsDb: List<ChecklistDb>,
    shortcutsDb: List<ShortcutDb>,
) {

    val navigationFs = LocalNavigationFs.current

    if (checklistsDb.isEmpty() && shortcutsDb.isEmpty())
        return

    HStack {
        shortcutsDb.forEach { shortcutDb ->
            IconView(IconType.shortcut) {
                shortcutDb.performUi()
            }
        }
        checklistsDb.forEach { checklistDb ->
            IconView(IconType.checklist) {
                navigationFs.push {
                    ChecklistScreen(
                        checklistDb = checklistDb,
                        withNavigationPadding = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun IconView(
    iconType: IconType,
    onClick: () -> Unit,
) {
    val icon: AppIconRef = when (iconType) {
        IconType.checklist -> AppIcons.checkCircle
        IconType.shortcut -> AppIcons.shortcut
    }
    val color: Color = when (iconType) {
        IconType.checklist -> c.green
        IconType.shortcut -> c.red
    }
    AppIcon(
        icon = icon,
        contentDescription = null,
        tint = color,
        modifier = Modifier
            .padding(start = 8.dp)
            .clip(iconShape)
            .clickable {
                onClick()
            },
        size = 18.dp,
    )
}

private enum class IconType {
    checklist,
    shortcut,
}
