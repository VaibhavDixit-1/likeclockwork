package com.likeclockwork.shared.vm.home.settings.buttons

import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.textFeatures

sealed class HomeSettingsButtonType {

    data class Activity(
        val activityDb: ActivityDb,
    ) : HomeSettingsButtonType() {

        val note: String =
            activityDb.name.textFeatures().textNoFeatures
    }

    object Empty : HomeSettingsButtonType()
}
