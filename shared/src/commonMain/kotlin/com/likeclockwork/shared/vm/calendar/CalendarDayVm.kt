package com.likeclockwork.shared.vm.calendar

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.Cache
import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.db.EventDb
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.vm.Vm

class CalendarDayVm(
    private val unixDay: Int,
) : Vm<CalendarDayVm.State>() {

    data class State(
        val initTime: Int,
        val itemsUi: List<ItemUi>,
        val intervals: List<IntervalDb>,
        val inNote: String,
    ) {
        val newEventText = "New Event"
    }

    override val state = MutableStateFlow(
        State(
            initTime = UnixTime.byLocalDay(unixDay).time + (12 * 3_600),
            itemsUi = buildItemsUi(unixDay, Cache.eventsDb),
            intervals = emptyList(),
            inNote = run {
                val today = UnixTime().localDay
                val diff = unixDay - today
                if (diff == 0)
                    "Today"
                else if (diff == 1)
                    "Tomorrow"
                else if (diff > 1)
                    "In $diff days"
                else if (diff == -1)
                    "Yesterday"
                else // < -1
                    "${diff * -1} days ago"
            },
        )
    )

    init {
        val scopeVm = scopeVm()
        combine(
            EventDb.selectAscByTimeFlow(),
            IntervalDb.selectBetweenTimeDescFlow(
                UnixTime.byLocalDay(unixDay).localDayStartTime(),
                UnixTime.byLocalDay(unixDay + 1).localDayStartTime() - 1,
            ),
        ) { eventsDb, intervals ->
            state.update {
                it.copy(
                    itemsUi = buildItemsUi(unixDay, eventsDb),
                    intervals = intervals,
                )
            }
        }.launchIn(scopeVm)
    }

    ///

    sealed class ItemUi {

        data class EventUi(
            val calendarListEventUi: CalendarListVm.EventUi,
        ) : ItemUi()

    }
}

private fun buildItemsUi(
    unixDay: Int,
    allEventsDb: List<EventDb>,
): List<CalendarDayVm.ItemUi> =
    allEventsDb.filter { it.getLocalTime().localDay == unixDay }.map { eventDb ->
        CalendarDayVm.ItemUi.EventUi(CalendarListVm.EventUi(eventDb))
    }
