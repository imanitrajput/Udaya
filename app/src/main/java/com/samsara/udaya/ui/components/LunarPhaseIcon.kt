package com.samsara.udaya.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.samsara.udaya.R
import com.samsara.udaya.ui.theme.LocalUdayaAccents

@DrawableRes
fun lunarPhaseDrawableRes(illuminationPercent: Int, isWaxing: Boolean): Int {
    val pct = illuminationPercent.coerceIn(0, 100)
    return when {
        pct <= 6 -> R.drawable.ic_widget_moon_new
        pct >= 94 -> R.drawable.ic_widget_moon_full
        isWaxing && pct < 38 -> R.drawable.ic_moon_waxing_crescent
        isWaxing && pct <= 62 -> R.drawable.ic_moon_first_quarter
        isWaxing -> R.drawable.ic_moon_waxing_gibbous
        pct > 62 -> R.drawable.ic_moon_waning_gibbous
        pct >= 38 -> R.drawable.ic_moon_last_quarter
        else -> R.drawable.ic_moon_waning_crescent
    }
}

/**
 * Renders the accurate lunar phase silhouette (New → Crescent → Quarter → Gibbous → Full → Waning)
 * directly with Compose Canvas using exact illumination % and waxing/waning direction.
 */
@Composable
fun LunarPhaseIcon(
    illuminationPercent: Int,
    isWaxing: Boolean,
    size: Dp = 20.dp,
    tint: Color = LocalUdayaAccents.current.moonGlow,
    modifier: Modifier = Modifier
) {
    val pct = (illuminationPercent.coerceIn(0, 100)) / 100f
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f - 1.dp.toPx()
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val circleRect = Rect(center.x - r, center.y - r, center.x + r, center.y + r)

        // Subtle dark disc background
        drawCircle(color = tint.copy(alpha = 0.16f), radius = r, center = center)

        if (pct >= 0.94f) {
            drawCircle(color = tint, radius = r, center = center)
        } else if (pct <= 0.06f) {
            drawCircle(
                color = tint.copy(alpha = 0.85f),
                radius = r,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )
        } else {
            // Draw illuminated half first (right half when waxing, left half when waning)
            val startAngle = if (isWaxing) -90f else 90f
            val path = Path().apply {
                arcTo(circleRect, startAngle, 180f, forceMoveTo = false)
                // Terminator ellipse half-width rx = r * |1 - 2*pct|
                val k = 2f * pct - 1f // -1 (new) -> 0 (quarter) -> +1 (full)
                val rx = (r * kotlin.math.abs(k)).coerceAtLeast(0.5f)
                val innerRect = Rect(center.x - rx, center.y - r, center.x + rx, center.y + r)
                // If waxing gibbous (k>0) or waning gibbous (k>0), sweep outward; else carve inward
                val sweep = when {
                    isWaxing && k > 0 -> 180f
                    isWaxing && k <= 0 -> -180f
                    !isWaxing && k > 0 -> 180f
                    else -> -180f
                }
                val innerStart = if (isWaxing) 90f else -90f
                arcTo(innerRect, innerStart, sweep, forceMoveTo = false)
                close()
            }
            drawPath(path = path, color = tint)
            drawCircle(
                color = tint.copy(alpha = 0.4f),
                radius = r,
                center = center,
                style = Stroke(width = 0.9.dp.toPx())
            )
        }
    }
}
