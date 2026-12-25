package com.samsara.udaya.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.samsara.udaya.ui.theme.LocalUdayaAccents
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated horizon arc showing the sun's progress between sunrise and sunset,
 * paired with a crescent/gibbous moon silhouette.
 */
@Composable
fun CelestialHorizonGraphic(
    dayProgress: Float,
    illuminationPercent: Int,
    isWaxing: Boolean,
    modifier: Modifier = Modifier
) {
    val accents = LocalUdayaAccents.current
    val horizonColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
    val arcBgColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
    val sunColor = accents.sunArc
    val moonColor = accents.moonGlow
    val bgMaskColor = MaterialTheme.colorScheme.surfaceContainerHigh

    val animatedProgress by animateFloatAsState(
        targetValue = dayProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1000),
        label = "sunProgress"
    )

    Canvas(modifier = modifier.size(width = 84.dp, height = 58.dp)) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.80f
        val leftX = w * 0.08f
        val rightX = w * 0.92f
        val span = rightX - leftX
        val radiusX = span * 0.5f
        val radiusY = h * 0.48f
        val cx = w * 0.5f

        // Horizon baseline
        drawLine(
            color = horizonColor,
            start = Offset(w * 0.03f, horizonY),
            end = Offset(w * 0.97f, horizonY),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Dashed full horizon arc
        val fullArc = Path().apply {
            moveTo(leftX, horizonY)
            for (i in 1..40) {
                val theta = PI * (1.0 - i / 40.0)
                lineTo(
                    (cx + radiusX * cos(theta)).toFloat(),
                    (horizonY - radiusY * sin(theta)).toFloat()
                )
            }
        }
        drawPath(
            path = fullArc,
            color = arcBgColor,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        )

        // Active sun progress arc
        val steps = (40 * animatedProgress).toInt().coerceAtLeast(1)
        val activeArc = Path().apply {
            moveTo(leftX, horizonY)
            for (i in 1..steps) {
                val frac = (i / 40f).coerceAtMost(animatedProgress)
                val theta = PI * (1.0 - frac)
                lineTo(
                    (cx + radiusX * cos(theta)).toFloat(),
                    (horizonY - radiusY * sin(theta)).toFloat()
                )
            }
        }
        drawPath(
            path = activeArc,
            color = sunColor,
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
        )

        // Sun dot
        val sunTheta = PI * (1.0 - animatedProgress)
        val sunCenter = Offset(
            (cx + radiusX * cos(sunTheta)).toFloat(),
            (horizonY - radiusY * sin(sunTheta)).toFloat()
        )
        drawCircle(color = sunColor.copy(alpha = 0.25f), radius = 8.dp.toPx(), center = sunCenter)
        drawCircle(color = sunColor, radius = 4.5.dp.toPx(), center = sunCenter)

        // Moon phase emblem at upper right
        val moonCenter = Offset(w * 0.72f, h * 0.22f)
        val moonR = 7.dp.toPx()
        val frac = (illuminationPercent / 100f).coerceIn(0f, 1f)
        if (frac >= 0.94f) {
            drawCircle(color = moonColor, radius = moonR, center = moonCenter)
        } else if (frac <= 0.06f) {
            drawCircle(
                color = moonColor.copy(alpha = 0.7f),
                radius = moonR,
                center = moonCenter,
                style = Stroke(width = 1.6.dp.toPx())
            )
        } else {
            drawCircle(color = moonColor, radius = moonR, center = moonCenter)
            val offsetSign = if (isWaxing) -1f else 1f
            val maskOffset = moonR * (0.25f + 1.1f * frac) * offsetSign
            drawCircle(
                color = bgMaskColor,
                radius = moonR * 0.9f,
                center = Offset(moonCenter.x + maskOffset, moonCenter.y - moonR * 0.1f)
            )
            // Keep outer arc crisp
            drawArc(
                color = moonColor.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(moonCenter.x - moonR, moonCenter.y - moonR),
                size = androidx.compose.ui.geometry.Size(moonR * 2, moonR * 2),
                style = Stroke(width = 0.8.dp.toPx())
            )
        }
    }
}
