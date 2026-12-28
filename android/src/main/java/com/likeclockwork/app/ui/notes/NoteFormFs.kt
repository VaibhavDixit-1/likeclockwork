package com.likeclockwork.app.ui.notes

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.form.button.FormButton
import com.likeclockwork.app.ui.form.FormInput
import com.likeclockwork.app.ui.form.padding.FormPaddingTop
import com.likeclockwork.app.ui.form.padding.FormPaddingBottom
import com.likeclockwork.app.ui.form.padding.FormPaddingSectionSection
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.shared.vm.notes.NoteFormLogic
import com.likeclockwork.shared.vm.notes.NoteFormVm

@Composable
fun NoteFormFs(
    noteFormLogic: NoteFormLogic,
    onDelete: () -> Unit,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        NoteFormVm(
            noteFormLogic = noteFormLogic,
        )
    }

    Screen(
        modifier = Modifier
            .imePadding(),
    ) {

        val scrollState = rememberLazyListState()

        Header(
            title = state.title,
            scrollState = scrollState,
            actionButton = HeaderActionButton(
                text = state.doneText,
                isEnabled = state.isSaveEnabled,
                onClick = {
                    vm.save(
                        dialogsManager = navigationFs,
                        onSuccess = {
                            navigationLayer.close()
                        },
                    )
                },
            ),
            cancelButton = HeaderCancelButton(
                text = "Cancel",
                onClick = {
                    navigationLayer.close()
                },
            )
        )

        LazyColumn(
            state = scrollState,
        ) {

            item {

                FormPaddingTop()

                FormInput(
                    initText = state.text,
                    placeholder = state.textPlaceholder,
                    onChange = { newText ->
                        vm.setText(newText)
                    },
                    isFirst = true,
                    isLast = true,
                    isAutoFocus = true,
                    imeAction = ImeAction.None,
                )

                if (noteFormLogic is NoteFormLogic.EditNote) {
                    FormPaddingSectionSection()
                    FormButton(
                        title = "Delete Note",
                        titleColor = c.red,
                        isFirst = true,
                        isLast = true,
                        onClick = {
                            vm.delete(
                                noteDb = noteFormLogic.noteDb,
                                dialogsManager = navigationFs,
                                onDelete = {
                                    onDelete()
                                    navigationLayer.close()
                                },
                            )
                        },
                    )
                }

                FormPaddingBottom(
                    withNavigation = true,
                )
            }
        }
    }
}
