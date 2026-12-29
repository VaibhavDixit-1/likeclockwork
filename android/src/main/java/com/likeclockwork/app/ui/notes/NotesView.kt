package com.likeclockwork.app.ui.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.Divider
import com.likeclockwork.app.ui.ZStack
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.home.HomeScreen__itemHeight
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.db.NoteFolderDb
import com.likeclockwork.shared.vm.notes.NotesVm

@Composable
fun NotesView(
    noteFolderDb: NoteFolderDb,
    hPadding: Dp,
    scrollState: LazyListState,
    withDivider: Boolean,
    modifier: Modifier,
) {

    val (_, state) = rememberVm(noteFolderDb) {
        NotesVm(
            noteFolderDb = noteFolderDb,
        )
    }

    val navigationFs = LocalNavigationFs.current
    val notesUi = state.notesUi.reversed()

    LazyColumn(
        modifier = modifier,
        state = scrollState,
        reverseLayout = true,
    ) {
        notesUi.forEach { noteUi ->
            item {
                ZStack(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            navigationFs.push {
                                NoteFs(
                                    initNoteDb = noteUi.noteDb,
                                )
                            }
                        }
                        .defaultMinSize(minHeight = HomeScreen__itemHeight),
                ) {
                    if (withDivider && (notesUi.last() != noteUi)) {
                        Divider(
                            modifier = Modifier
                                .padding(start = hPadding),
                        )
                    }

                    Text(
                        text = noteUi.text,
                        modifier = Modifier
                            .padding(horizontal = hPadding, vertical = 6.dp),
                        color = c.white,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
