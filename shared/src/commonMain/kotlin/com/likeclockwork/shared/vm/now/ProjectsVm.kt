package com.likeclockwork.shared.vm.now

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.db.ProjectDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.vm.Vm

class ProjectsVm : Vm<ProjectsVm.State>() {

    data class State(
        val projects: List<ProjectDb>,
        val activities: List<ActivityDb>,
        val error: String?,
    )

    override val state = MutableStateFlow(
        State(
            projects = emptyList(),
            activities = emptyList(),
            error = null,
        )
    )

    init {
        combine(
            ProjectDb.selectAllFlow(),
            ActivityDb.selectAllFlow(),
        ) { projects, activities ->
            State(
                projects = projects,
                activities = activities,
                error = state.value.error,
            )
        }
            .onEach { state.value = it }
            .launchIn(scopeVm())
    }

    fun createProject(name: String, activityId: Int?, dueDate: String?) {
        if (name.isBlank())
            return
        launchExIo {
            try {
                ProjectDb.insert(
                    name = name,
                    activityId = activityId,
                    dueDate = dueDate,
                )
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun archive(projectDb: ProjectDb) {
        launchExIo {
            try {
                projectDb.archive()
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun unarchive(projectDb: ProjectDb) {
        launchExIo {
            try {
                projectDb.unarchive()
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
