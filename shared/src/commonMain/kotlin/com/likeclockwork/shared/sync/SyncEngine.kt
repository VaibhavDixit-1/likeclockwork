package com.likeclockwork.shared.sync

import com.likeclockwork.shared.db.SyncChangeDb
import com.likeclockwork.shared.db.db
import com.likeclockwork.shared.db.dbIo
import com.likeclockwork.shared.time
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Coordinates background/manual sync with one active [SyncAdapter] at a time.
 */
object SyncEngine {

    private val mutex = Mutex()
    private val _state = MutableStateFlow<SyncState>(SyncState.Idle)
    val state: StateFlow<SyncState> = _state.asStateFlow()

    private val _lastReport = MutableStateFlow<SyncReport?>(null)
    val lastReport: StateFlow<SyncReport?> = _lastReport.asStateFlow()

    private var activeAdapter: SyncAdapter? = null

    fun registerAdapter(adapter: SyncAdapter) {
        activeAdapter = adapter
    }

    fun getAdapter(): SyncAdapter? = activeAdapter

    suspend fun syncNow(): SyncReport? = mutex.withLock {
        val adapter = activeAdapter ?: run {
            _state.value = SyncState.Error("No sync adapter configured")
            return@withLock null
        }
        if (!adapter.isConfigured()) {
            _state.value = SyncState.Error("${adapter.displayName} is not signed in")
            return@withLock null
        }
        val now = time()
        val cooldownUntil = getCooldownUntil(adapter.id)
        if (cooldownUntil > now) {
            _state.value = SyncState.RateLimited(cooldownUntil)
            return@withLock null
        }

        _state.value = SyncState.Syncing
        return@withLock try {
            val report = adapter.sync()
            _lastReport.value = report
            _state.value = SyncState.Idle
            report
        } catch (e: RateLimitException) {
            val until = time() + e.retryAfterSeconds.coerceAtLeast(15)
            setCooldownUntil(adapter.id, until)
            _state.value = SyncState.RateLimited(until)
            null
        } catch (e: Throwable) {
            _state.value = SyncState.Error(e.message ?: "Sync failed")
            null
        }
    }

    internal suspend fun getCursor(adapterId: String): Long = dbIo {
        db.kVQueries.selectByKey("sync.cursor.$adapterId").executeAsOneOrNull()?.value_?.toLongOrNull() ?: 0L
    }

    internal suspend fun setCursor(adapterId: String, cursor: Long): Unit = dbIo {
        db.kVQueries.upsert(key = "sync.cursor.$adapterId", value_ = cursor.toString())
        SyncChangeDb.deleteUpTo(cursor)
    }

    private suspend fun getCooldownUntil(adapterId: String): Int = dbIo {
        db.kVQueries.selectByKey("sync.cooldown.$adapterId").executeAsOneOrNull()?.value_?.toIntOrNull() ?: 0
    }

    private suspend fun setCooldownUntil(adapterId: String, epochSec: Int): Unit = dbIo {
        db.kVQueries.upsert(key = "sync.cooldown.$adapterId", value_ = epochSec.toString())
    }
}
