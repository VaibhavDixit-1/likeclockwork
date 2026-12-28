package com.likeclockwork.shared

import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.db.IntervalDb

data class IntervalUi(
    val intervalDb: IntervalDb,
    val activityDb: ActivityDb,
)
