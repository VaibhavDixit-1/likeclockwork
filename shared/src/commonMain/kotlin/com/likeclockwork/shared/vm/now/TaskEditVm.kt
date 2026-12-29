package com.likeclockwork.shared.vm.now

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.db.SectionDb
import com.likeclockwork.shared.db.TagDb
import com.likeclockwork.shared.db.TaskChecklistItemDb
import com.likeclockwork.shared.db.TaskDb
import com.likeclockwork.shared.db.TaskListDb
import com.likeclockwork.shared.db.TaskTagDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.textFeatures
import com.likeclockwork.shared.vm.Vm
import com.likeclockwork.shared.vm.history.form.HistoryFormUtils

class TaskEditVm(
    private val taskId: String,
) : Vm<TaskEditVm.State>() {

    data class IntervalOption(
        val intervalDb: IntervalDb,
        val title: String,
        val subtitle: String,
        val isRunning: Boolean,
        val isAttached: Boolean,
    )

    data class State(
        val isLoading: Boolean,
        val task: TaskDb?,
        val lists: List<TaskListDb>,
        val sections: List<SectionDb>,
        val subtasks: List<TaskDb>,
        val checklistItems: List<TaskChecklistItemDb>,
        val tags: List<String>,
        val availableTags: List<String>,
        val intervals: List<IntervalOption>,
        val error: String?,
    )

    override val state = MutableStateFlow(
        State(
            isLoading = true,
            task = null,
            lists = emptyList(),
            sections = emptyList(),
            subtasks = emptyList(),
            checklistItems = emptyList(),
            tags = emptyList(),
            availableTags = emptyList(),
            intervals = emptyList(),
            error = null,
        )
    )

    init {
        val coreFlow = combine(
            TaskDb.selectAllNotDeletedFlow(),
            TaskTagDb.selectForTaskFlow(taskId),
            TagDb.selectAllFlow(),
            IntervalDb.selectDescFlow(limit = 50),
        ) { tasks, tags, allTags, intervals ->
            Quad(tasks, tags, allTags, intervals)
        }
        combine(
            coreFlow,
            TaskListDb.selectAllFlow(),
            SectionDb.selectAllFlow(),
            TaskChecklistItemDb.selectByTaskIdFlow(taskId),
        ) { (tasks, tags, allTags, intervals), lists, sections, checklistItems ->
            val task = tasks.firstOrNull { it.id == taskId }
            val subtasks = tasks
                .filter { it.parent_id == taskId }
                .sortedWith(compareBy({ it.sort_order }, { it.created_at }, { it.id }))
            val attachedSet = tags.toSet()
            val availableTags = allTags.map { it.name }.filter { it !in attachedSet }
            val intervalsUi = intervals.mapIndexed { index, interval ->
                val activityName = interval.selectActivityDbCached().name.textFeatures().textNoFeatures
                val note = interval.noteOrActivityName()
                IntervalOption(
                    intervalDb = interval,
                    title = if (index == 0) "Running · $note" else "${HistoryFormUtils.makeTimeNote(interval.time, withToday = true)} · $note",
                    subtitle = activityName,
                    isRunning = index == 0,
                    isAttached = interval.task_id == taskId,
                )
            }
            State(
                isLoading = false,
                task = task,
                lists = lists,
                sections = sections,
                subtasks = subtasks,
                checklistItems = checklistItems,
                tags = tags,
                availableTags = availableTags,
                intervals = intervalsUi,
                error = state.value.error,
            )
        }
            .onEach { state.value = it }
            .launchIn(scopeVm())
    }

    private data class Quad<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
    )

    fun updateTask(
        title: String,
        notes: String,
        dueDate: String?,
        endDate: String?,
        priority: Int,
    ) {
        val task = state.value.task ?: return
        launchExIo {
            try {
                task.updateTitle(title)
                task.updateNotes(notes.ifBlank { null })
                task.updateDueDate(dueDate)
                task.updateEndDate(endDate)
                task.updatePriority(priority)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun updateListSection(listId: String, sectionId: String?) {
        val task = state.value.task ?: return
        launchExIo {
            try {
                task.updateListSection(listId, sectionId)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun addChecklistItem(title: String) {
        if (title.isBlank())
            return
        launchExIo {
            try {
                TaskChecklistItemDb.insert(
                    taskId = taskId,
                    title = title,
                    sortOrder = state.value.checklistItems.size,
                )
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun toggleChecklistItem(item: TaskChecklistItemDb) {
        launchExIo {
            try {
                item.toggleCompleted()
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun deleteChecklistItem(item: TaskChecklistItemDb) {
        launchExIo {
            try {
                item.delete()
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun addSubtask(title: String) {
        if (title.isBlank())
            return
        launchExIo {
            try {
                TaskDb.insert(
                    title = title,
                    parentId = taskId,
                )
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun setSubtaskCompleted(subtask: TaskDb, completed: Boolean) {
        launchExIo {
            try {
                subtask.setCompleted(completed)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun addTag(tag: String) {
        if (tag.isBlank())
            return
        launchExIo {
            try {
                TaskTagDb.addTag(taskId, tag)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun removeTag(tag: String) {
        launchExIo {
            try {
                TaskTagDb.removeTag(taskId, tag)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun attach(intervalId: Int) {
        launchExIo {
            try {
                IntervalDb.selectByIdOrNull(intervalId)?.updateTask(taskId)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun detach(intervalId: Int) {
        launchExIo {
            try {
                val intervalDb = IntervalDb.selectByIdOrNull(intervalId) ?: return@launchExIo
                if (intervalDb.task_id == taskId)
                    intervalDb.updateTask(null)
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun deleteTask() {
        val task = state.value.task ?: return
        launchExIo {
            try {
                task.softDelete()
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
}
