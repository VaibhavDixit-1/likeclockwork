package com.likeclockwork.shared.db

import dbsq.TaskSq
import kotlinx.coroutines.flow.Flow
import com.likeclockwork.shared.time

data class TaskDb(
    val id: String,
    val list_id: String,
    val section_id: String?,
    val parent_id: String?,
    val title: String,
    val notes: String?,
    val priority: Int,
    val due_date: String?,
    val due_time: String?,
    val end_date: String?,
    val end_time: String?,
    val time_zone: String?,
    val repeat: String?,
    val reminders: String?,
    val sort_order: Int,
    val completed_at: Int?,
    val wont_do_at: Int?,
    val deleted_at: Int?,
    val created_at: Int,
    val modified_at: Int,
    val activity_id: Int?,
    val timer_seconds: Int,
) {

    val isCompleted: Boolean
        get() = completed_at != null

    companion object {

        suspend fun selectAllNotDeleted(): List<TaskDb> = dbIo {
            db.taskQueries.selectNotDeleted().asList { toDb() }
        }

        suspend fun selectAllIncludingDeleted(): List<TaskDb> = dbIo {
            db.taskQueries.selectAll().asList { toDb() }
        }

        suspend fun upsertFromSync(task: TaskDb): Unit = dbIo {
            val existing = db.taskQueries.selectById(task.id).executeAsOneOrNull()
            if (existing == null) {
                db.taskQueries.insert(task.toSq())
            } else {
                db.taskQueries.updateById(
                    list_id = task.list_id,
                    section_id = task.section_id,
                    parent_id = task.parent_id,
                    title = task.title,
                    notes = task.notes,
                    priority = task.priority,
                    due_date = task.due_date,
                    due_time = task.due_time,
                    end_date = task.end_date,
                    end_time = task.end_time,
                    time_zone = task.time_zone,
                    repeat = task.repeat,
                    reminders = task.reminders,
                    sort_order = task.sort_order,
                    completed_at = task.completed_at,
                    wont_do_at = task.wont_do_at,
                    deleted_at = task.deleted_at,
                    modified_at = task.modified_at,
                    activity_id = task.activity_id,
                    timer_seconds = task.timer_seconds,
                    id = task.id,
                )
            }
        }

        fun selectAllNotDeletedFlow(): Flow<List<TaskDb>> =
            db.taskQueries.selectNotDeleted().asListFlow { toDb() }

        suspend fun selectByIdOrNull(id: String): TaskDb? = dbIo {
            db.taskQueries.selectById(id).executeAsOneOrNull()?.toDb()
        }

        suspend fun insert(
            title: String,
            notes: String? = null,
            parentId: String? = null,
            listId: String? = null,
            sectionId: String? = null,
            priority: Int = 0,
            dueDate: String? = null,
            dueTime: String? = null,
            endDate: String? = null,
            endTime: String? = null,
            activityId: Int? = null,
        ): TaskDb = dbIo {
            val now: Int = time()
            val taskDb = TaskDb(
                id = newDbId(),
                list_id = listId ?: TaskListDb.ensureInbox().id,
                section_id = sectionId,
                parent_id = parentId,
                title = validateDbName(title),
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                priority = priority,
                due_date = normalizeDate(dueDate),
                due_time = dueTime?.trim()?.takeIf { it.isNotEmpty() },
                end_date = normalizeDate(endDate),
                end_time = endTime?.trim()?.takeIf { it.isNotEmpty() },
                time_zone = null,
                repeat = null,
                reminders = null,
                sort_order = now,
                completed_at = null,
                wont_do_at = null,
                deleted_at = null,
                created_at = now,
                modified_at = now,
                activity_id = activityId,
                timer_seconds = 0,
            )
            db.taskQueries.insert(taskDb.toSq())
            taskDb
        }
    }

    suspend fun updateTitle(title: String): Unit = dbIo {
        db.taskQueries.updateTitleById(title = validateDbName(title), modified_at = time(), id = id)
    }

    suspend fun updateNotes(notes: String?): Unit = dbIo {
        db.taskQueries.updateNotesById(
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            modified_at = time(),
            id = id,
        )
    }

    suspend fun updateDueDate(dueDate: String?): Unit = dbIo {
        db.taskQueries.updateDueDateById(
            due_date = normalizeDate(dueDate),
            modified_at = time(),
            id = id,
        )
    }

    suspend fun updateEndDate(endDate: String?): Unit = dbIo {
        db.taskQueries.updateEndDateById(
            end_date = normalizeDate(endDate),
            modified_at = time(),
            id = id,
        )
    }

    suspend fun updatePriority(priority: Int): Unit = dbIo {
        db.taskQueries.updatePriorityById(
            priority = priority,
            modified_at = time(),
            id = id,
        )
    }

    suspend fun updateListSection(listId: String, sectionId: String?): Unit = dbIo {
        db.taskQueries.updateListSectionById(
            list_id = listId,
            section_id = sectionId,
            modified_at = time(),
            id = id,
        )
    }

    suspend fun setCompleted(completed: Boolean): Unit = dbIo {
        db.taskQueries.updateCompletedAtById(
            completed_at = if (completed) time() else null,
            modified_at = time(),
            id = id,
        )
    }

    suspend fun softDelete(): Unit = dbIo {
        db.taskQueries.updateDeletedAtById(deleted_at = time(), modified_at = time(), id = id)
    }
}

private fun TaskDb.toSq() = TaskSq(
    id = id,
    list_id = list_id,
    section_id = section_id,
    parent_id = parent_id,
    title = title,
    notes = notes,
    priority = priority,
    due_date = due_date,
    due_time = due_time,
    end_date = end_date,
    end_time = end_time,
    time_zone = time_zone,
    repeat = repeat,
    reminders = reminders,
    sort_order = sort_order,
    completed_at = completed_at,
    wont_do_at = wont_do_at,
    deleted_at = deleted_at,
    created_at = created_at,
    modified_at = modified_at,
    activity_id = activity_id,
    timer_seconds = timer_seconds,
)

private fun TaskSq.toDb() = TaskDb(
    id = id,
    list_id = list_id,
    section_id = section_id,
    parent_id = parent_id,
    title = title,
    notes = notes,
    priority = priority,
    due_date = due_date,
    due_time = due_time,
    end_date = end_date,
    end_time = end_time,
    time_zone = time_zone,
    repeat = repeat,
    reminders = reminders,
    sort_order = sort_order,
    completed_at = completed_at,
    wont_do_at = wont_do_at,
    deleted_at = deleted_at,
    created_at = created_at,
    modified_at = modified_at,
    activity_id = activity_id,
    timer_seconds = timer_seconds,
)
