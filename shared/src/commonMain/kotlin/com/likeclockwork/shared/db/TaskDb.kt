package com.likeclockwork.shared.db

import dbsq.TaskSq
import kotlinx.coroutines.flow.Flow
import com.likeclockwork.shared.time

data class TaskDb(
    val id: String,
    val list_id: String?,
    val parent_id: String?,
    val title: String,
    val notes: String?,
    val priority: Int,
    val start_date: String?,
    val start_time: String?,
    val due_date: String?,
    val due_time: String?,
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
            dueDate: String? = null,
            dueTime: String? = null,
            activityId: Int? = null,
        ): TaskDb = dbIo {
            val now: Int = time()
            val taskDb = TaskDb(
                id = newDbId(),
                list_id = listId ?: TaskListDb.ensureInbox().id,
                parent_id = parentId,
                title = validateDbName(title),
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                priority = 0,
                start_date = null,
                start_time = null,
                due_date = normalizeDate(dueDate),
                due_time = dueTime?.trim()?.takeIf { it.isNotEmpty() },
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
    parent_id = parent_id,
    title = title,
    notes = notes,
    priority = priority,
    start_date = start_date,
    start_time = start_time,
    due_date = due_date,
    due_time = due_time,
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
    parent_id = parent_id,
    title = title,
    notes = notes,
    priority = priority,
    start_date = start_date,
    start_time = start_time,
    due_date = due_date,
    due_time = due_time,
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
