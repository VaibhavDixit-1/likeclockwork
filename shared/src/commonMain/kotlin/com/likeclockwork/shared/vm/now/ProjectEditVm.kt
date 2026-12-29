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

class ProjectEditVm(
    private val projectId: String?,
) : Vm<ProjectEditVm.State>() {

    data class State(
        val project: ProjectDb?,
        val activities: List<ActivityDb>,
        val error: String?,
    )

    override val state = MutableStateFlow(
        State(
            project = null,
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
                project = projectId?.let { id -> projects.firstOrNull { it.id == id } },
                activities = activities.filter { !it.isArchived },
                error = state.value.error,
            )
        }
            .onEach { state.value = it }
            .launchIn(scopeVm())
    }

    fun save(name: String, activityId: Int?, dueDate: String?) {
        if (name.isBlank())
            return
        launchExIo {
            try {
                val currentProjectId = projectId
                if (currentProjectId == null) {
                    ProjectDb.insert(
                        name = name,
                        activityId = activityId,
                        dueDate = dueDate,
                    )
                } else {
                    ProjectDb.update(
                        id = currentProjectId,
                        name = name,
                        activityId = activityId,
                        dueDate = dueDate,
                    )
                }
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun archive() {
        val project = state.value.project ?: return
        launchExIo {
            try {
                project.archive()
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun unarchive() {
        val project = state.value.project ?: return
        launchExIo {
            try {
                project.unarchive()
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
