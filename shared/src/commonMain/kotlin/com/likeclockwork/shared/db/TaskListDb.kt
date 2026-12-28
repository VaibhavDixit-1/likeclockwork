package com.likeclockwork.shared.db

import dbsq.ListSq
import kotlinx.coroutines.flow.Flow

data class TaskListDb(
    val id: String,
    val name: String,
    val color: String?,
    val sort_order: Int,
    val activity_id: Int?,
) {

    companion object {

        const val INBOX_ID = "inbox"

        suspend fun ensureInbox(): TaskListDb = dbIo {
            db.listQueries.insertOrIgnore(
                id = INBOX_ID,
                name = "Inbox",
                color = null,
                sort_order = 0,
                activity_id = null,
            )
            db.listQueries.selectById(INBOX_ID).executeAsOne().toDb()
        }

        suspend fun selectAll(): List<TaskListDb> = dbIo {
            db.listQueries.selectAll().asList { toDb() }
        }

        fun selectAllFlow(): Flow<List<TaskListDb>> =
            db.listQueries.selectAll().asListFlow { toDb() }
    }
}

private fun ListSq.toDb() = TaskListDb(
    id = id,
    name = name,
    color = color,
    sort_order = sort_order,
    activity_id = activity_id,
)
