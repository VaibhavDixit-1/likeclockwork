package com.likeclockwork.app.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likeclockwork.app.ui.HStack
import com.likeclockwork.app.ui.H_PADDING_HALF
import com.likeclockwork.app.ui.VStack
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.onePx
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.roundedShape
import com.likeclockwork.app.ui.Divider
import com.likeclockwork.app.ui.SpacerW1
import com.likeclockwork.app.ui.calendar.list.CalendarListItemView
import com.likeclockwork.app.ui.events.EventFormFs
import com.likeclockwork.app.ui.history.form.HistoryFormFs
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.shared.vm.calendar.CalendarDayVm
import com.likeclockwork.shared.UnixTime.StringComponent
import com.likeclockwork.shared.textFeatures

@Composable
fun CalendarDayView(
    unixDay: Int,
) {

    val navigationFs = LocalNavigationFs.current

    val (_, state) = rememberVm(unixDay) {
        CalendarDayVm(
            unixDay = unixDay,
        )
    }

    VStack(
        modifier = Modifier
            // Ignore swipe to action overflow
            .clipToBounds()
            .background(c.fg, com.likeclockwork.app.ui.squircleShape),
    ) {

        Divider(color = c.blue)

        HStack(
            modifier = Modifier
                .padding(horizontal = H_PADDING_HALF)
                .padding(top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Text(
                text = state.inNote,
                color = c.white,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )

            SpacerW1()

            Text(
                text = state.newEventText,
                modifier = Modifier
                    .clip(roundedShape)
                    .background(c.blue)
                    .clickable {
                        navigationFs.push {
                            EventFormFs(
                                initEventDb = null,
                                initText = null,
                                initTime = state.initTime,
                                onDone = {},
                            )
                        }
                    }
                    .padding(horizontal = 10.dp)
                    .padding(top = 2.dp + onePx, bottom = 2.dp),
                color = c.white,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        state.intervals.forEach { interval ->
            HStack(
                modifier = Modifier.fillMaxWidth().padding(horizontal = H_PADDING_HALF, vertical = 3.dp)
                    .background(c.gray5, roundedShape)
                    .clickable {
                        navigationFs.push {
                            HistoryFormFs(initIntervalDb = interval, withNoteAutoFocus = false)
                        }
                    }.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(interval.unixTime().getStringByComponents(StringComponent.hhmm24), color = c.blue, fontSize = 12.sp)
                Text(
                    text = "${interval.selectActivityDbCached().name.textFeatures().textNoFeatures} · ${(interval.note ?: "").textFeatures().textNoFeatures.ifBlank { "No note" }}",
                    modifier = Modifier.padding(start = 10.dp),
                    color = c.text,
                    fontSize = 13.sp,
                    maxLines = 1,
                )
            }
        }

        state.itemsUi.forEachIndexed { idx, itemUi ->
            val isFirst: Boolean = idx == 0
            when (itemUi) {
                is CalendarDayVm.ItemUi.EventUi -> {
                    key("event_${itemUi.calendarListEventUi.eventDb.id}") {
                        CalendarListItemView(
                            eventUi = itemUi.calendarListEventUi,
                            withTopDivider = !isFirst,
                            clip = RectangleShape,
                            modifier = Modifier,
                        )
                    }
                }
            }
        }
    }
}
