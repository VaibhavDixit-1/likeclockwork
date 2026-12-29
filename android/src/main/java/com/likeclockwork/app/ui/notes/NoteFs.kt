package com.likeclockwork.app.ui.notes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.H_PADDING
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.header.HeaderSecondaryButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.shared.db.NoteDb
import com.likeclockwork.shared.vm.notes.NoteFormLogic
import com.likeclockwork.shared.vm.notes.NoteVm

@Composable
fun NoteFs(
    initNoteDb: NoteDb,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (_, state) = rememberVm {
        NoteVm(
            noteDb = initNoteDb,
        )
    }

    Screen {

        val scrollState = rememberLazyListState()

        Header(
            title = "Note",
            scrollState = scrollState,
            actionButton = null,
            cancelButton = HeaderCancelButton(
                text = "Close",
                onClick = {
                    navigationLayer.close()
                },
            ),
            secondaryButtons = listOf(
                HeaderSecondaryButton(
                    text = "Edit",
                    onClick = {
                        navigationFs.push {
                            NoteFormFs(
                                noteFormLogic = NoteFormLogic.EditNote(
                                    noteDb = state.noteDb,
                                ),
                                onDelete = {
                                    navigationLayer.close()
                                },
                            )
                        }
                    },
                )
            ),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            state = scrollState,
            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = 12.dp,
            ),
        ) {
            item {
                Text(
                    text = state.noteDb.text,
                    modifier = Modifier
                        .padding(horizontal = H_PADDING),
                    color = c.text,
                )
            }
        }
    }
}
