package com.likeclockwork.shared

import kotlinx.coroutines.flow.MutableSharedFlow
import com.likeclockwork.shared.db.ShortcutDb

object ShortcutPerformer {

    val flow = MutableSharedFlow<ShortcutDb>()

    fun perform(shortcutDb: ShortcutDb) {
        launchExIo {
            flow.emit(shortcutDb)
        }
    }
}

fun ShortcutDb.performUi() {
    ShortcutPerformer.perform(this)
}
