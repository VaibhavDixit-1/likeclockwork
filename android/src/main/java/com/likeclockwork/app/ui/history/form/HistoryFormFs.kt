package com.likeclockwork.app.ui.history.form

import android.widget.NumberPicker
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.likeclockwork.app.ui.H_PADDING_HALF
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.dpToPx
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.SpacerW1
import com.likeclockwork.app.ui.HStack
import com.likeclockwork.app.ui.daytime_picker.MinutePrecisionRow
import com.likeclockwork.app.ui.VStack
import com.likeclockwork.app.ui.footer.Footer
import com.likeclockwork.app.ui.footer.FooterPlainButton
import com.likeclockwork.app.ui.form.FormInput
import com.likeclockwork.app.ui.form.FormItemView
import com.likeclockwork.app.ui.form.button.FormButton
import com.likeclockwork.app.ui.form.padding.FormPaddingSectionSection
import com.likeclockwork.app.ui.form.padding.FormPaddingTop
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.navigation.picker.NavigationPickerItem
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.vm.history.form.HistoryFormUtils
import com.likeclockwork.shared.vm.history.form.HistoryFormVm

@Composable
fun HistoryFormFs(
    initIntervalDb: IntervalDb,
    withNoteAutoFocus: Boolean,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        HistoryFormVm(
            initIntervalDb = initIntervalDb,
        )
    }

    val noteText = remember {
        mutableStateOf(state.noteInit)
    }

    Screen(
        modifier = Modifier
            .imePadding(),
    ) {

        val scrollState = rememberLazyListState()

        Header(
            title = state.title,
            scrollState = scrollState,
            actionButton = HeaderActionButton(
                text = state.doneText,
                isEnabled = true,
                onClick = {
                    vm.save(
                        note = noteText.value,
                        dialogsManager = navigationFs,
                        onSuccess = {
                            navigationLayer.close()
                        },
                    )
                },
            ),
            cancelButton = HeaderCancelButton(
                text = "Cancel",
                onClick = {
                    navigationLayer.close()
                },
            ),
        )

        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .weight(1f),
        ) {

            item {

                FormPaddingTop()

                FormInput(
                    initText = noteText.value,
                    placeholder = state.notePlaceholder,
                    onChange = { text ->
                        noteText.value = text
                    },
                    isFirst = true,
                    isLast = true,
                    isAutoFocus = withNoteAutoFocus,
                    imeAction = ImeAction.Done,
                )

                FormPaddingSectionSection()

                FormButton(
                    title = state.activityTitle,
                    isFirst = true,
                    isLast = false,
                    note = state.activityNote,
                    noteColor = c.secondaryText,
                    withArrow = true,
                    onClick = {
                        navigationFs.picker(
                            title = state.activityTitle,
                            items = buildActivitiesPickerItems(
                                activitiesUi = state.activitiesUi,
                                selectedActivityDb = state.activityDb,
                            ),
                            onDone = { newActivity ->
                                vm.setActivity(newActivity.item)
                            },
                        )
                    },
                )

                FormItemView(
                    isFirst = false,
                    isLast = false,
                    modifier = Modifier,
                    content = {
                        VStack(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = H_PADDING_HALF, vertical = 12.dp),
                        ) {
                            Text("Timer", color = c.secondaryText)
                            HStack(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                listOf("Stopwatch", "Countdown").forEach { option ->
                                    Text(
                                        option,
                                        modifier = Modifier.weight(1f).clickable {
                                            val duration = state.timerRaw.takeIf { it > 0 } ?: 25 * 60
                                            vm.setTimerRaw(if (option == "Countdown") duration else 0)
                                        }.padding(vertical = 10.dp),
                                        color = if ((option == "Countdown") == (state.timerRaw > 0)) c.blue else c.secondaryText,
                                    )
                                }
                            }
                            if (state.timerRaw > 0) {
                                HStack(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Text("−5 min", modifier = Modifier.clickable { vm.setTimerRaw(state.timerRaw - 300) }.padding(10.dp), color = c.secondaryText)
                                    Text("${state.timerRaw / 60} min", modifier = Modifier.weight(1f), color = c.text, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    Text("+5 min", modifier = Modifier.clickable { vm.setTimerRaw(state.timerRaw + 300) }.padding(10.dp), color = c.secondaryText)
                                }
                            }
                        }
                    },
                )

                val minutePrecision = remember { mutableIntStateOf(5) }
                val timerItemsUi = remember(state.initIntervalDb.time, minutePrecision.intValue) {
                    HistoryFormVm.makeTimerItemsUi(state.initIntervalDb.time, minutePrecision.intValue)
                }
                val formTimeItemIdx: MutableState<Int> = remember(timerItemsUi) {
                    mutableStateOf(timerItemsUi.indexOfFirst { it.time == state.time })
                }

                val formTimeItemIdxValue: Int = formTimeItemIdx.value
                LaunchedEffect(formTimeItemIdxValue) {
                    vm.setTime(timerItemsUi[formTimeItemIdxValue].time)
                }

                FormItemView(
                    isFirst = false,
                    isLast = true,
                    modifier = Modifier,
                    content = {
                        VStack {
                            AndroidView(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 80.dp),
                                factory = { context ->
                                    NumberPicker(context).apply {
                                        setOnValueChangedListener { _, _, new -> formTimeItemIdx.value = new }
                                        displayedValues = timerItemsUi.map { it.title }.toTypedArray()
                                        textSize = dpToPx(18f).toFloat()
                                        wrapSelectorWheel = false
                                        minValue = 0
                                        maxValue = timerItemsUi.size - 1
                                        value = formTimeItemIdx.value
                                    }
                                },
                                update = { picker ->
                                    picker.setOnValueChangedListener { _, _, new -> formTimeItemIdx.value = new }
                                    picker.displayedValues = null
                                    picker.minValue = 0
                                    picker.maxValue = timerItemsUi.size - 1
                                    picker.displayedValues = timerItemsUi.map { it.title }.toTypedArray()
                                    picker.value = formTimeItemIdx.value
                                },
                            )
                            MinutePrecisionRow(
                                precision = minutePrecision.intValue,
                                onPrecisionChange = { minutePrecision.intValue = it },
                                modifier = Modifier.align(androidx.compose.ui.Alignment.End).padding(end = 16.dp, bottom = 8.dp),
                            )
                        }
                    },
                )
            }
        }

        // todo nullable?
        val intervalDb: IntervalDb? = state.initIntervalDb
        if (intervalDb != null) {

            Footer(
                scrollState = scrollState,
                contentModifier = Modifier
                    .padding(horizontal = H_PADDING_HALF),
            ) {

                FooterPlainButton(
                    text = "Delete",
                    color = c.red,
                    onClick = {
                        vm.delete(
                            intervalDb = intervalDb,
                            dialogsManager = navigationFs,
                            onSuccess = {
                                navigationLayer.close()
                            },
                        )
                    },
                )

            }
        }
    }
}

private fun buildActivitiesPickerItems(
    activitiesUi: List<HistoryFormVm.ActivityUi>,
    selectedActivityDb: ActivityDb?,
): List<NavigationPickerItem<ActivityDb>> = activitiesUi.map { activityUi ->
    NavigationPickerItem(
        title = activityUi.title,
        isSelected = selectedActivityDb?.id == activityUi.activityDb.id,
        item = activityUi.activityDb,
    )
}
