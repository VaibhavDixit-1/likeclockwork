package com.likeclockwork.shared.widget

import com.likeclockwork.shared.TextFeatures
import com.likeclockwork.shared.db.ChecklistDb
import com.likeclockwork.shared.db.ChecklistItemDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.textFeatures

data class WidgetChecklistUi(
    val checklistDb: ChecklistDb,
    val itemsUi: List<ItemUi>,
) {

    class ItemUi(
        val itemDb: ChecklistItemDb,
    ) {

        val textFeatures: TextFeatures =
            itemDb.text.textFeatures()

        val text: String =
            textFeatures.textNoFeatures

        fun toggle() {
            launchExIo {
                itemDb.toggle()
            }
        }
    }
}
