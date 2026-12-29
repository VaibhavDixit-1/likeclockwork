package com.likeclockwork.shared.db

import com.likeclockwork.shared.time
import dbsq.TaskChecklistItemSq
import kotlinx.coroutines.flow.Flow

data class TaskChecklistItemDb(
    val id: String,
    val task_id: String,
    val title: String,
    val completed_at: Int?,
    val sort_order: Int,
) {

    val isCompleted: Boolean
        get() = completed_at != null

    companion object {

        fun selectByTaskIdFlow(taskId: String): Flow<List<TaskChecklistItemDb>> =
            db.taskChecklistItemQueries.selectByTaskId(taskId).asListFlow { toDb() }

        suspend fun insert(taskId: String, title: String, sortOrder: Int = 0): TaskChecklistItemDb = dbIo {
            val item = TaskChecklistItemDb(
                id = newDbId(),
                task_id = taskId,
                title = validateDbName(title),
                completed_at = null,
                sort_order = sortOrder,
            )
            db.taskChecklistItemQueries.insert(
                TaskChecklistItemSq(
                    id = item.id,
                    task_id = item.task_id,
                    title = item.title,
                    completed_at = item.completed_at,
                    sort_order = item.sort_order,
                    deleted_at = null,
                )
            )
            item
        }
    }

    suspend fun toggleCompleted(): Unit = dbIo {
        db.taskChecklistItemQueries.updateById(
            title = title,
            completed_at = if (isCompleted) null else time(),
            sort_order = sort_order,
            id = id,
        )
    }

    suspend fun delete(): Unit = dbIo {
        db.taskChecklistItemQueries.deleteById(id)
    }
}

private fun TaskChecklistItemSq.toDb() = TaskChecklistItemDb(
    id = id,
    task_id = task_id,
    title = title,
    completed_at = completed_at,
    sort_order = sort_order,
)
