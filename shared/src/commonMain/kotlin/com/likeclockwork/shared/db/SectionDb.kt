package com.likeclockwork.shared.db

import dbsq.SectionSq
import kotlinx.coroutines.flow.Flow

data class SectionDb(
    val id: String,
    val list_id: String,
    val name: String,
    val sort_order: Int,
) {

    companion object {

        suspend fun selectAll(): List<SectionDb> = dbIo {
            db.sectionQueries.selectAll().asList { toDb() }
        }

        fun selectAllFlow(): Flow<List<SectionDb>> =
            db.sectionQueries.selectAll().asListFlow { toDb() }

        fun selectByListIdFlow(listId: String): Flow<List<SectionDb>> =
            db.sectionQueries.selectByListId(listId).asListFlow { toDb() }

        suspend fun insert(listId: String, name: String, sortOrder: Int = 0): SectionDb = dbIo {
            val section = SectionDb(
                id = newDbId(),
                list_id = listId,
                name = validateDbName(name),
                sort_order = sortOrder,
            )
            db.sectionQueries.insert(
                id = section.id,
                list_id = section.list_id,
                name = section.name,
                sort_order = section.sort_order,
            )
            section
        }
    }
}

private fun SectionSq.toDb() = SectionDb(
    id = id,
    list_id = list_id,
    name = name,
    sort_order = sort_order,
)
