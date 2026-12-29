package com.likeclockwork.shared.vm.now

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.db.ProjectDb
import com.likeclockwork.shared.db.TagDb
import com.likeclockwork.shared.db.TaskTagDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.vm.Vm

class TagsVm : Vm<TagsVm.State>() {

    data class TagRow(
        val tag: TagDb,
        val mapping: String,
        val taskCount: Int,
    )

    data class State(
        val tags: List<TagRow>,
        val error: String?,
    )

    override val state = MutableStateFlow(State(tags = emptyList(), error = null))

    init {
        combine(
            TagDb.selectAllFlow(),
            TaskTagDb.selectAllFlow(),
            ActivityDb.selectAllFlow(),
            ProjectDb.selectAllFlow(),
        ) { tags, taskTags, activities, projects ->
            val activitiesById = activities.associateBy { it.id }
            val projectsById = projects.associateBy { it.id }
            val countsByTag = taskTags.groupingBy { it.tag }.eachCount()
            val rows = tags.map { tag ->
                val mapping = when {
                    tag.activity_id != null ->
                        activitiesById[tag.activity_id]?.name ?: "Missing activity"
                    tag.project_id != null ->
                        projectsById[tag.project_id]?.name ?: "Missing project"
                    else -> "Unmapped"
                }
                TagRow(
                    tag = tag,
                    mapping = mapping,
                    taskCount = countsByTag[tag.name] ?: 0,
                )
            }
            State(tags = rows, error = state.value.error)
        }
            .onEach { state.value = it }
            .launchIn(scopeVm())
    }

    fun addTag(name: String) {
        if (name.isBlank())
            return
        launchExIo {
            try {
                TagDb.ensure(name)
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
