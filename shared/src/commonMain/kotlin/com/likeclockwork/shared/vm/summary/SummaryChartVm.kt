package com.likeclockwork.shared.vm.summary

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.PieChart
import com.likeclockwork.shared.launchEx
import com.likeclockwork.shared.vm.Vm

class SummaryChartVm(
    activitiesUi: List<SummaryVm.ActivityUi>,
) : Vm<SummaryChartVm.State>() {

    data class State(
        val pieItems: List<PieChart.ItemData>,
    )

    override val state = MutableStateFlow(
        State(
            pieItems = emptyList(),
        )
    )

    init {
        scopeVm().launchEx {
            val items = activitiesUi.map { activityUi ->
                val activityDb = activityUi.activityDb
                val seconds = activityUi.seconds
                PieChart.ItemData(
                    id = "${activityDb.id}",
                    value = seconds.toDouble(),
                    color = activityDb.colorRgba,
                    title = activityUi.title,
                    shortTitle = activityUi.title,
                    subtitleTop = "${(activityUi.ratio * 100).toInt()}%",
                    subtitleBottom = activityUi.totalTimeString,
                    customData = activityUi.perDayString,
                )
            }
            state.update {
                it.copy(pieItems = items)
            }
        }
    }
}
