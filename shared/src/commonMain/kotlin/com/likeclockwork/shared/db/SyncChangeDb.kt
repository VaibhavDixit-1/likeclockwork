package com.likeclockwork.shared.db

import dbsq.SyncChangeSq

data class SyncChangeDb(
    val id: Long,
    val entity: String,
    val local_id: String,
    val op: String,
    val changed_at: Int,
) {

    companion object {

        suspend fun selectSince(cursor: Long): List<SyncChangeDb> = dbIo {
            db.syncChangeQueries.selectSince(cursor).asList { toDb() }
        }

        suspend fun latestId(): Long = dbIo {
            db.syncChangeQueries.latestId().executeAsOne()
        }

        suspend fun deleteUpTo(cursor: Long): Unit = dbIo {
            db.syncChangeQueries.deleteUpTo(cursor)
        }
    }
}

private fun SyncChangeSq.toDb() = SyncChangeDb(
    id = id,
    entity = entity,
    local_id = local_id,
    op = op,
    changed_at = changed_at,
)
