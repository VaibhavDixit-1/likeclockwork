package com.likeclockwork.shared

import com.likeclockwork.shared.db.ActivityDb

data class ActivityUi(
    val activityDb: ActivityDb,
) {

    val symbol: Symbol =
        activityDb.symbolOrDefault()

    val colorRgba: ColorRgba =
        activityDb.colorRgba
}
