package com.likeclockwork.app.ui.summary

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.Dp
import com.likeclockwork.app.MainActivity
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.calendar.CalendarView
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.vm.summary.SummaryCalendarVm

@Composable
fun SummaryCalendarFs(
    selectedStartTime: UnixTime,
    selectedFinishTime: UnixTime,
    onSelected: (UnixTime, UnixTime) -> Unit,
) {
    val mainActivity = LocalActivity.current as MainActivity
    val statusBarHeight: Dp = mainActivity.statusBarHeightFlow.collectAsState().value
    val navigationLayer = com.likeclockwork.app.ui.navigation.LocalNavigationLayer.current
    val (vm, state) = rememberVm(selectedStartTime.localDay, selectedFinishTime.localDay) {
        SummaryCalendarVm(selectedStartTime, selectedFinishTime)
    }

    Screen {
        CalendarView(
            modifier = Modifier.fillMaxSize().padding(top = statusBarHeight),
            monthOnly = true,
            selectedDays = state.selectedDays,
            onDateSelected = { time ->
                vm.selectDate(time) { start, finish ->
                    onSelected(start, finish)
                    navigationLayer.close()
                }
            },
        )
    }
}
