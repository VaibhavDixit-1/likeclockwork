package com.likeclockwork.shared.vm.calendar

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlinx.datetime.plus
import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.Cache
import com.likeclockwork.shared.db.EventDb
import com.likeclockwork.shared.textFeatures
import com.likeclockwork.shared.vm.Vm

class CalendarVm(
    private val includeHistory: Boolean = false,
) : Vm<CalendarVm.State>() {

    data class State(
        val months: List<Month>,
        val weekTitles: List<WeekTitle>,
    )

    override val state = MutableStateFlow(
        State(
            months = listOf(), // todo preload
            weekTitles = listOf(
                WeekTitle("MO", true),
                WeekTitle("TU", true),
                WeekTitle("WE", true),
                WeekTitle("TH", true),
                WeekTitle("FR", true),
                WeekTitle("SA", false),
                WeekTitle("SU", false),
            )
        )
    )

    init {

        val scopeVm = scopeVm()

        EventDb.selectAscByTimeFlow().onEach { eventsDb ->

            // todo lazy loading
            val todayTime = UnixTime()

            val dayEventsDbMap = eventsDb.groupBy { it.getLocalTime().localDay }

            val firstCalendarTime = if (includeHistory) Cache.firstIntervalDb.unixTime() else todayTime
            val initDay = LocalDate(firstCalendarTime.year(), firstCalendarTime.month(), 1)
            val currentMonthOffset = (todayTime.year() - initDay.year) * 12 + todayTime.month() - initDay.month.number
            val lastMonthOffset = if (includeHistory) currentMonthOffset else currentMonthOffset + 24
            val todayUnixDay = UnixTime().localDay

            val months: List<Month> = (0..lastMonthOffset).map { inMonths ->

                val firstDay = initDay.plus(DatePeriod(months = inMonths))
                val lastDay = firstDay.plus(DatePeriod(months = 1, days = -1))

                val firstDayUnixDay: Int = firstDay.toEpochDays().toInt()

                val days: List<Month.Day> = (firstDay.day..lastDay.day)
                    .mapIndexed { idx, dayOfMonth ->
                        val unixDay: Int = firstDayUnixDay + idx
                        val allPreviews: List<String> =
                            (dayEventsDbMap[unixDay] ?: listOf()).map { it.text.textFeatures().textNoFeatures }
                        val previews: List<String> = if (allPreviews.size > 3)
                            allPreviews.take(2) + "+${allPreviews.size - 2}"
                        else
                            allPreviews + (0 until (3 - allPreviews.size)).map { "" }
                        val weekRem = unixDay % 7
                        Month.Day(
                            unixDay = unixDay,
                            title = "$dayOfMonth",
                            previews = previews,
                            isBusiness = !(weekRem == 2 || weekRem == 3),
                            isToday = todayUnixDay == unixDay,
                        )
                    }

                val monthDays: MutableList<Month.Day?> = mutableListOf()
                val emptyStartDaysCount = firstDay.dayOfWeek.ordinal
                monthDays.addAll(arrayOfNulls<Month.Day>(emptyStartDaysCount))
                monthDays.addAll(days)
                val emptyEndDaysCount = monthDays.size % 7
                if (emptyEndDaysCount > 0)
                    monthDays.addAll(arrayOfNulls<Month.Day>(7 - emptyEndDaysCount))

                val month = Month(
                    title = UnixTime.monthNames3[firstDay.month.number - 1] +
                        if (includeHistory) " ${firstDay.year}" else "",
                    weeks = monthDays.chunked(7),
                    emptyStartDaysCount = emptyStartDaysCount,
                    emptyEndDaysCount = 7 - 1 - emptyStartDaysCount,
                )
                month
            }

            state.update { it.copy(months = months) }
        }.launchIn(scopeVm)
    }

    ///

    data class Month(
        val title: String,
        val weeks: List<List<Day?>>,
        val emptyStartDaysCount: Int,
        val emptyEndDaysCount: Int,
    ) {
        data class Day(
            val unixDay: Int,
            val title: String,
            val previews: List<String>,
            val isBusiness: Boolean,
            val isToday: Boolean,
        )
    }

    data class WeekTitle(
        val title: String,
        val isBusiness: Boolean,
    )
}
