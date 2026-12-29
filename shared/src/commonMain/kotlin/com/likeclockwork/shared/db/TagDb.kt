package com.likeclockwork.shared.db

import dbsq.TagSq
import kotlinx.coroutines.flow.Flow

data class TagDb(
    val name: String,
    val activity_id: Int?,
    val project_id: String?,
) {

    companion object {

        suspend fun selectAll(): List<TagDb> = dbIo {
            db.tagQueries.selectAll().asList { toDb() }
        }

        fun selectAllFlow(): Flow<List<TagDb>> =
            db.tagQueries.selectAll().asListFlow { toDb() }

        suspend fun ensure(name: String): TagDb = dbIo {
            val normalized = normalizeTag(name)
            db.tagQueries.insertOrIgnore(normalized, null, null)
            db.tagQueries.selectByName(normalized).executeAsOne().toDb()
        }

        suspend fun setMapping(
            name: String,
            activityId: Int?,
            projectId: String?,
        ): Unit = dbIo {
            val normalized = normalizeTag(name)
            if (activityId != null && projectId != null)
                throw IllegalArgumentException("Choose an activity or a project")
            db.tagQueries.insertOrIgnore(normalized, null, null)
            db.tagQueries.updateMapping(
                activity_id = activityId,
                project_id = projectId,
                name = normalized,
            )
        }

        suspend fun delete(name: String): Unit = dbIo {
            val normalized = normalizeTag(name)
            db.transaction {
                db.taskTagQueries.deleteByTag(normalized)
                db.tagQueries.deleteByName(normalized)
            }
        }
    }
}

internal fun normalizeTag(name: String): String {
    val normalized = name.trim().lowercase()
    require(Regex("[a-z0-9_-]+").matches(normalized)) {
        "Use lowercase letters, digits, - or _"
    }
    return normalized
}

private fun TagSq.toDb() = TagDb(
    name = name,
    activity_id = activity_id,
    project_id = project_id,
)
