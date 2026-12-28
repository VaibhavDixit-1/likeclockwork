package com.likeclockwork.shared.db

import dbsq.EventSQ
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import com.likeclockwork.shared.*
import com.likeclockwork.shared.backups.Backupable__Holder
import com.likeclockwork.shared.backups.Backupable__Item
import com.likeclockwork.shared.getInt
import com.likeclockwork.shared.getString
import com.likeclockwork.shared.time
import com.likeclockwork.shared.toJsonArray
import com.likeclockwork.shared.UiException

data class EventDb(
    val id: Int,
    val text: String,
    val utc_time: Int,
) : Backupable__Item {

    companion object : Backupable__Holder {

        suspend fun selectAscByTime(): List<EventDb> = dbIo {
            db.eventQueries.selectAscByTime().asList { toDb() }
        }

        fun selectAscByTimeFlow(): Flow<List<EventDb>> =
            db.eventQueries.selectAscByTime().asListFlow { toDb() }

        suspend fun insertWithValidation(
            text: String,
            localTime: Int,
        ): Unit = dbIo {
            db.eventQueries.insertObject(
                EventSQ(
                    id = time(), // todo check unique
                    text = validateText(text),
                    utc_time = localTime + localUtcOffset
                )
            )
        }

        //
        // Backupable Holder

        override fun backupable__getAll(): List<Backupable__Item> =
            db.eventQueries.selectAscByTime().asList { toDb() }

        override fun backupable__restore(json: JsonElement) {
            val j = json.jsonArray
            db.eventQueries.insertObject(
                EventSQ(
                    id = j.getInt(0),
                    utc_time = j.getInt(1),
                    text = j.getString(2),
                )
            )
        }
    }

    fun getLocalTime() =
        UnixTime(utc_time - localUtcOffset)

    suspend fun updateWithValidation(
        text: String,
        localTime: Int,
    ): Unit = dbIo {
        val utcTime = localTime + localUtcOffset
        db.eventQueries.updateById(
            id = id, text = validateText(text), utc_time = utcTime
        )
    }

    suspend fun delete(): Unit =
        dbIo { db.eventQueries.deleteById(id) }

    //
    // Backupable Item

    override fun backupable__getId(): String =
        id.toString()

    override fun backupable__backup(): JsonElement = listOf(
        id, utc_time, text,
    ).toJsonArray()

    override fun backupable__update(json: JsonElement) {
        val j = json.jsonArray
        db.eventQueries.updateById(
            id = j.getInt(0),
            utc_time = j.getInt(1),
            text = j.getString(2),
        )
    }

    override fun backupable__delete() {
        db.eventQueries.deleteById(id)
    }
}

@Throws(UiException::class)
private fun validateText(text: String): String {
    val validatedText = text.trim()
    if (validatedText.isEmpty())
        throw UiException("Empty text")
    return validatedText
}

private fun EventSQ.toDb() = EventDb(
    id = id, text = text, utc_time = utc_time,
)
