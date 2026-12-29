package com.likeclockwork.app.ui.symbol

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.likeclockwork.shared.Symbol

@Composable
fun SymbolLetterView(
    letter: Symbol.Letter,
    color: Color,
    size: TextUnit,
    modifier: Modifier,
) {
    Text(
        text = letter.letter,
        modifier = modifier,
        fontWeight = FontWeight.Bold,
        color = color,
        fontSize = size,
    )
}
