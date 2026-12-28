package com.likeclockwork.shared.vm.notes

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.NoteDb
import com.likeclockwork.shared.onEachExIn
import com.likeclockwork.shared.vm.Vm

class NoteVm(
    noteDb: NoteDb,
) : Vm<NoteVm.State>() {

    data class State(
        val noteDb: NoteDb,
    )

    override val state = MutableStateFlow(
        State(
            noteDb = noteDb,
        )
    )

    init {
        val scopeVm = scopeVm()
        NoteDb.selectAllSortedFlow().onEachExIn(scopeVm) { notesDb ->
            val newNoteDb: NoteDb? =
                notesDb.firstOrNull { it.id == noteDb.id }
            if (newNoteDb != null)
                state.update { it.copy(noteDb = newNoteDb) }
        }
    }
}
