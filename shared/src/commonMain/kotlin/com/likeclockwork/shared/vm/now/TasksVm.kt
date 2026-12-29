package com.likeclockwork.shared.vm.now

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.TaskDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.vm.Vm

class TasksVm : Vm<TasksVm.State>() {

    data class Row(
        val task: TaskDb,
        val depth: Int,
    )

    data class State(
        val openRows: List<Row>,
        val completedRows: List<Row>,
        val error: String?,
    )

    override val state = MutableStateFlow(
        State(
            openRows = emptyList(),
            completedRows = emptyList(),
            error = null,
        )
    )

    init {
        TaskDb.selectAllNotDeletedFlow()
            .onEach { tasks ->
                state.update {
                    it.copy(
                        openRows = buildOpenRows(tasks),
                        completedRows = tasks
                            .filter { task -> task.isCompleted }
                            .sortedByDescending { task -> task.completed_at ?: 0 }
                            .map { task -> Row(task, 0) },
                    )
                }
            }
            .launchIn(scopeVm())
    }

    fun addTask(title: String) {
        if (title.isBlank())
            return
        launchExIo {
            try {
                TaskDb.insert(title = title)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun setCompleted(row: Row, completed: Boolean) {
        launchExIo {
            try {
                row.task.setCompleted(completed)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun deleteTask(row: Row) {
        launchExIo {
            try {
                row.task.softDelete()
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun clearError() {
        state.update { it.copy(error = null) }
    }

    private suspend fun setError(e: Throwable) {
        onUi {
            state.update { it.copy(error = e.message ?: "Error") }
        }
    }

    private fun buildOpenRows(tasks: List<TaskDb>): List<Row> {
        val open = tasks.filter { task -> !task.isCompleted }
        val allById = tasks.associateBy { it.id }
        val children = open.groupBy { it.parent_id }
        val result = mutableListOf<Row>()
        val visited = mutableSetOf<String>()

        fun add(task: TaskDb, depth: Int) {
            if (!visited.add(task.id))
                return
            result.add(Row(task, depth))
            children[task.id].orEmpty().forEach { child ->
                add(child, depth + 1)
            }
        }

        val roots = open.filter { task ->
            val parent = task.parent_id?.let { allById[it] }
            parent == null || parent.isCompleted
        }
        roots.forEach { task -> add(task, 0) }
        open.forEach { task -> add(task, 0) }
        return result
    }
}
