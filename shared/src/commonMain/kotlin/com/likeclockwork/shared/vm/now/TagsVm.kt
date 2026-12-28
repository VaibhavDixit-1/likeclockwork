package com.likeclockwork.shared.vm.now

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.db.ProjectDb
import com.likeclockwork.shared.db.TagDb
import com.likeclockwork.shared.vm.Vm

class TagsVm : Vm<TagsVm.State>() {

    data class TagRow(
        val tag: TagDb,
        val mapping: String,
    )

    data class State(
        val tags: List<TagRow>,
    )

    override val state = MutableStateFlow(State(tags = emptyList()))

    init {
        combine(
            TagDb.selectAllFlow(),
            ActivityDb.selectAllFlow(),
            ProjectDb.selectAllFlow(),
        ) { tags, activities, projects ->
            val activitiesById = activities.associateBy { it.id }
            val projectsById = projects.associateBy { it.id }
            val rows = tags.map { tag ->
                val mapping = when {
                    tag.activity_id != null ->
                        activitiesById[tag.activity_id]?.name ?: "Missing activity"
                    tag.project_id != null ->
                        projectsById[tag.project_id]?.name ?: "Missing project"
                    else -> "Unmapped"
                }
                TagRow(tag = tag, mapping = mapping)
            }
            State(tags = rows)
        }.launchIn(scopeVm())
    }
}
