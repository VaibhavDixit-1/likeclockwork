package com.likeclockwork.shared.vm.notes

import com.likeclockwork.shared.db.NoteDb
import com.likeclockwork.shared.db.NoteFolderDb

sealed class NoteFormLogic {

    data class NewNote(
        val noteFolderDb: NoteFolderDb,
    ) : NoteFormLogic()

    data class EditNote(
        val noteDb: NoteDb,
    ) : NoteFormLogic()
}
