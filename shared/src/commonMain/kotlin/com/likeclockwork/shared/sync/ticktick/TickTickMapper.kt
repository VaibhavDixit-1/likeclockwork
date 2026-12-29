package com.likeclockwork.shared.sync.ticktick

import com.likeclockwork.shared.db.TaskDb
import com.likeclockwork.shared.db.newDbId
import com.likeclockwork.shared.time
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
internal data class TaskSyncSnapshot(
    val title: String,
    val notes: String? = null,
    val priority: Int = 0,
    val due_date: String? = null,
    val due_time: String? = null,
    val end_date: String? = null,
    val end_time: String? = null,
    val completed_at: Int? = null,
    val wont_do_at: Int? = null,
    val deleted_at: Int? = null,
    val list_id: String = "inbox",
    val modified_at: Int = 0,
    val remote_raw: TickTickTaskDto? = null,
)

internal object TickTickMapper {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }

    fun encodeSnapshot(task: TaskDb, remoteRaw: TickTickTaskDto?): String {
        return json.encodeToString(
            TaskSyncSnapshot(
                title = task.title,
                notes = task.notes,
                priority = task.priority,
                due_date = task.due_date,
                due_time = task.due_time,
                end_date = task.end_date,
                end_time = task.end_time,
                completed_at = task.completed_at,
                wont_do_at = task.wont_do_at,
                deleted_at = task.deleted_at,
                list_id = task.list_id,
                modified_at = task.modified_at,
                remote_raw = remoteRaw,
            )
        )
    }

    fun decodeSnapshot(raw: String?): TaskSyncSnapshot? {
        if (raw.isNullOrBlank()) return null
        return runCatching { json.decodeFromString<TaskSyncSnapshot>(raw) }.getOrNull()
    }

    fun remoteToLocal(
        remote: TickTickTaskDto,
        localId: String = newDbId(),
        localListId: String,
        localSectionId: String? = null,
        localParentId: String? = null,
        existingLocal: TaskDb? = null,
    ): TaskDb {
        val now = time()
        val (dueDate, dueTime, endDate, endTime) = parseRemoteDates(remote)
        val status = remote.status ?: 0
        val completedAt = if (status == 2) existingLocal?.completed_at ?: now else null
        val wontDoAt = if (status == -1) existingLocal?.wont_do_at ?: now else null

        return TaskDb(
            id = localId,
            list_id = localListId,
            section_id = localSectionId ?: existingLocal?.section_id,
            parent_id = localParentId ?: existingLocal?.parent_id,
            title = remote.title.ifBlank { existingLocal?.title ?: "Untitled" },
            notes = remote.content?.takeIf { it.isNotBlank() },
            priority = remote.priority ?: 0,
            due_date = dueDate,
            due_time = dueTime,
            end_date = endDate,
            end_time = endTime,
            time_zone = remote.timeZone ?: existingLocal?.time_zone,
            repeat = remote.repeatFlag ?: existingLocal?.repeat,
            reminders = existingLocal?.reminders,
            sort_order = remote.sortOrder?.toInt() ?: existingLocal?.sort_order ?: now,
            completed_at = completedAt,
            wont_do_at = wontDoAt,
            deleted_at = null,
            created_at = existingLocal?.created_at ?: now,
            modified_at = now,
            activity_id = existingLocal?.activity_id,
            timer_seconds = existingLocal?.timer_seconds ?: 0,
        )
    }

    fun localToRemote(
        local: TaskDb,
        remoteProjectId: String,
        remoteTaskId: String?,
        remoteParentId: String?,
        remoteColumnId: String?,
        baseRaw: TickTickTaskDto?,
    ): TickTickTaskDto {
        val (startDate, dueDate, isAllDay) = formatRemoteDates(local)
        val status = when {
            local.wont_do_at != null -> -1
            local.completed_at != null -> 2
            else -> 0
        }
        return (baseRaw ?: TickTickTaskDto(projectId = remoteProjectId, title = local.title)).copy(
            id = remoteTaskId,
            projectId = remoteProjectId,
            title = local.title,
            content = local.notes,
            isAllDay = isAllDay,
            startDate = startDate,
            dueDate = dueDate,
            timeZone = local.time_zone ?: baseRaw?.timeZone,
            repeatFlag = local.repeat ?: baseRaw?.repeatFlag,
            priority = local.priority,
            status = status,
            sortOrder = local.sort_order.toLong(),
            parentId = remoteParentId ?: baseRaw?.parentId,
            columnId = remoteColumnId ?: baseRaw?.columnId,
        )
    }

    /**
     * Three-way merge between [base] snapshot, [local] task, and [remote] task.
     */
    fun merge(
        base: TaskSyncSnapshot?,
        local: TaskDb,
        remoteAsLocal: TaskDb,
    ): TaskDb {
        if (base == null) {
            return if (local.modified_at >= remoteAsLocal.modified_at) local else remoteAsLocal
        }
        fun <T> pick(baseVal: T, localVal: T, remoteVal: T): T {
            val localChanged = localVal != baseVal
            val remoteChanged = remoteVal != baseVal
            return when {
                localChanged && !remoteChanged -> localVal
                !localChanged && remoteChanged -> remoteVal
                !localChanged && !remoteChanged -> baseVal
                local.modified_at >= remoteAsLocal.modified_at -> localVal
                else -> remoteVal
            }
        }
        return local.copy(
            list_id = pick(base.list_id, local.list_id, remoteAsLocal.list_id),
            title = pick(base.title, local.title, remoteAsLocal.title),
            notes = pick(base.notes, local.notes, remoteAsLocal.notes),
            priority = pick(base.priority, local.priority, remoteAsLocal.priority),
            due_date = pick(base.due_date, local.due_date, remoteAsLocal.due_date),
            due_time = pick(base.due_time, local.due_time, remoteAsLocal.due_time),
            end_date = pick(base.end_date, local.end_date, remoteAsLocal.end_date),
            end_time = pick(base.end_time, local.end_time, remoteAsLocal.end_time),
            completed_at = pick(base.completed_at, local.completed_at, remoteAsLocal.completed_at),
            wont_do_at = pick(base.wont_do_at, local.wont_do_at, remoteAsLocal.wont_do_at),
            deleted_at = pick(base.deleted_at, local.deleted_at, remoteAsLocal.deleted_at),
            modified_at = maxOf(local.modified_at, remoteAsLocal.modified_at),
        )
    }

    private data class LocalDates(
        val dueDate: String?,
        val dueTime: String?,
        val endDate: String?,
        val endTime: String?,
    )

    private fun parseRemoteDates(remote: TickTickTaskDto): LocalDates {
        val isAllDay = remote.isAllDay ?: true
        val start = parseIsoDateTime(remote.startDate, isAllDay)
        val due = parseIsoDateTime(remote.dueDate, isAllDay)
        return when {
            start != null && due != null -> {
                val adjustedEndDate = if (isAllDay && due.first > start.first) {
                    runCatching { LocalDate.parse(due.first).minus(1, DateTimeUnit.DAY).toString() }.getOrDefault(due.first)
                } else {
                    due.first
                }
                LocalDates(start.first, start.second, adjustedEndDate, due.second)
            }
            due != null -> LocalDates(due.first, due.second, null, null)
            start != null -> LocalDates(start.first, start.second, null, null)
            else -> LocalDates(null, null, null, null)
        }
    }

    private fun parseIsoDateTime(raw: String?, isAllDay: Boolean): Pair<String, String?>? {
        if (raw.isNullOrBlank() || raw.length < 10) return null
        val date = raw.substring(0, 10)
        val time = if (!isAllDay && raw.length >= 16 && raw[10] == 'T') {
            raw.substring(11, 16)
        } else {
            null
        }
        return date to time
    }

    private fun formatRemoteDates(local: TaskDb): Triple<String?, String?, Boolean?> {
        val hasTime = local.due_time != null || local.end_time != null
        val isAllDay = if (local.due_date != null || local.end_date != null) !hasTime else null
        if (local.due_date == null) return Triple(null, null, isAllDay)

        return if (local.end_date != null) {
            val startIso = formatIso(local.due_date, local.due_time)
            val endDateForTickTick = if (isAllDay == true) {
                runCatching { LocalDate.parse(local.end_date).plus(1, DateTimeUnit.DAY).toString() }
                    .getOrDefault(local.end_date)
            } else {
                local.end_date
            }
            val endIso = formatIso(endDateForTickTick, local.end_time)
            Triple(startIso, endIso, isAllDay)
        } else {
            val dueIso = formatIso(local.due_date, local.due_time)
            Triple(null, dueIso, isAllDay)
        }
    }

    private fun formatIso(date: String, time: String?): String {
        return if (time != null) "${date}T${time}:00+0000" else "${date}T00:00:00+0000"
    }
}
