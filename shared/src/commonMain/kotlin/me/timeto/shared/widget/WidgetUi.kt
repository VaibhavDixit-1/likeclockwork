package me.timeto.shared.widget

import me.timeto.shared.Cache
import me.timeto.shared.IntervalUi
import me.timeto.shared.TextFeatures
import me.timeto.shared.TimerStateUi
import me.timeto.shared.db.ChecklistDb
import me.timeto.shared.db.ChecklistItemDb
import me.timeto.shared.vm.home.buttons.HomeButtonUi
import me.timeto.shared.vm.home.buttons.HomeButtonsVm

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
