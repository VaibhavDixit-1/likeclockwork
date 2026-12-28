package com.likeclockwork.app.ui.symbol

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.shared.Symbol

@Composable
fun SymbolIconView(
    icon: Symbol.Icon,
    color: Color,
    size: Dp,
    modifier: Modifier,
) {
    AppIcon(
        icon = icon.appIconRef(),
        contentDescription = icon.iconEnum.name,
        modifier = modifier,
        size = size,
        tint = color,
    )
}
