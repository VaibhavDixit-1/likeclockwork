package com.likeclockwork.shared.db

import dbsq.TaskTagSq
import kotlinx.coroutines.flow.Flow

data class TaskTagDb(
    val task_id: String,
    val tag: String,
) {

    companion object {

        suspend fun selectAll(): List<TaskTagDb> = dbIo {
            db.taskTagQueries.selectAll().executeAsList().map { it.toDb() }
        }

        fun selectAllFlow(): Flow<List<TaskTagDb>> =
            db.taskTagQueries.selectAll().asListFlow { toDb() }

        suspend fun selectForTask(taskId: String): List<String> = dbIo {
            db.taskTagQueries.selectByTaskId(taskId).executeAsList().map { it.tag }
        }

        fun selectForTaskFlow(taskId: String): Flow<List<String>> =
            db.taskTagQueries.selectByTaskId(taskId).asListFlow { tag }

        suspend fun addTag(taskId: String, tag: String): Unit = dbIo {
            val normalized = normalizeTag(tag)
            TagDb.ensure(normalized)
            db.taskTagQueries.insertOrIgnore(taskId, normalized)
        }

        suspend fun removeTag(taskId: String, tag: String): Unit = dbIo {
            db.taskTagQueries.deleteByTaskAndTag(taskId, normalizeTag(tag))
        }

        suspend fun replaceTaskTags(taskId: String, tags: List<String>): Unit = dbIo {
            db.transaction {
                db.taskTagQueries.deleteByTaskId(taskId)
                tags.map { normalizeTag(it) }.distinct().forEach { tag ->
                    db.tagQueries.insertOrIgnore(tag, null, null)
                    db.taskTagQueries.insertOrIgnore(taskId, tag)
                }
            }
        }
    }
}

private fun TaskTagSq.toDb() = TaskTagDb(task_id = task_id, tag = tag)
