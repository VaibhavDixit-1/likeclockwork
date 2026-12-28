package com.likeclockwork.app.ui.shortcuts

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.footer.BottomRightActionRow
import com.likeclockwork.app.ui.form.plain.FormPlainButtonSelection
import com.likeclockwork.app.ui.form.plain.FormPlainPaddingTop
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.shared.db.ShortcutDb
import com.likeclockwork.shared.vm.shortcuts.ShortcutsPickerVm

// todo context menu
// todo new shortcut button

@Composable
fun ShortcutsPickerFs(
    initShortcutsDb: List<ShortcutDb>,
    onDone: (List<ShortcutDb>) -> Unit,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        ShortcutsPickerVm(
            initShortcutsDb = initShortcutsDb,
        )
    }

    Screen {

        val scrollState = rememberLazyListState()

        Header(
            title = state.title,
            scrollState = scrollState,
            actionButton = null,
            cancelButton = HeaderCancelButton(
                text = "Cancel",
                onClick = {
                    navigationLayer.close()
                },
            ),
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f),
            state = scrollState,
        ) {

            item {
                FormPlainPaddingTop()
            }

            state.shortcutsDbSorted.forEachIndexed { idx, shortcutDb ->
                item(key = shortcutDb.id) {
                    FormPlainButtonSelection(
                        title = shortcutDb.name,
                        isSelected = shortcutDb.id in state.selectedIds,
                        isFirst = idx == 0,
                        modifier = Modifier
                            .animateItem(),
                        onClick = {
                            vm.toggleShortcut(shortcutDb)
                        },
                    )
                }
            }
        }

        BottomRightActionRow(
            text = state.doneText,
            onClick = {
                onDone(vm.getSelectedShortcutsDb())
                navigationLayer.close()
            },
        )
    }
}
