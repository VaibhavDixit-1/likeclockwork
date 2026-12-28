package com.likeclockwork.app

import androidx.compose.ui.graphics.Color
import com.likeclockwork.shared.ColorRgba

fun ColorRgba.toColor() =
    Color(r, g, b, a)
