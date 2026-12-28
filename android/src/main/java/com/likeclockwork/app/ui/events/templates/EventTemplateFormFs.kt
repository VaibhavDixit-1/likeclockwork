package com.likeclockwork.app.ui.events.templates

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.checklists.ChecklistsPickerFs
import com.likeclockwork.app.ui.daytime_picker.DaytimePickerSheet
import com.likeclockwork.app.ui.form.FormInput
import com.likeclockwork.app.ui.form.button.FormButton
import com.likeclockwork.app.ui.form.padding.FormPaddingBottom
import com.likeclockwork.app.ui.form.padding.FormPaddingSectionSection
import com.likeclockwork.app.ui.form.padding.FormPaddingTop
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.navigation.picker.NavigationPickerItem
import com.likeclockwork.app.ui.shortcuts.ShortcutsPickerFs
import com.likeclockwork.app.ui.timer.TimerSheet
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.db.EventTemplateDb
import com.likeclockwork.shared.vm.events.templates.EventTemplateFormVm

@Composable
fun EventTemplateFormFs(
    initEventTemplateDb: EventTemplateDb?,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        EventTemplateFormVm(
            initEventTemplateDb = initEventTemplateDb,
        )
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
            )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            state = scrollState,
        ) {

            item {

                FormPaddingTop()

                FormInput(
                    initText = state.text,
                    placeholder = state.textPlaceholder,
                    onChange = { newText ->
                        vm.setText(newText)
                    },
                    isFirst = true,
                    isLast = true,
                    isAutoFocus = false,
                    imeAction = ImeAction.Done,
                )

                FormPaddingSectionSection()

                FormButton(
                    title = state.daytimeTitle,
                    isFirst = true,
                    isLast = true,
                    note = state.daytimeNote,
                    noteColor = if (state.daytimeUi == null) c.red else c.secondaryText,
                    onClick = {
                        navigationFs.push {
                            DaytimePickerSheet(
                                title = state.daytimeTitle,
                                doneText = "Done",
                                daytimeUi = state.daytimeUiPicker,
                                withRemove = false,
                                onDone = { newDaytime ->
                                    vm.setDaytime(newDaytime)
                                },
                                onRemove = {},
                            )
                        }
                    },
                )

                FormPaddingSectionSection()

                FormButton(
                    title = state.activityTitle,
                    isFirst = true,
                    isLast = false,
                    note = state.activityNote,
                    noteColor = if (state.activityDb == null) c.red else c.secondaryText,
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

                FormButton(
                    title = state.timerTitle,
                    isFirst = false,
                    isLast = true,
                    note = state.timerNote,
                    noteColor = if (state.timerSeconds == null) c.red else c.secondaryText,
                    withArrow = true,
                    onClick = {
                        navigationFs.push {
                            TimerSheet(
                                title = state.timerTitle,
                                doneTitle = "Done",
                                initSeconds = state.timerSecondsPicker,
                                hints = state.activityDb?.buildTimerHints() ?: emptyList(),
                                onDone = { newTimerSeconds ->
                                    vm.setTimer(seconds = newTimerSeconds)
                                },
                            )
                        }
                    },
                )

                FormPaddingSectionSection()

                FormButton(
                    title = state.checklistsTitle,
                    isFirst = true,
                    isLast = false,
                    note = state.checklistsNote,
                    withArrow = true,
                    onClick = {
                        navigationFs.push {
                            ChecklistsPickerFs(
                                initChecklistsDb = state.checklistsDb,
                                onDone = { newChecklistsDb ->
                                    vm.setChecklists(newChecklistsDb)
                                }
                            )
                        }
                    },
                )

                FormButton(
                    title = state.shortcutsTitle,
                    isFirst = false,
                    isLast = true,
                    note = state.shortcutsNote,
                    withArrow = true,
                    onClick = {
                        navigationFs.push {
                            ShortcutsPickerFs(
                                initShortcutsDb = state.shortcutsDb,
                                onDone = { newShortcutsDb ->
                                    vm.setShortcuts(newShortcutsDb)
                                }
                            )
                        }
                    },
                )

                val eventTemplateDb: EventTemplateDb? = vm.initEventTemplateDb
                if (eventTemplateDb != null) {
                    FormPaddingSectionSection()
                    FormButton(
                        title = state.deleteText,
                        titleColor = c.red,
                        isFirst = true,
                        isLast = true,
                        onClick = {
                            vm.delete(
                                eventTemplateDb = eventTemplateDb,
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

private fun buildActivitiesPickerItems(
    activitiesUi: List<EventTemplateFormVm.ActivityUi>,
    selectedActivityDb: ActivityDb?,
): List<NavigationPickerItem<ActivityDb>> = activitiesUi.map { activityUi ->
    NavigationPickerItem(
        title = activityUi.title,
        isSelected = selectedActivityDb?.id == activityUi.activityDb.id,
        item = activityUi.activityDb,
    )
}
