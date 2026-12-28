package com.likeclockwork.shared.vm.now

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.vm.Vm

class ActivitiesVm : Vm<ActivitiesVm.State>() {

    data class State(
        val activities: List<ActivityDb>,
        val error: String?,
    )

    override val state = MutableStateFlow(
        State(
            activities = emptyList(),
            error = null,
        )
    )

    init {
        ActivityDb.selectAllFlow()
            .onEach { activities ->
                state.update { it.copy(activities = activities) }
            }
            .launchIn(scopeVm())
    }

    fun archive(activityDb: ActivityDb) {
        if (activityDb.isOther) {
            state.update { it.copy(error = "Other cannot be archived") }
            return
        }
        launchExIo {
            try {
                activityDb.archive()
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun unarchive(activityDb: ActivityDb) {
        launchExIo {
            try {
                activityDb.unarchive()
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun clearError() {
        state.update { it.copy(error = null) }
    }

    private suspend fun setError(e: Throwable) {
        onUi {
            state.update { it.copy(error = e.message ?: "Error") }
        }
    }
}
