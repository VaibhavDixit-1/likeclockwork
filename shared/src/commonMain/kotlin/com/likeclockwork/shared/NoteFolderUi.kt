package com.likeclockwork.shared

import com.likeclockwork.shared.db.NoteFolderDb

data class NoteFolderUi(
    val noteFolderDb: NoteFolderDb,
) {
    val symbol: Symbol =
        noteFolderDb.symbolOrDefault()
}
