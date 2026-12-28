package com.likeclockwork.shared

import kotlin.time.Clock

fun timeMls(): Long =
    Clock.System.now().toEpochMilliseconds()
