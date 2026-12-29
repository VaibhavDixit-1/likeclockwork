package com.likeclockwork.shared.db

import app.cash.sqldelight.coroutines.asFlow
import dbsq.ProjectSq
import kotlinx.coroutines.flow.Flow
import com.likeclockwork.shared.time

data class ProjectDb(
    val id: String,
    val name: String,
    val activity_id: Int?,
    val due_date: String?,
    val archived_at: Int?,
    val root_task_id: String?,
    val deleted_at: Int?,
    val created_at: Int,
    val modified_at: Int,
) {

    val isArchived: Boolean
        get() = archived_at != null

    companion object {

        suspend fun selectAll(): List<ProjectDb> = dbIo {
            db.projectQueries.selectAll().asList { toDb() }
        }

        fun selectAllFlow(): Flow<List<ProjectDb>> =
            db.projectQueries.selectAll().asListFlow { toDb() }

        suspend fun selectByIdOrNull(id: String): ProjectDb? = dbIo {
            db.projectQueries.selectById(id).executeAsOneOrNull()?.toDb()
        }

        suspend fun insert(
            name: String,
            activityId: Int?,
            dueDate: String?,
        ): ProjectDb = dbIo {
            val now: Int = time()
            val projectDb = ProjectDb(
                id = newDbId(),
                name = validateDbName(name),
                activity_id = activityId,
                due_date = normalizeDate(dueDate),
                archived_at = null,
                root_task_id = null,
                deleted_at = null,
                created_at = now,
                modified_at = now,
            )
            db.projectQueries.insert(
                id = projectDb.id,
                name = projectDb.name,
                activity_id = projectDb.activity_id,
                due_date = projectDb.due_date,
                archived_at = projectDb.archived_at,
                root_task_id = projectDb.root_task_id,
                deleted_at = projectDb.deleted_at,
                created_at = projectDb.created_at,
                modified_at = projectDb.modified_at,
            )
            projectDb
        }

        suspend fun update(
            id: String,
            name: String,
            activityId: Int?,
            dueDate: String?,
        ): Unit = dbIo {
            db.projectQueries.updateById(
                name = validateDbName(name),
                activity_id = activityId,
                due_date = normalizeDate(dueDate),
                modified_at = time(),
                id = id,
            )
        }
    }

    suspend fun archive(): Unit = dbIo {
        val now = time()
        db.projectQueries.updateArchivedAtById(archived_at = now, modified_at = now, id = id)
    }

    suspend fun unarchive(): Unit = dbIo {
        db.projectQueries.updateArchivedAtById(archived_at = null, modified_at = time(), id = id)
    }
}

internal fun validateDbName(name: String): String {
    val result = name.trim()
    if (result.isEmpty())
        throw IllegalArgumentException("Empty name")
    return result
}

internal fun normalizeDate(date: String?): String? {
    val result = date?.trim().orEmpty()
    if (result.isEmpty())
        return null
    if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(result))
        throw IllegalArgumentException("Use YYYY-MM-DD")
    return result
}

private fun ProjectSq.toDb() = ProjectDb(
    id = id,
    name = name,
    activity_id = activity_id,
    due_date = due_date,
    archived_at = archived_at,
    root_task_id = root_task_id,
    deleted_at = deleted_at,
    created_at = created_at,
    modified_at = modified_at,
)
