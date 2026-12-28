package com.likeclockwork.app.ui.checklists

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.H_PADDING_HALF
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.checklists.form.ChecklistFormFs
import com.likeclockwork.app.ui.checklists.form.ChecklistFormItemsFs
import com.likeclockwork.app.ui.footer.Footer
import com.likeclockwork.app.ui.footer.FooterAddButton
import com.likeclockwork.app.ui.footer.BottomRightActionButton
import com.likeclockwork.app.ui.form.plain.FormPlainButtonSelection
import com.likeclockwork.app.ui.form.plain.FormPlainPaddingTop
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.SpacerW1
import com.likeclockwork.shared.db.ChecklistDb
import com.likeclockwork.shared.vm.checklists.ChecklistsPickerVm

// todo context menu

@Composable
fun ChecklistsPickerFs(
    initChecklistsDb: List<ChecklistDb>,
    onDone: (List<ChecklistDb>) -> Unit,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        ChecklistsPickerVm(
            initChecklistsDb = initChecklistsDb,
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

            state.checklistsDbSorted.forEachIndexed { idx, checklistDb ->
                item(key = checklistDb.id) {
                    FormPlainButtonSelection(
                        title = checklistDb.name,
                        isSelected = checklistDb.id in state.selectedIds,
                        isFirst = idx == 0,
                        modifier = Modifier
                            .animateItem(),
                        onClick = {
                            vm.toggleChecklist(checklistDb)
                        },
                    )
                }
            }
        }

        Footer(
            scrollState = scrollState,
            contentModifier = Modifier
                .padding(horizontal = H_PADDING_HALF),
        ) {
            FooterAddButton(
                text = state.newChecklistText,
                onClick = {
                    navigationFs.push {
                        ChecklistFormFs(
                            checklistDb = null,
                            onSave = { newChecklistDb ->
                                vm.addSelectedId(id = newChecklistDb.id)
                                navigationFs.push {
                                    ChecklistFormItemsFs(
                                        checklistDb = newChecklistDb,
                                        onDelete = {},
                                    )
                                }
                            },
                            onDelete = {},
                        )
                    }
                },
            )
            SpacerW1()
            BottomRightActionButton(
                text = state.doneText,
                onClick = {
                    onDone(vm.getSelectedChecklistsDb())
                    navigationLayer.close()
                },
            )
        }
    }
}
