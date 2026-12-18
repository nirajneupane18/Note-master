package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.NepalCrimson
import com.example.ui.theme.NepalDeepBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Authentic double-pennon National Flag of Nepal drawn via Compose Canvas
 * with gentle wind-wave animation.
 */
@Composable
fun NepalFlagCanvas(
    modifier: Modifier = Modifier,
    animateWave: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "nepal_flag_wave")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val flutter = if (animateWave) sin(wavePhase) * (w * 0.03f) else 0f

        // Outer blue border double-pennon
        val borderPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.88f + flutter, h * 0.42f)
            lineTo(w * 0.40f + flutter * 0.5f, h * 0.42f)
            lineTo(w * 0.96f - flutter, h * 0.96f)
            lineTo(0f, h * 0.96f)
            close()
        }
        drawPath(borderPath, color = NepalDeepBlue)

        // Inner crimson field
        val pad = w * 0.06f
        val innerPath = Path().apply {
            moveTo(pad, pad * 1.1f)
            lineTo(w * 0.77f + flutter, h * 0.38f)
            lineTo(w * 0.31f + flutter * 0.5f, h * 0.38f)
            lineTo(w * 0.84f - flutter, h * 0.90f)
            lineTo(pad, h * 0.90f)
            close()
        }
        drawPath(innerPath, color = NepalCrimson)

        // Upper Crescent Moon emblem
        val moonCenter = Offset(w * 0.25f, h * 0.28f)
        val moonRadius = w * 0.105f
        drawCircle(
            color = Color.White,
            radius = moonRadius,
            center = moonCenter
        )
        drawCircle(
            color = NepalCrimson,
            radius = moonRadius * 0.82f,
            center = Offset(moonCenter.x, moonCenter.y - moonRadius * 0.28f)
        )
        // Small starburst over crescent
        drawStarburst(
            center = Offset(moonCenter.x, moonCenter.y + moonRadius * 0.05f),
            outerR = moonRadius * 0.55f,
            innerR = moonRadius * 0.28f,
            points = 8,
            color = Color.White
        )

        // Lower 12-ray Sun emblem
        val sunCenter = Offset(w * 0.27f, h * 0.71f)
        drawStarburst(
            center = sunCenter,
            outerR = w * 0.145f,
            innerR = w * 0.085f,
            points = 12,
            color = Color.White
        )

        // Pole staff accent
        drawLine(
            color = Color(0xFFF5C451),
            start = Offset(0f, 0f),
            end = Offset(0f, h),
            strokeWidth = (w * 0.04f).coerceAtLeast(3f)
        )
        drawPath(borderPath, color = Color(0x33FFFFFF), style = Stroke(width = 1.5f))
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStarburst(
    center: Offset,
    outerR: Float,
    innerR: Float,
    points: Int,
    color: Color
) {
    val path = Path()
    val total = points * 2
    for (i in 0 until total) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (i * PI / points) - PI / 2.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}
