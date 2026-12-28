package com.likeclockwork.shared.vm.events.templates

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.Cache
import com.likeclockwork.shared.TextFeatures
import com.likeclockwork.shared.db.ChecklistDb
import com.likeclockwork.shared.db.EventTemplateDb
import com.likeclockwork.shared.db.ShortcutDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.DaytimeUi
import com.likeclockwork.shared.textFeatures
import com.likeclockwork.shared.toTimerHintNote
import com.likeclockwork.shared.DialogsManager
import com.likeclockwork.shared.UiException
import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.vm.Vm

class EventTemplateFormVm(
    val initEventTemplateDb: EventTemplateDb?,
) : Vm<EventTemplateFormVm.State>() {

    data class State(
        val title: String,
        val doneText: String,
        val textFeatures: TextFeatures,
        val daytimeUi: DaytimeUi?,
    ) {

        val daytimeTitle = "Time"
        val daytimeNote: String =
            daytimeUi?.text ?: "Not Selected"
        val daytimeUiPicker: DaytimeUi =
            daytimeUi ?: DaytimeUi(hour = 12, minute = 0)

        val text: String = textFeatures.textNoFeatures
        val textPlaceholder = "Text"

        val deleteText = "Delete Template"

        val activityDb: ActivityDb? = textFeatures.activityDb
        val activityTitle = "Activity"
        val activityNote: String =
            activityDb?.name?.textFeatures()?.textNoFeatures ?: "Not Selected"
        val activitiesUi: List<ActivityUi> =
            Cache.activitiesDb.map { ActivityUi(it) }

        val timerSeconds: Int? = when (val timerType = textFeatures.timerType) {
            is TextFeatures.TimerType.Timer -> timerType.seconds
            is TextFeatures.TimerType.OverdueTimer -> null
            is TextFeatures.TimerType.Stopwatch -> null
            null -> null
        }
        val timerSecondsPicker: Int = timerSeconds ?: (45 * 60)
        val timerTitle = "Timer"
        val timerNote: String =
            timerSeconds?.toTimerHintNote(isShort = false) ?: "Not Selected"

        val checklistsDb: List<ChecklistDb> = textFeatures.checklistsDb
        val checklistsTitle = "Checklists"
        val checklistsNote: String =
            if (checklistsDb.isEmpty()) "None"
            else checklistsDb.joinToString(", ") { it.name }

        val shortcutsDb: List<ShortcutDb> = textFeatures.shortcutsDb
        val shortcutsTitle = "Shortcuts"
        val shortcutsNote: String =
            if (shortcutsDb.isEmpty()) "None"
            else shortcutsDb.joinToString(", ") { it.name }
    }

    override val state = MutableStateFlow(
        State(
            title = if (initEventTemplateDb != null) "Edit Template" else "New Template",
            doneText = "Save",
            textFeatures = (initEventTemplateDb?.text ?: "").textFeatures(),
            daytimeUi = initEventTemplateDb?.daytime?.let { DaytimeUi.byDaytime(it) },
        )
    )

    fun setText(text: String) {
        state.update {
            it.copy(textFeatures = it.textFeatures.copy(textNoFeatures = text))
        }
    }

    fun setDaytime(daytimeUi: DaytimeUi) {
        state.update { it.copy(daytimeUi = daytimeUi) }
    }

    fun setActivity(activityDb: ActivityDb?) {
        state.update {
            it.copy(textFeatures = it.textFeatures.copy(activityDb = activityDb))
        }
    }

    fun setTimer(seconds: Int) {
        state.update {
            it.copy(
                textFeatures = it.textFeatures.copy(
                    timerType = TextFeatures.TimerType.Timer(seconds),
                )
            )
        }
    }

    fun setChecklists(checklistsDb: List<ChecklistDb>) {
        state.update {
            it.copy(textFeatures = it.textFeatures.copy(checklistsDb = checklistsDb))
        }
    }

    fun setShortcuts(shortcutsDb: List<ShortcutDb>) {
        state.update {
            it.copy(textFeatures = it.textFeatures.copy(shortcutsDb = shortcutsDb))
        }
    }

    fun save(
        dialogsManager: DialogsManager,
        onSuccess: () -> Unit,
    ): Unit = launchExIo {
        try {
            val eventTemplateDb: EventTemplateDb? = initEventTemplateDb
            val daytime: Int =
                state.value.daytimeUi?.seconds ?: throw UiException("Time is not set")
            val textFeatures: TextFeatures =
                state.value.textFeatures
            val textWithFeatures: String =
                textFeatures.textWithFeatures()
            if (textFeatures.textNoFeatures.isBlank())
                throw UiException("Text is empty")
            if (textFeatures.activityDb == null)
                throw UiException("Activity not selected")
            if (textFeatures.timerType == null)
                throw UiException("Timer not selected")
            if (eventTemplateDb != null)
                eventTemplateDb.updateWithValidation(daytime, textWithFeatures)
            else
                EventTemplateDb.insertWithValidation(daytime, textWithFeatures)
            onUi {
                onSuccess()
            }
        } catch (e: UiException) {
            dialogsManager.alert(e.uiMessage)
        }
    }

    fun delete(
        eventTemplateDb: EventTemplateDb,
        dialogsManager: DialogsManager,
        onSuccess: () -> Unit,
    ) {
        val text: String =
            eventTemplateDb.text.textFeatures().textNoFeatures
        dialogsManager.confirmation(
            message = "Remove \"$text\" from templates?",
            buttonText = "Delete",
            onConfirm = {
                launchExIo {
                    eventTemplateDb.backupable__delete()
                    onUi {
                        onSuccess()
                    }
                }
            },
        )
    }

    ///

    data class ActivityUi(
        val activityDb: ActivityDb,
    ) {
        val title: String =
            activityDb.name.textFeatures().textNoFeatures
    }
}
