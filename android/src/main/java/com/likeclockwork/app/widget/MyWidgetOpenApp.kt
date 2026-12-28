package com.likeclockwork.app.widget

import android.content.Context
import android.content.Intent
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.actionStartActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.likeclockwork.shared.ioScope
import com.likeclockwork.shared.reportApi

object MyWidgetOpenApp {

    val key = ActionParameters.Key<String>("MyWidget")
    val flow = MutableStateFlow<AppAction?>(null)

    fun emitFlow(action: AppAction?) {
        ioScope().launch {
            flow.emit(action)
        }
    }

    fun buildAction(
        context: Context,
        appAction: AppAction?,
    ): Action {
        val intent: Intent =
            context.packageManager.getLaunchIntentForPackage(context.packageName)!!.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        return actionStartActivity(
            intent = intent,
            parameters = actionParametersOf(key to (appAction?.raw ?: ""))
        )
    }

    sealed class AppAction(
        val raw: String,
    ) {

        companion object {

            fun parse(raw: String): AppAction? = when {
                raw == "open-calendar" -> OpenCalendar
                raw == "" -> null
                else -> {
                    reportApi("MyWidgetOpenApp.AppAction.parse(): Invalid App Action $raw")
                    return null
                }
            }
        }

        ///

        object OpenCalendar : AppAction("open-calendar")
    }
}
