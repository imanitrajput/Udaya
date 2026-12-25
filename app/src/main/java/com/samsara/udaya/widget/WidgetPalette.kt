package com.samsara.udaya.widget

import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider
import com.samsara.udaya.domain.model.WidgetThemeMode

data class WidgetPalette(
    val background: ColorProvider,
    val surfaceTile: ColorProvider,
    val primary: ColorProvider,
    val onSurface: ColorProvider,
    val onSurfaceVariant: ColorProvider,
    val badgeContainer: ColorProvider,
    val badgeContent: ColorProvider
)

object WidgetThemeHelper {
    fun paletteFor(mode: WidgetThemeMode): WidgetPalette = when (mode) {
        WidgetThemeMode.LIGHT -> WidgetPalette(
            background = ColorProvider(Color(0xFFFFF8F6)),
            surfaceTile = ColorProvider(Color(0xFFF5E5DD)),
            primary = ColorProvider(Color(0xFF954A16)),
            onSurface = ColorProvider(Color(0xFF221A16)),
            onSurfaceVariant = ColorProvider(Color(0xFF54433A)),
            badgeContainer = ColorProvider(Color(0xFFFDC6A8)),
            badgeContent = ColorProvider(Color(0xFF4A2916))
        )
        WidgetThemeMode.DARK -> WidgetPalette(
            background = ColorProvider(Color(0xFF1A1F33)),
            surfaceTile = ColorProvider(Color(0xFF24293D)),
            primary = ColorProvider(Color(0xFFFFC5A6)),
            onSurface = ColorProvider(Color(0xFFFFF1E6)),
            onSurfaceVariant = ColorProvider(Color(0xFFDAC2B6)),
            badgeContainer = ColorProvider(Color(0xFF4E3222)),
            badgeContent = ColorProvider(Color(0xFFFFD6A5))
        )
        WidgetThemeMode.TRANSPARENT -> WidgetPalette(
            background = ColorProvider(Color.Transparent),
            surfaceTile = ColorProvider(Color(0x33000000)),
            primary = ColorProvider(Color(0xFFFFD6A5)),
            onSurface = ColorProvider(Color.White),
            onSurfaceVariant = ColorProvider(Color(0xE6F2ECE7)),
            badgeContainer = ColorProvider(Color(0x55000000)),
            badgeContent = ColorProvider(Color.White)
        )
    }
}
