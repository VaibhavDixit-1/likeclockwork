package com.likeclockwork.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Material 3 expressive theme for the migrated screens (Now, Calendar).
 * Pure AMOLED black backgrounds; containers lift in near-black steps.
 * Old screens keep Material 2 — do not reuse this there.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LikeClockworkTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = Color(0xFF0A84FF),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF00337A),
        onPrimaryContainer = Color(0xFFD6E4FF),
        secondary = Color(0xFF9AA7BA),
        onSecondary = Color.Black,
        secondaryContainer = Color(0xFF2A2E35),
        onSecondaryContainer = Color(0xFFDDE3EA),
        tertiary = Color(0xFF30D158),
        onTertiary = Color.Black,
        tertiaryContainer = Color(0xFF0C3B1E),
        onTertiaryContainer = Color(0xFFC8F5D5),
        error = Color(0xFFFF453A),
        onError = Color.White,
        errorContainer = Color(0xFF5A1512),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color.Black,
        onBackground = Color(0xFFF2F2F7),
        surface = Color.Black,
        onSurface = Color(0xFFF2F2F7),
        surfaceVariant = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFFAEAEB8),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0A0A0C),
        surfaceContainer = Color(0xFF121214),
        surfaceContainerHigh = Color(0xFF1C1C1E),
        surfaceContainerHighest = Color(0xFF26262B),
        outline = Color(0xFF3A3A40),
        outlineVariant = Color(0xFF2C2C30),
        scrim = Color.Black,
    )
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(20.dp),
        ),
        content = content,
    )
}
