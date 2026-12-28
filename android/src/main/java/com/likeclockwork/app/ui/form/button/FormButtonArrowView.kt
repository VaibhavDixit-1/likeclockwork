package com.likeclockwork.app.ui.form.button

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.H_PADDING
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.halfDpFloor
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons

@Composable
fun FormButtonArrowView(
    color: Color? = null,
) {
    AppIcon(
        icon = AppIcons.chevronRight,
        contentDescription = "Expand",
        tint = color ?: c.tertiaryText,
        modifier = Modifier
            .offset(y = -halfDpFloor)
            .padding(end = H_PADDING - 2.dp - halfDpFloor),
        size = 12.dp,
    )
}
