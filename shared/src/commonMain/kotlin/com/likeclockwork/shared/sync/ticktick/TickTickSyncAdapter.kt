package com.likeclockwork.shared.sync.ticktick

import com.likeclockwork.shared.db.SyncChangeDb
import com.likeclockwork.shared.db.SyncLinkDb
import com.likeclockwork.shared.db.TaskDb
import com.likeclockwork.shared.db.TaskListDb
import com.likeclockwork.shared.sync.SyncAdapter
import com.likeclockwork.shared.sync.SyncEngine
import com.likeclockwork.shared.sync.SyncReport
import com.likeclockwork.shared.time

class TickTickSyncAdapter : SyncAdapter {

    override val id: String = "ticktick"
    override val displayName: String = "TickTick"

    private val api = TickTickApi()

    override suspend fun isConfigured(): Boolean = TickTickAuth.isSignedIn()

    override suspend fun sync(): SyncReport {
        val token = TickTickAuth.getAccessToken() ?: error("TickTick is not signed in")
        val cursorBefore = SyncEngine.getCursor(id)
        val latestCursor = SyncChangeDb.latestId()

        var pushed = 0
        var pulled = 0
        var deleted = 0
        var conflicts = 0

        // 1. Sync lists
        val remoteProjects = api.getProjects(token).filter { it.closed != true }
        val listLinksByRemote = SyncLinkDb.selectByAdapterEntity(id, "list").associateBy { it.remote_id }
        val listLinksByLocal = SyncLinkDb.selectByAdapterEntity(id, "list").associateBy { it.local_id }

        val remoteToLocalListId = mutableMapOf<String, String>()
        val localToRemoteListId = mutableMapOf<String, String>()

        remoteProjects.forEach { proj ->
            val existingLink = listLinksByRemote[proj.id]
            val localListId = existingLink?.local_id ?: if (proj.kind == "INBOX") TaskListDb.INBOX_ID else proj.id
            TaskListDb.upsertFromSync(
                id = localListId,
                name = proj.name,
                color = proj.color,
                sortOrder = proj.sortOrder?.toInt() ?: 0,
            )
            SyncLinkDb.upsert(
                adapter = id,
                entity = "list",
                localId = localListId,
                remoteId = proj.id,
            )
            remoteToLocalListId[proj.id] = localListId
            localToRemoteListId[localListId] = proj.id
        }
        listLinksByLocal.forEach { (localId, link) ->
            localToRemoteListId.putIfAbsent(localId, link.remote_id)
            remoteToLocalListId.putIfAbsent(link.remote_id, localId)
        }

        // 2. Fetch remote tasks for every synced list
        val remoteTasksById = mutableMapOf<String, TickTickTaskDto>()
        remoteProjects.forEach { proj ->
            val data = api.getProjectData(token, proj.id)
            data.tasks.forEach { dto ->
                val remoteId = dto.id ?: return@forEach
                remoteTasksById[remoteId] = dto
            }
        }

        // 3. Index local tasks & links
        val localTasksById = TaskDb.selectAllIncludingDeleted().associateBy { it.id }
        val taskLinks = SyncLinkDb.selectByAdapterEntity(id, "task")
        val taskLinksByLocal = taskLinks.associateBy { it.local_id }
        val taskLinksByRemote = taskLinks.associateBy { it.remote_id }

        // 4. Push local changes recorded since cursorBefore
        val pendingChanges = SyncChangeDb.selectSince(cursorBefore)
            .filter { it.entity == "task" }
            .map { it.local_id }
            .distinct()

        for (localId in pendingChanges) {
            val localTask = localTasksById[localId]
            val link = taskLinksByLocal[localId]
            if (localTask == null || localTask.deleted_at != null) {
                if (link != null) {
                    val remoteProj = link.remote_parent ?: localToRemoteListId[localTask?.list_id ?: TaskListDb.INBOX_ID]
                    if (remoteProj != null) {
                        api.deleteTask(token, remoteProj, link.remote_id)
                        SyncLinkDb.deleteByLocal(id, "task", localId)
                        deleted++
                    }
                }
                continue
            }

            val remoteProj = localToRemoteListId[localTask.list_id]
                ?: remoteProjects.firstOrNull()?.id
                ?: continue
            val baseSnapshot = TickTickMapper.decodeSnapshot(link?.base_snapshot)

            if (link == null) {
                val created = api.createTask(
                    token = token,
                    dto = TickTickMapper.localToRemote(
                        local = localTask,
                        remoteProjectId = remoteProj,
                        remoteTaskId = null,
                        remoteParentId = localTask.parent_id?.let { taskLinksByLocal[it]?.remote_id },
                        remoteColumnId = null,
                        baseRaw = null,
                    ),
                )
                val remoteId = created.id ?: continue
                SyncLinkDb.upsert(
                    adapter = id,
                    entity = "task",
                    localId = localTask.id,
                    remoteId = remoteId,
                    remoteParent = created.projectId,
                    etag = created.etag,
                    baseSnapshot = TickTickMapper.encodeSnapshot(localTask, created),
                )
                remoteTasksById[remoteId] = created
                pushed++
            } else {
                val remoteDto = remoteTasksById[link.remote_id]
                    ?: link.remote_parent?.let { api.getTaskOrNull(token, it, link.remote_id) }

                val merged = if (remoteDto != null) {
                    val remoteAsLocal = TickTickMapper.remoteToLocal(
                        remote = remoteDto,
                        localId = localTask.id,
                        localListId = remoteToLocalListId[remoteDto.projectId] ?: localTask.list_id,
                        existingLocal = localTask,
                    )
                    if (remoteDto.etag != null && remoteDto.etag != link.etag) conflicts++
                    TickTickMapper.merge(baseSnapshot, localTask, remoteAsLocal)
                } else {
                    localTask
                }

                if (merged != localTask) {
                    TaskDb.upsertFromSync(merged)
                }

                val updated = api.updateTask(
                    token = token,
                    taskId = link.remote_id,
                    dto = TickTickMapper.localToRemote(
                        local = merged,
                        remoteProjectId = remoteProj,
                        remoteTaskId = link.remote_id,
                        remoteParentId = merged.parent_id?.let { taskLinksByLocal[it]?.remote_id },
                        remoteColumnId = null,
                        baseRaw = remoteDto ?: baseSnapshot?.remote_raw,
                    ),
                )
                if (merged.isCompleted && (remoteDto?.status ?: 0) != 2) {
                    api.completeTask(token, updated.projectId, link.remote_id)
                }
                SyncLinkDb.upsert(
                    adapter = id,
                    entity = "task",
                    localId = merged.id,
                    remoteId = link.remote_id,
                    remoteParent = updated.projectId,
                    etag = updated.etag,
                    baseSnapshot = TickTickMapper.encodeSnapshot(merged, updated),
                )
                remoteTasksById[link.remote_id] = updated
                pushed++
            }
        }

        // 5. Pull remote tasks not already handled in pendingChanges
        val pushedIds = pendingChanges.toSet()
        for ((remoteId, dto) in remoteTasksById) {
            val link = taskLinksByRemote[remoteId]
            if (link != null && link.local_id in pushedIds) continue
            if (link != null && dto.etag != null && dto.etag == link.etag) continue

            val localListId = remoteToLocalListId[dto.projectId] ?: TaskListDb.INBOX_ID
            val existingLocal = link?.local_id?.let { localTasksById[it] }
            val converted = TickTickMapper.remoteToLocal(
                remote = dto,
                localId = link?.local_id ?: com.likeclockwork.shared.db.newDbId(),
                localListId = localListId,
                existingLocal = existingLocal,
            )
            TaskDb.upsertFromSync(converted)
            SyncLinkDb.upsert(
                adapter = id,
                entity = "task",
                localId = converted.id,
                remoteId = remoteId,
                remoteParent = dto.projectId,
                etag = dto.etag,
                baseSnapshot = TickTickMapper.encodeSnapshot(converted, dto),
            )
            pulled++
        }

        // 6. Check vanished linked tasks individually before marking deleted
        for (link in taskLinks) {
            if (link.local_id in pushedIds) continue
            if (link.remote_id in remoteTasksById) continue
            val remoteProj = link.remote_parent ?: continue
            val lookup = api.getTaskOrNull(token, remoteProj, link.remote_id)
            if (lookup == null) {
                localTasksById[link.local_id]?.softDelete()
                SyncLinkDb.deleteByLocal(id, "task", link.local_id)
                deleted++
            } else {
                val localListId = remoteToLocalListId[lookup.projectId] ?: TaskListDb.INBOX_ID
                val existingLocal = localTasksById[link.local_id]
                val converted = TickTickMapper.remoteToLocal(
                    remote = lookup,
                    localId = link.local_id,
                    localListId = localListId,
                    existingLocal = existingLocal,
                )
                TaskDb.upsertFromSync(converted)
                SyncLinkDb.upsert(
                    adapter = id,
                    entity = "task",
                    localId = converted.id,
                    remoteId = link.remote_id,
                    remoteParent = lookup.projectId,
                    etag = lookup.etag,
                    baseSnapshot = TickTickMapper.encodeSnapshot(converted, lookup),
                )
                pulled++
            }
        }

        SyncEngine.setCursor(id, latestCursor)
        return SyncReport(
            adapterId = id,
            pushed = pushed,
            pulled = pulled,
            deleted = deleted,
            conflictsResolved = conflicts,
            syncedAt = time(),
        )
    }
}
