package com.likeclockwork.shared.widget

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import com.likeclockwork.shared.db.ChecklistItemDb
import com.likeclockwork.shared.db.IntervalDb
import com.likeclockwork.shared.ioScope
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

object WidgetFlow {

    val flow = MutableStateFlow<String?>(null)

    private var job: Job? = null

    @OptIn(ExperimentalUuidApi::class)
    fun startSafe() {
        job?.cancel()
        job = ioScope().launch {
            try {
                combine(
                    ChecklistItemDb.anyChangeFlow(),
                    IntervalDb.anyChangeFlow(),
                ) { _, _ ->
                    flow.emit(Uuid.random().toHexString())
                }.collect()
            } catch (_: Exception) {
            }
        }
    }
}
