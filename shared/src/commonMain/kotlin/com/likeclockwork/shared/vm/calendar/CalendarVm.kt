package com.likeclockwork.shared.vm.calendar

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.db.TaskDb
import com.likeclockwork.shared.vm.Vm

/** Calendar content is made from scheduled tasks and recorded time entries. */
class CalendarVm : Vm<CalendarVm.State>() {

    data class State(
        val tasks: List<TaskDb> = emptyList(),
        /** Ascending by start time; an entry ends when the next entry starts. */
        val intervals: List<IntervalDb> = emptyList(),
    )

    override val state = MutableStateFlow(State())

    init {
        combine(
            TaskDb.selectAllNotDeletedFlow(),
            IntervalDb.selectAscFlow(),
        ) { tasks, intervals ->
            state.update { it.copy(tasks = tasks, intervals = intervals) }
        }.launchIn(scopeVm())
    }
}
