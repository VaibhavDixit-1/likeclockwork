package com.likeclockwork.app.ui.activity_form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.toColor
import com.likeclockwork.app.ui.HStack
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.ZStack
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.checklists.ChecklistsPickerFs
import com.likeclockwork.app.ui.color_picker.ColorPickerFs
import com.likeclockwork.app.ui.daytime_picker.DaytimePickerSheet
import com.likeclockwork.app.ui.form.FormHeader
import com.likeclockwork.app.ui.form.FormInput
import com.likeclockwork.app.ui.form.FormSwitch
import com.likeclockwork.app.ui.form.button.FormButton
import com.likeclockwork.app.ui.form.button.FormButtonArrowView
import com.likeclockwork.app.ui.form.button.FormButtonSymbol
import com.likeclockwork.app.ui.form.button.FormButtonView
import com.likeclockwork.app.ui.form.padding.FormPaddingBottom
import com.likeclockwork.app.ui.form.padding.FormPaddingHeaderSection
import com.likeclockwork.app.ui.form.padding.FormPaddingSectionHeader
import com.likeclockwork.app.ui.form.padding.FormPaddingSectionSection
import com.likeclockwork.app.ui.form.padding.FormPaddingTop
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.navigation.picker.NavigationPickerItem
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.roundedShape
import com.likeclockwork.app.ui.shortcuts.ShortcutsPickerFs
import com.likeclockwork.app.ui.symbol.SymbolPickerFs
import com.likeclockwork.app.ui.timer.TimerSheet
import com.likeclockwork.shared.ColorRgba
import com.likeclockwork.shared.Symbol
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.vm.activity_form.ActivityFormVm

@Composable
fun ActivityFormFs(
    activityDb: ActivityDb?,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        ActivityFormVm(
            initActivityDb = activityDb,
        )
    }

    val colorRgba: ColorRgba =
        state.colorRgba
    val color: Color =
        remember(colorRgba) { colorRgba.toColor() }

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
                isEnabled = state.isDoneEnabled,
                onClick = {
                    vm.save(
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
            modifier = Modifier
                .weight(1f),
            state = scrollState,
        ) {

            item {

                FormPaddingTop()

                FormInput(
                    initText = state.name,
                    placeholder = state.namePlaceholder,
                    onChange = { newName ->
                        vm.setName(newName)
                    },
                    isFirst = true,
                    isLast = true,
                    isAutoFocus = activityDb == null,
                    imeAction = ImeAction.Done,
                )

                FormPaddingSectionHeader()

                FormHeader(state.goalHeader)

                val isChecklistGoalType: Boolean =
                    (state.goalTypeUi == ActivityFormVm.GoalTypeUi.Checklist)

                FormButton(
                    title = state.goalTypeTitle,
                    isFirst = true,
                    isLast = state.goalTypeUi == null,
                    note = state.goalTypeNote,
                    withArrow = true,
                    onClick = {
                        navigationFs.picker(
                            title = state.goalTypeTitle,
                            items = buildGoalTypesPickerItems(
                                goalTypesUi = state.goalTypesUi,
                                selectedGoalTypeUi = state.goalTypeUi,
                            ),
                            onDone = { pickerItem ->
                                vm.setGoalType(pickerItem.item)
                            },
                        )
                    },
                )

                if (state.goalTypeUi == ActivityFormVm.GoalTypeUi.Timer) {
                    FormButton(
                        title = state.goalTimerTitle,
                        isFirst = false,
                        isLast = true,
                        note = state.goalTimerNote,
                        withArrow = true,
                        onClick = {
                            navigationFs.push {
                                TimerSheet(
                                    title = state.goalTimerTitle,
                                    doneTitle = "Done",
                                    initSeconds = state.goalTimerSeconds,
                                    hints = state.initActivityDb?.buildTimerHints() ?: emptyList(),
                                    onDone = { newSeconds ->
                                        vm.setGoalTimer(seconds = newSeconds)
                                    },
                                )
                            }
                        },
                    )
                }

                if (state.goalTypeUi == ActivityFormVm.GoalTypeUi.Counter) {
                    FormButton(
                        title = state.goalCounterTitle,
                        isFirst = false,
                        isLast = true,
                        note = state.goalCounterNote,
                        withArrow = true,
                        onClick = {
                            navigationFs.picker(
                                title = state.goalCounterTitle,
                                items = buildGoalCounterPickerItems(
                                    goalCountItemsUi = state.goalCountItemsUi,
                                    selectedGoalCount = state.goalCounterCount,
                                ),
                                onDone = { pickerItem ->
                                    vm.setGoalCounter(pickerItem.item.count)
                                },
                            )
                        },
                    )
                }

                if (!isChecklistGoalType) {
                    FormPaddingSectionHeader()
                }

                FormButton(
                    title = "Checklist",
                    isFirst = !isChecklistGoalType,
                    isLast = true,
                    note = state.checklistsNote,
                    noteColor = if (isChecklistGoalType && state.checklistsDb.isEmpty()) c.red else null,
                    withArrow = true,
                    onClick = {
                        navigationFs.push {
                            ChecklistsPickerFs(
                                initChecklistsDb = state.checklistsDb,
                                onDone = { newChecklistsDb ->
                                    vm.setChecklistsDb(newChecklistsDb)
                                },
                            )
                        }
                    },
                )

                FormPaddingSectionHeader()

                FormHeader("TIMER")

                FormPaddingHeaderSection()

                FormButton(
                    title = state.timerTypeTitle,
                    isFirst = true,
                    isLast = !state.showFixedTimerPicker && !state.showDaytimeTimerPicker,
                    note = state.timerTypeUi.title,
                    withArrow = true,
                    onClick = {
                        navigationFs.picker(
                            title = state.timerTypeTitle,
                            items = buildTimerTypesPickerItems(
                                timerTypeItemsUi = state.timerTypesUi,
                                selectedTimerTypeUi = state.timerTypeUi,
                            ),
                            onDone = { pickerItem ->
                                vm.setTimerType(pickerItem.item)
                            },
                        )
                    },
                )

                if (state.showFixedTimerPicker) {
                    FormButton(
                        title = state.fixedTimerTitle,
                        isFirst = false,
                        isLast = true,
                        note = state.fixedTimerNote,
                        withArrow = true,
                        onClick = {
                            navigationFs.push {
                                TimerSheet(
                                    title = state.fixedTimerTitle,
                                    doneTitle = "Done",
                                    initSeconds = state.fixedTimer,
                                    hints = emptyList(),
                                    onDone = { seconds ->
                                        vm.setFixedTimer(newFixedTimer = seconds)
                                    },
                                )
                            }
                        },
                    )
                }

                if (state.showDaytimeTimerPicker) {
                    FormButton(
                        title = state.daytimeTimerTitle,
                        isFirst = false,
                        isLast = true,
                        note = state.daytimeTimerNote,
                        withArrow = true,
                        onClick = {
                            navigationFs.push {
                                DaytimePickerSheet(
                                    title = state.daytimeTimerTitle,
                                    doneText = "Done",
                                    daytimeUi = state.timerDaytimeUi,
                                    withRemove = false,
                                    onDone = { daytimePickerUi ->
                                        vm.setDaytimeTimer(daytimePickerUi)
                                    },
                                    onRemove = {},
                                )
                            }
                        },
                    )
                }

                FormPaddingSectionSection()

                FormButton(
                    title = state.periodTitle,
                    isFirst = true,
                    isLast = false,
                    note = state.periodNote,
                    withArrow = true,
                    onClick = {
                        navigationFs.push {
                            ActivityFormPeriodFs(
                                initActivityDbPeriod = state.period,
                                onDone = { newPeriod ->
                                    vm.setPeriod(newPeriod = newPeriod)
                                },
                            )
                        }
                    },
                )

                FormButton(
                    title = state.parentActivityTitle,
                    isFirst = false,
                    isLast = false,
                    note = state.parentActivityUi?.title ?: "None",
                    withArrow = true,
                    onClick = {
                        navigationFs.picker(
                            title = state.parentActivityTitle,
                            items = buildActivitiesPickerItems(
                                activitiesUi = state.parentActivitiesUi,
                                selectedActivityUi = state.parentActivityUi,
                            ),
                            onDone = { newActivity ->
                                vm.setParentActivityUi(newActivity.item)
                            },
                        )
                    },
                )

                fun showSymbolPicker() {
                    navigationFs.push {
                        SymbolPickerFs(
                            onPick = { symbol ->
                                vm.setSymbol(symbol)
                            },
                        )
                    }
                }

                val symbol: Symbol? = state.symbol
                if (symbol == null) {
                    FormButton(
                        title = state.iconTitle,
                        isFirst = false,
                        isLast = false,
                        note = "Not Selected",
                        noteColor = c.red,
                        withArrow = true,
                        onClick = {
                            showSymbolPicker()
                        },
                    )
                } else {
                    FormButtonSymbol(
                        title = state.iconTitle,
                        symbol = symbol,
                        color = c.secondaryText,
                        withArrow = true,
                        isFirst = false,
                        isLast = false,
                        onClick = {
                            showSymbolPicker()
                        },
                    )
                }

                FormButtonView(
                    title = state.colorTitle,
                    titleColor = null,
                    isFirst = false,
                    isLast = false,
                    modifier = Modifier,
                    rightView = {
                        HStack(
                            verticalAlignment = CenterVertically,
                        ) {
                            ZStack(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(28.dp)
                                    .clip(roundedShape)
                                    .background(color),
                            )
                            FormButtonArrowView()
                        }
                    },
                    onClick = {
                        navigationFs.push {
                            ColorPickerFs(
                                title = state.colorPickerTitle,
                                examplesUi = state.buildColorPickerExamplesUi(),
                                onDone = { newColorRgba ->
                                    vm.setColorRgba(newColorRgba = newColorRgba)
                                },
                            )
                        }
                    },
                    onLongClick = null,
                )

                FormButton(
                    title = state.pomodoroTitle,
                    isFirst = false,
                    isLast = false,
                    note = state.pomodoroNote,
                    withArrow = true,
                    onClick = {
                        navigationFs.picker(
                            title = state.pomodoroTitle,
                            items = buildPomodoroPickerItems(
                                pomodoroItemsUi = state.pomodoroItemsUi,
                                selectedPomodoroTimer = state.pomodoroTimer,
                            ),
                            onDone = { newPomodoroItemUi ->
                                vm.setPomodoroTimer(newPomodoroItemUi.item.timer)
                            },
                        )
                    },
                )

                FormButton(
                    title = "Timer Hints",
                    isFirst = false,
                    isLast = false,
                    note = state.timerHintsNote,
                    withArrow = true,
                    onClick = {
                        navigationFs.push {
                            ActivityFormTimerHintsFs(
                                initTimerHints = state.timerHints,
                                onDone = { newTimerHints ->
                                    vm.setTimerHints(newTimerHints)
                                },
                            )
                        }
                    },
                )

                FormButton(
                    title = "Shortcuts",
                    isFirst = false,
                    isLast = false,
                    note = state.shortcutsNote,
                    withArrow = true,
                    onClick = {
                        navigationFs.push {
                            ShortcutsPickerFs(
                                initShortcutsDb = state.shortcutsDb,
                                onDone = { newShortcutsDb ->
                                    vm.setShortcutsDb(newShortcutsDb)
                                },
                            )
                        }
                    },
                )

                FormSwitch(
                    title = state.keepScreenOnTitle,
                    isEnabled = state.keepScreenOn,
                    isFirst = false,
                    isLast = true,
                    onChange = { newKeepScreenOn ->
                        vm.setKeepScreenOn(newKeepScreenOn = newKeepScreenOn)
                    },
                )

                if (activityDb != null) {
                    FormPaddingSectionSection()
                    FormButton(
                        title = "Delete Activity",
                        titleColor = c.red,
                        isFirst = true,
                        isLast = true,
                        onClick = {
                            vm.delete(
                                activityDb = activityDb,
                                dialogsManager = navigationFs,
                                onSuccess = {
                                    navigationLayer.close()
                                },
                            )
                        },
                    )
                }

                FormPaddingBottom(
                    withNavigation = true,
                )
            }
        }
    }
}

private fun buildGoalTypesPickerItems(
    goalTypesUi: List<ActivityFormVm.GoalTypeUi>,
    selectedGoalTypeUi: ActivityFormVm.GoalTypeUi?,
): List<NavigationPickerItem<ActivityFormVm.GoalTypeUi?>> {
    val list = mutableListOf<NavigationPickerItem<ActivityFormVm.GoalTypeUi?>>()
    list.add(
        NavigationPickerItem(
            title = "None",
            isSelected = selectedGoalTypeUi == null,
            item = null,
        )
    )
    goalTypesUi.forEach { goalTypeUi ->
        list.add(
            NavigationPickerItem(
                title = goalTypeUi.title,
                isSelected = selectedGoalTypeUi == goalTypeUi,
                item = goalTypeUi,
            )
        )
    }
    return list
}

private fun buildGoalCounterPickerItems(
    goalCountItemsUi: List<ActivityFormVm.GoalCountUi>,
    selectedGoalCount: Int,
): List<NavigationPickerItem<ActivityFormVm.GoalCountUi>> {
    return goalCountItemsUi.map { goalCountUi ->
        NavigationPickerItem(
            title = goalCountUi.title,
            isSelected = selectedGoalCount == goalCountUi.count,
            item = goalCountUi,
        )
    }
}

private fun buildActivitiesPickerItems(
    activitiesUi: List<ActivityFormVm.ActivityUi>,
    selectedActivityUi: ActivityFormVm.ActivityUi?,
): List<NavigationPickerItem<ActivityFormVm.ActivityUi?>> {
    val list = mutableListOf<NavigationPickerItem<ActivityFormVm.ActivityUi?>>()
    list.add(
        NavigationPickerItem(
            title = "None",
            isSelected = selectedActivityUi == null,
            item = null,
        )
    )
    activitiesUi.forEach { activityUi ->
        list.add(
            NavigationPickerItem(
                title = activityUi.title,
                isSelected = selectedActivityUi?.activityDb?.id == activityUi.activityDb.id,
                item = activityUi,
            )
        )
    }
    return list
}

private fun buildTimerTypesPickerItems(
    timerTypeItemsUi: List<ActivityFormVm.TimerTypeUi>,
    selectedTimerTypeUi: ActivityFormVm.TimerTypeUi,
): List<NavigationPickerItem<ActivityFormVm.TimerTypeUi>> {
    return timerTypeItemsUi.map { timerTypeItemUi ->
        NavigationPickerItem(
            title = timerTypeItemUi.title,
            isSelected = selectedTimerTypeUi == timerTypeItemUi,
            item = timerTypeItemUi,
        )
    }
}

private fun buildPomodoroPickerItems(
    pomodoroItemsUi: List<ActivityFormVm.PomodoroItemUi>,
    selectedPomodoroTimer: Int,
): List<NavigationPickerItem<ActivityFormVm.PomodoroItemUi>> {
    return pomodoroItemsUi.map { pomodoroItemUi ->
        NavigationPickerItem(
            title = pomodoroItemUi.title,
            isSelected = selectedPomodoroTimer == pomodoroItemUi.timer,
            item = pomodoroItemUi,
        )
    }
}
