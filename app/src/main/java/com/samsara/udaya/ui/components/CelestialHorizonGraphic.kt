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
 * Clean sunrise-to-sunset horizon arc showing the sun's progress across the sky.
 */
@Composable
fun CelestialHorizonGraphic(
    dayProgress: Float,
    modifier: Modifier = Modifier.size(width = 88.dp, height = 36.dp)
) {
    val accents = LocalUdayaAccents.current
    val horizonColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    val arcBgColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
    val sunColor = accents.sunArc

    val animatedProgress by animateFloatAsState(
        targetValue = dayProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900),
        label = "sunProgress"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.84f
        val leftX = w * 0.08f
        val rightX = w * 0.92f
        val radiusX = (rightX - leftX) * 0.5f
        val radiusY = (horizonY - h * 0.18f).coerceAtLeast(10f)
        val cx = w * 0.5f

        drawLine(
            color = horizonColor,
            start = Offset(w * 0.02f, horizonY),
            end = Offset(w * 0.98f, horizonY),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )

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
                width = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        )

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
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )

        val sunTheta = PI * (1.0 - animatedProgress)
        val sunCenter = Offset(
            (cx + radiusX * cos(sunTheta)).toFloat(),
            (horizonY - radiusY * sin(sunTheta)).toFloat()
        )
        drawCircle(color = sunColor.copy(alpha = 0.25f), radius = 7.dp.toPx(), center = sunCenter)
        drawCircle(color = sunColor, radius = 4.dp.toPx(), center = sunCenter)
    }
}
