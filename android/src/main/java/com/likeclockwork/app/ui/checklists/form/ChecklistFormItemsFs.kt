package com.likeclockwork.app.ui.checklists.form

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.H_PADDING_HALF
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.SpacerW1
import com.likeclockwork.app.ui.footer.Footer
import com.likeclockwork.app.ui.footer.FooterAddButton
import com.likeclockwork.app.ui.footer.FooterPlainButton
import com.likeclockwork.app.ui.form.sorted.FormSortedList
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.shared.db.ChecklistDb
import com.likeclockwork.shared.db.ChecklistItemDb
import com.likeclockwork.shared.vm.checklists.form.ChecklistFormItemsVm

@Composable
fun ChecklistFormItemsFs(
    checklistDb: ChecklistDb,
    onDelete: () -> Unit,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        ChecklistFormItemsVm(checklistDb = checklistDb)
    }

    Screen {

        val scrollState = rememberLazyListState()

        Header(
            title = state.checklistName,
            scrollState = scrollState,
            actionButton = HeaderActionButton(
                text = "Done",
                isEnabled = true,
                onClick = {
                    val isDoneAllowed = vm.isDoneAllowed(
                        dialogsManager = navigationFs,
                    )
                    if (isDoneAllowed) {
                        navigationLayer.close()
                    }
                },
            ),
            cancelButton = HeaderCancelButton(
                text = "Close",
                onClick = {
                    navigationLayer.close()
                },
            ),
        )

        fun openChecklistFormItemFs(checklistItemDb: ChecklistItemDb) {
            navigationFs.push {
                ChecklistFormItemFs(
                    checklistDb = checklistDb,
                    checklistItemDb = checklistItemDb,
                )
            }
        }

        FormSortedList(
            items = state.checklistItemsUi,
            itemId = { it.checklistItemDb.id },
            itemTitle = { it.text },
            onItemClick = { checklistItemUi ->
                openChecklistFormItemFs(checklistItemUi.checklistItemDb)
            },
            onItemLongClick = { checklistItemUi ->
                openChecklistFormItemFs(checklistItemUi.checklistItemDb)
            },
            scrollState = scrollState,
            modifier = Modifier
                .weight(1f),
            onMove = { fromIdx, toIdx ->
                vm.moveAndroidLocal(fromIdx, toIdx)
            },
            onFinish = {
                vm.moveAndroidSync()
            },
            onItemDelete = { itemUi ->
                vm.deleteItemWithConfirmation(
                    itemDb = itemUi.checklistItemDb,
                    dialogsManager = navigationFs,
                )
            },
        )

        Footer(
            scrollState = scrollState,
            contentModifier = Modifier
                .padding(horizontal = H_PADDING_HALF),
        ) {
            FooterAddButton(
                text = state.newItemText,
                onClick = {
                    navigationFs.push {
                        ChecklistFormItemFs(
                            checklistDb = checklistDb,
                            checklistItemDb = null,
                        )
                    }
                },
            )
            SpacerW1()
            FooterPlainButton(
                text = "Settings",
                color = c.blue,
                onClick = {
                    navigationFs.push {
                        ChecklistFormFs(
                            checklistDb = checklistDb,
                            onSave = {},
                            onDelete = {
                                onDelete()
                                navigationLayer.close()
                            },
                        )
                    }
                },
            )
        }
    }
}
