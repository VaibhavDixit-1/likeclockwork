package com.likeclockwork.shared.vm.history.form

import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.DialogsManager
import com.likeclockwork.shared.UiException

object HistoryFormUtils {

    fun deleteIntervalUi(
        intervalDb: IntervalDb,
        dialogsManager: DialogsManager,
        onSuccess: suspend () -> Unit,
    ) {
        dialogsManager.confirmation(
            message = "Are you sure you want to delete \"${intervalDb.noteOrActivityName()}\"",
            buttonText = "Delete",
            onConfirm = {
                launchExIo {
                    try {
                        intervalDb.delete()
                        onSuccess()
                    } catch (e: UiException) {
                        dialogsManager.alert(e.uiMessage)
                    }
                }
            },
        )
    }

    fun makeTimeNote(
        time: Int,
        withToday: Boolean,
    ): String {
        val today: Int = UnixTime().localDay
        val unixTime = UnixTime(time)
        return if (today == unixTime.localDay) {
            (if (withToday) "Today " else "") +
            unixTime.getStringByComponents(
                listOf(
                    UnixTime.StringComponent.hhmm24,
                )
            )
        } else {
            unixTime.getStringByComponents(
                listOf(
                    UnixTime.StringComponent.dayOfMonth,
                    UnixTime.StringComponent.space,
                    UnixTime.StringComponent.month3,
                    UnixTime.StringComponent.comma,
                    UnixTime.StringComponent.space,
                    UnixTime.StringComponent.dayOfWeek3,
                    UnixTime.StringComponent.space,
                    UnixTime.StringComponent.hhmm24,
                )
            )
        }
    }
}
