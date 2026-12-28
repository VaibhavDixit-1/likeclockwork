package com.likeclockwork.shared.widget

import com.likeclockwork.shared.Cache
import com.likeclockwork.shared.IntervalUi
import com.likeclockwork.shared.TextFeatures
import com.likeclockwork.shared.TimerStateUi
import com.likeclockwork.shared.db.ChecklistDb
import com.likeclockwork.shared.db.ChecklistItemDb
import com.likeclockwork.shared.vm.home.buttons.HomeButtonUi
import com.likeclockwork.shared.vm.home.buttons.HomeButtonsVm

data class WidgetUi(
    val timerStateUi: TimerStateUi,
    val widgetChecklistUi: WidgetChecklistUi?,
    val homeButtonsUi: List<HomeButtonUi>,
    val height: Float,
) {

    companion object {

        suspend fun build(
            width: Float,
            rowHeight: Float,
            spacing: Float,
        ): WidgetUi {

            val lastIntervalDb = Cache.lastIntervalDb
            val timerStateUi = TimerStateUi(
                intervalUi = IntervalUi(
                    intervalDb = lastIntervalDb,
                    activityDb = lastIntervalDb.selectActivityDbCached(),
                ),
                isPurple = false,
            )

            val tfForTriggers: TextFeatures =
                timerStateUi.tfForTriggers
            val checklistDb: ChecklistDb? =
                tfForTriggers.checklistsDb.firstOrNull()
            val widgetChecklistUi: WidgetChecklistUi? =
                if (checklistDb == null) null
                else WidgetChecklistUi(
                    checklistDb = checklistDb,
                    itemsUi = ChecklistItemDb.selectSorted()
                        .filter { it.list_id == checklistDb.id }
                        .map { WidgetChecklistUi.ItemUi(it) },
                )

            val homeButtonsUi: List<HomeButtonUi> = HomeButtonsVm.buildButtonsUi(
                width = width,
                rowHeight = rowHeight,
                spacing = spacing,
            )

            return WidgetUi(
                timerStateUi = timerStateUi,
                widgetChecklistUi = widgetChecklistUi,
                homeButtonsUi = homeButtonsUi,
                height = (homeButtonsUi.maxOfOrNull { it.sort.rowIdx }?.plus(1) ?: 0) * rowHeight,
            )
        }
    }
}
