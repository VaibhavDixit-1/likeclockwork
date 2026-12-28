package com.likeclockwork.app.ui.notes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.H_PADDING
import com.likeclockwork.app.ui.H_PADDING_HALF
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.SpacerW1
import com.likeclockwork.app.ui.footer.Footer
import com.likeclockwork.app.ui.footer.FooterAddButton
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.header.HeaderSecondaryButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.note_folder.NoteFolderFormFs
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.db.NoteFolderDb
import com.likeclockwork.shared.vm.notes.NoteFormLogic
import com.likeclockwork.shared.vm.notes.NotesScreenVm

@Composable
fun NotesScreenFs(
    noteFolderDb: NoteFolderDb,
) {
    val (_, state) = rememberVm {
        NotesScreenVm(noteFolderDb)
    }

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    Screen {

        val scrollState = rememberLazyListState()

        Header(
            title = state.title,
            scrollState = scrollState,
            actionButton = null,
            cancelButton = HeaderCancelButton(
                text = "Back",
                onClick = {
                    navigationLayer.close()
                },
            ),
            secondaryButtons = listOf(
                HeaderSecondaryButton(
                    text = "Settings",
                    onClick = {
                        navigationFs.push {
                            NoteFolderFormFs(
                                noteFolderDb = noteFolderDb,
                                onDelete = {
                                    navigationLayer.close()
                                },
                            )
                        }
                    },
                )
            ),
        )

        NotesView(
            noteFolderDb = noteFolderDb,
            hPadding = H_PADDING,
            scrollState = scrollState,
            withDivider = true,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        Footer(
            scrollState = scrollState,
            contentModifier = Modifier
                .padding(horizontal = H_PADDING_HALF),
        ) {

            FooterAddButton(
                text = "New Note",
                onClick = {
                    navigationFs.push {
                        NoteFormFs(
                            noteFormLogic = NoteFormLogic.NewNote(
                                noteFolderDb = noteFolderDb,
                            ),
                            onDelete = {},
                        )
                    }
                },
            )

            SpacerW1()
        }
    }
}
