package com.likeclockwork.shared.vm.now

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.db.ProjectDb
import com.likeclockwork.shared.db.TagDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.vm.Vm

class TagEditVm(
    private val tagName: String,
) : Vm<TagEditVm.State>() {

    data class State(
        val tag: TagDb?,
        val activities: List<ActivityDb>,
        val projects: List<ProjectDb>,
        val error: String?,
    )

    override val state = MutableStateFlow(
        State(
            tag = null,
            activities = emptyList(),
            projects = emptyList(),
            error = null,
        )
    )

    init {
        combine(
            TagDb.selectAllFlow(),
            ActivityDb.selectAllFlow(),
            ProjectDb.selectAllFlow(),
        ) { tags, activities, projects ->
            State(
                tag = tags.firstOrNull { it.name == tagName },
                activities = activities,
                projects = projects,
                error = state.value.error,
            )
        }
            .onEach { state.value = it }
            .launchIn(scopeVm())
    }

    fun mapToActivity(activityId: Int) {
        launchExIo {
            try {
                TagDb.setMapping(
                    name = tagName,
                    activityId = activityId,
                    projectId = null,
                )
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun mapToProject(projectId: String) {
        launchExIo {
            try {
                TagDb.setMapping(
                    name = tagName,
                    activityId = null,
                    projectId = projectId,
                )
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun clearMapping() {
        launchExIo {
            try {
                TagDb.setMapping(
                    name = tagName,
                    activityId = null,
                    projectId = null,
                )
            } catch (e: Throwable) {
                setError(e)
            }
        }
    }

    fun deleteTag() {
        launchExIo {
            try {
                TagDb.delete(tagName)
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
