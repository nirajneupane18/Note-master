package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.data.model.AvatarMood
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.NeuralCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Animated AI Eyes (natural blinking every 3-5s, pointer gaze tracking,
 * happy squints, surprised widen, listening glow) + Real-time Voice Waveform Visualizer.
 */
@Composable
fun AiAvatarEyesAndWave(
    mood: AvatarMood,
    isSpeaking: Boolean,
    isListening: Boolean,
    voiceEnergy: Float,
    modifier: Modifier = Modifier
) {
    var isBlinking by remember { mutableStateOf(false) }
    var gazeX by remember { mutableFloatStateOf(0f) }
    var gazeY by remember { mutableFloatStateOf(0f) }

    // Natural random blink loop every 3-5 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2900L, 4800L))
            isBlinking = true
            delay(130L)
            isBlinking = false
        }
    }

    val eyelidOpenness by animateFloatAsState(
        targetValue = when {
            isBlinking -> 0.06f
            mood == AvatarMood.HAPPY_SQUINT -> 0.58f
            mood == AvatarMood.SURPRISED -> 1.18f
            else -> 1.0f
        },
        animationSpec = tween(durationMillis = if (isBlinking) 85 else 240),
        label = "eyelid_openness"
    )

    val smoothGazeX by animateFloatAsState(gazeX, spring(), label = "gaze_x")
    val smoothGazeY by animateFloatAsState(gazeY, spring(), label = "gaze_y")

    val infinite = rememberInfiniteTransition(label = "wave_motion")
    val waveClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_clock"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Animated Eyes Canvas (tracks touch & drag)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val nx = ((offset.x / size.width) - 0.5f) * 2f
                        val ny = ((offset.y / size.height) - 0.5f) * 2f
                        gazeX = nx.coerceIn(-1f, 1f)
                        gazeY = ny.coerceIn(-1f, 1f)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            gazeX = 0f
                            gazeY = 0f
                        }
                    ) { change, _ ->
                        val nx = ((change.position.x / size.width) - 0.5f) * 2f
                        val ny = ((change.position.y / size.height) - 0.5f) * 2f
                        gazeX = nx.coerceIn(-1f, 1f)
                        gazeY = ny.coerceIn(-1f, 1f)
                    }
                }
        ) {
            val cy = size.height * 0.5f
            val spacing = size.width * 0.17f
            val leftCenter = Offset(size.width / 2f - spacing, cy)
            val rightCenter = Offset(size.width / 2f + spacing, cy)

            val eyeRadius = 26.dp.toPx()
            val eyeH = (eyeRadius * 1.15f * eyelidOpenness).coerceAtLeast(3.dp.toPx())

            listOf(leftCenter, rightCenter).forEach { center ->
                // Soft aura around eye
                val auraColor = when {
                    isListening -> NeuralCyan
                    isSpeaking -> RoyalGold
                    else -> NeuralCyan.copy(alpha = 0.65f)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(auraColor.copy(alpha = 0.25f), Color.Transparent)
                    ),
                    radius = eyeRadius * 1.65f,
                    center = center
                )

                if (isBlinking || eyeH < 6.dp.toPx()) {
                    // Closed blink arc
                    val path = Path().apply {
                        moveTo(center.x - eyeRadius, center.y)
                        quadraticTo(center.x, center.y + 8.dp.toPx(), center.x + eyeRadius, center.y)
                    }
                    drawPath(path, color = NeuralCyan, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
                } else {
                    // Outer iris socket
                    drawRoundRect(
                        color = IndigoElevated,
                        topLeft = Offset(center.x - eyeRadius, center.y - eyeH),
                        size = Size(eyeRadius * 2f, eyeH * 2f),
                        cornerRadius = CornerRadius(eyeRadius, eyeRadius)
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(NeuralCyan, RoyalGold)),
                        topLeft = Offset(center.x - eyeRadius, center.y - eyeH),
                        size = Size(eyeRadius * 2f, eyeH * 2f),
                        cornerRadius = CornerRadius(eyeRadius, eyeRadius),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Pupil tracking pointer/mood
                    val maxShiftX = eyeRadius * 0.34f
                    val maxShiftY = eyeH * 0.28f
                    val px = center.x + smoothGazeX * maxShiftX
                    val py = center.y + smoothGazeY * maxShiftY +
                        if (mood == AvatarMood.THINKING) -eyeH * 0.22f else 0f

                    val irisR = (eyeRadius * 0.56f).coerceAtMost(eyeH * 0.85f)
                    drawCircle(
                        brush = Brush.radialGradient(listOf(NeuralCyan, Color(0xFF0EA5E9))),
                        radius = irisR,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = ObsidianVoid,
                        radius = irisR * 0.48f,
                        center = Offset(px, py)
                    )
                    // Specular catchlight
                    drawCircle(
                        color = Color.White,
                        radius = irisR * 0.22f,
                        center = Offset(px - irisR * 0.28f, py - irisR * 0.28f)
                    )

                    // Happy squint lower cheek curve
                    if (mood == AvatarMood.HAPPY_SQUINT) {
                        val smileArc = Path().apply {
                            moveTo(center.x - eyeRadius * 0.8f, center.y + eyeH * 0.85f)
                            quadraticTo(
                                center.x,
                                center.y + eyeH * 0.35f,
                                center.x + eyeRadius * 0.8f,
                                center.y + eyeH * 0.85f
                            )
                        }
                        drawPath(
                            smileArc,
                            color = AmberGlow,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        // Real-Time Rising/Falling Neon Voice Waveform Visualizer
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(34.dp)
        ) {
            val barCount = 26
            val gap = size.width / barCount
            val barW = (gap * 0.52f).coerceAtLeast(3.dp.toPx())
            val activeAmp = when {
                isSpeaking -> voiceEnergy.coerceIn(0.35f, 1f)
                isListening -> 0.65f
                else -> 0.14f
            }

            for (i in 0 until barCount) {
                val normPos = 1f - kotlin.math.abs((i - barCount / 2f) / (barCount / 2f))
                val wave = sin(waveClock + i * 0.55f)
                val heightFrac = (0.16f + activeAmp * normPos * (0.45f + 0.55f * ((wave + 1f) / 2f)))
                    .coerceIn(0.12f, 1f)
                val barH = size.height * heightFrac
                val x = i * gap + (gap - barW) / 2f
                val y = (size.height - barH) / 2f
                val col = if (i % 2 == 0) NeuralCyan else RoyalGold

                drawRoundRect(
                    color = col.copy(alpha = if (isSpeaking || isListening) 0.92f else 0.4f),
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
        }
    }
}
