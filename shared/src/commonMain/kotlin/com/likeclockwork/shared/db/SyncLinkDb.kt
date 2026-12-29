package com.likeclockwork.shared.db

import com.likeclockwork.shared.time
import dbsq.SyncLinkSq

data class SyncLinkDb(
    val adapter: String,
    val entity: String,
    val local_id: String,
    val remote_id: String,
    val remote_parent: String?,
    val etag: String?,
    val base_snapshot: String?,
    val synced_at: Int,
) {

    companion object {

        suspend fun selectByLocal(adapter: String, entity: String, localId: String): SyncLinkDb? = dbIo {
            db.syncLinkQueries.selectByLocal(adapter, entity, localId).executeAsOneOrNull()?.toDb()
        }

        suspend fun selectByRemote(adapter: String, entity: String, remoteId: String): SyncLinkDb? = dbIo {
            db.syncLinkQueries.selectByRemote(adapter, entity, remoteId).executeAsOneOrNull()?.toDb()
        }

        suspend fun selectByAdapterEntity(adapter: String, entity: String): List<SyncLinkDb> = dbIo {
            db.syncLinkQueries.selectByAdapterEntity(adapter, entity).asList { toDb() }
        }

        suspend fun upsert(
            adapter: String,
            entity: String,
            localId: String,
            remoteId: String,
            remoteParent: String? = null,
            etag: String? = null,
            baseSnapshot: String? = null,
        ): Unit = dbIo {
            db.syncLinkQueries.upsert(
                adapter = adapter,
                entity = entity,
                local_id = localId,
                remote_id = remoteId,
                remote_parent = remoteParent,
                etag = etag,
                base_snapshot = baseSnapshot,
                synced_at = time(),
            )
        }

        suspend fun deleteByLocal(adapter: String, entity: String, localId: String): Unit = dbIo {
            db.syncLinkQueries.deleteByLocal(adapter, entity, localId)
        }

        suspend fun deleteByAdapter(adapter: String): Unit = dbIo {
            db.syncLinkQueries.deleteByAdapter(adapter)
        }
    }
}

private fun SyncLinkSq.toDb() = SyncLinkDb(
    adapter = adapter,
    entity = entity,
    local_id = local_id,
    remote_id = remote_id,
    remote_parent = remote_parent,
    etag = etag,
    base_snapshot = base_snapshot,
    synced_at = synced_at,
)
