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

private val DefaultMoonLit = Color(0xFFFFDA8A)
private val DefaultMoonShadow = Color(0xFF283044).copy(alpha = 0.85f)
private val DefaultMoonBorder = Color(0xFF283044).copy(alpha = 0.28f)
private val DefaultFullMoonBorder = Color(0xFF9C7228).copy(alpha = 0.35f)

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
 * Renders an accurate lunar phase disc (New -> Crescent -> Quarter -> Gibbous -> Full -> Waning)
 * with luminous contrast on both light and dark surfaces.
 */
@Composable
fun LunarPhaseIcon(
    illuminationPercent: Int,
    isWaxing: Boolean,
    size: Dp = 20.dp,
    tint: Color = DefaultMoonLit,
    shadowColor: Color = DefaultMoonShadow,
    borderColor: Color = DefaultMoonBorder,
    modifier: Modifier = Modifier
) {
    val pct = (illuminationPercent.coerceIn(0, 100)) / 100f
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f - 1.dp.toPx()
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val circleRect = Rect(center.x - r, center.y - r, center.x + r, center.y + r)

        drawCircle(color = shadowColor, radius = r, center = center)

        if (pct >= 0.94f) {
            drawCircle(color = tint, radius = r, center = center)
            drawCircle(
                color = if (borderColor == DefaultMoonBorder) DefaultFullMoonBorder else borderColor,
                radius = r,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        } else if (pct <= 0.06f) {
            drawCircle(
                color = tint.copy(alpha = 0.85f),
                radius = r,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )
        } else {
            val startAngle = if (isWaxing) -90f else 90f
            val path = Path().apply {
                arcTo(circleRect, startAngle, 180f, forceMoveTo = false)
                val k = 2f * pct - 1f
                val rx = (r * kotlin.math.abs(k)).coerceAtLeast(0.5f)
                val innerRect = Rect(center.x - rx, center.y - r, center.x + rx, center.y + r)
                val sweep = if (k > 0) 180f else -180f
                val innerStart = if (isWaxing) 90f else -90f
                arcTo(innerRect, innerStart, sweep, forceMoveTo = false)
                close()
            }
            drawPath(path = path, color = tint)
            drawCircle(
                color = borderColor,
                radius = r,
                center = center,
                style = Stroke(width = 0.9.dp.toPx())
            )
        }
    }
}
