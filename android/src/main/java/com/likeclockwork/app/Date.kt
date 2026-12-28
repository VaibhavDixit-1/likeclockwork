package com.likeclockwork.app

import com.likeclockwork.shared.UnixTime
import java.util.Date

fun Date.toUnixTime() =
    UnixTime((this.time / 1_000L).toInt())
