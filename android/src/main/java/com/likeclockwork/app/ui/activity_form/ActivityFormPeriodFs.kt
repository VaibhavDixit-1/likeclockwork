package com.likeclockwork.app.ui.activity_form

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.form.padding.FormPaddingTop
import com.likeclockwork.app.ui.form.plain.FormPlainButtonSelection
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.vm.activity_form.ActivityFormPeriodVm

@Composable
fun ActivityFormPeriodFs(
    initActivityDbPeriod: ActivityDb.Period,
    onDone: (ActivityDb.Period) -> Unit,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        ActivityFormPeriodVm(
            initActivityDbPeriod = initActivityDbPeriod,
        )
    }

    Screen {

        val scrollState = rememberLazyListState()

        Header(
            title = state.title,
            scrollState = scrollState,
            actionButton = HeaderActionButton(
                text = state.doneText,
                isEnabled = true,
                onClick = {
                    val period: ActivityDb.Period = state.buildPeriodOrNull(
                        dialogsManager = navigationFs,
                    ) ?: return@HeaderActionButton
                    onDone(period)
                    navigationLayer.close()
                },
            ),
            cancelButton = HeaderCancelButton(
                text = "Cancel",
                onClick = {
                    navigationLayer.close()
                },
            )
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f),
            state = scrollState,
        ) {

            item {

                FormPaddingTop()

                vm.daysOfWeek.forEachIndexed { idx, dayOfWeek ->
                    FormPlainButtonSelection(
                        title = dayOfWeek.title,
                        isSelected = dayOfWeek.id in state.selectedDaysOfWeek,
                        isFirst = idx == 0,
                        modifier = Modifier,
                        onClick = {
                            vm.toggleDayOfWeek(dayOfWeek = dayOfWeek)
                        },
                    )
                }
            }
        }
    }
}
