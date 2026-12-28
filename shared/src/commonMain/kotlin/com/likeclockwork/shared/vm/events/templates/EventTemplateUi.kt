package com.likeclockwork.shared.vm.events.templates

import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.db.EventTemplateDb
import com.likeclockwork.shared.textFeatures

data class EventTemplateUi(
    val eventTemplateDb: EventTemplateDb,
) {

    val shortText: String =
        eventTemplateDb.text.textFeatures().textNoFeatures.let {
            if (it.length <= 17) it else it.substring(0..14) + ".."
        }

    val timeForEventForm: Int =
        UnixTime().localDayStartTime() + eventTemplateDb.daytime
}
