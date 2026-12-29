package com.likeclockwork.shared.sync

interface SyncAdapter {
    val id: String
    val displayName: String

    suspend fun isConfigured(): Boolean
    suspend fun sync(): SyncReport
}

data class SyncReport(
    val adapterId: String,
    val pushed: Int = 0,
    val pulled: Int = 0,
    val deleted: Int = 0,
    val conflictsResolved: Int = 0,
    val syncedAt: Int = 0,
)

sealed interface SyncState {
    data object Idle : SyncState
    data object Syncing : SyncState
    data class RateLimited(val untilEpochSec: Int) : SyncState
    data class Error(val message: String) : SyncState
}

class RateLimitException(
    val retryAfterSeconds: Int,
    message: String = "Rate limited (HTTP 429), retry after ${retryAfterSeconds}s",
) : Exception(message)
