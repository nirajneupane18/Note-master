package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.DeepGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.IndigoNight
import com.example.ui.theme.NeuralCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OutfitDisplayFamily
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.StarWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarParticle(
    val angle: Float,
    val speed: Float,
    val radius: Float,
    val isGold: Boolean
)

/**
 * Disaster-Level Dynamic Marvel-Style Cinematic Intro:
 * Phase 1: Cosmic starfield warp + kinetic flash panels + AI Emblem zoom
 * Phase 2: Explosive metallic "NOTE MASTER" title slam with lens flare
 * Phase 3: VFX-level animated "Made by Niraj Neupane • Dang, Nepal" + Nepal Flag
 */
@Composable
fun MarvelIntroOverlay(
    onFinished: () -> Unit
) {
    val warpProgress = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(2.4f) }
    val emblemAlpha = remember { Animatable(0f) }
    val titleScale = remember { Animatable(2.8f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleLetterSpacing = remember { Animatable(18f) }
    val flareSweep = remember { Animatable(-0.5f) }
    val creatorAlpha = remember { Animatable(0f) }
    val creatorSlideY = remember { Animatable(60f) }
    val shockwaveRadius = remember { Animatable(0f) }
    val shockwaveAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }

    var flashFrame by remember { mutableIntStateOf(0) }
    var showCreatorStage by remember { mutableIntStateOf(0) }

    val particles = remember {
        List(72) {
            StarParticle(
                angle = Random.nextFloat() * (2f * PI.toFloat()),
                speed = 0.4f + Random.nextFloat() * 1.4f,
                radius = 1.5f + Random.nextFloat() * 3.5f,
                isGold = it % 3 != 0
            )
        }
    }

    LaunchedEffect(Unit) {
        // Rapid Marvel-style kinetic page-flip flash frames
        launch {
            warpProgress.animateTo(1f, tween(5200, easing = LinearEasing))
        }
        launch {
            repeat(10) {
                flashFrame = it + 1
                delay(90)
            }
            flashFrame = 0
        }

        // Emblem slam & glow
        launch {
            emblemAlpha.animateTo(1f, tween(450))
        }
        emblemScale.animateTo(1f, tween(950, easing = FastOutSlowInEasing))

        // Shockwave + Title entry: "NOTE MASTER"
        launch {
            shockwaveAlpha.snapTo(0.9f)
            shockwaveRadius.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            shockwaveAlpha.animateTo(0f, tween(350))
        }
        launch {
            titleAlpha.animateTo(1f, tween(300))
        }
        launch {
            titleLetterSpacing.animateTo(4f, tween(750, easing = FastOutSlowInEasing))
        }
        titleScale.animateTo(1f, tween(700, easing = FastOutSlowInEasing))

        // Light flare sweep across NOTE MASTER
        flareSweep.animateTo(1.5f, tween(750, easing = FastOutSlowInEasing))
        delay(300)

        // Phase 3: "Made by Niraj Neupane • Nepal, Dang" + Nepal Flag
        showCreatorStage = 1
        launch {
            shockwaveRadius.snapTo(0f)
            shockwaveAlpha.snapTo(0.85f)
            shockwaveRadius.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
            shockwaveAlpha.animateTo(0f, tween(400))
        }
        launch {
            creatorAlpha.animateTo(1f, tween(650))
        }
        creatorSlideY.animateTo(0f, tween(650, easing = FastOutSlowInEasing))

        delay(1750)
        exitAlpha.animateTo(0f, tween(450))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF171E4B), IndigoNight, ObsidianVoid)
                )
            )
    ) {
        // Cosmic particle warp & shockwave rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxDist = size.maxDimension * 0.72f

            // Subtle rapid kinetic comic/notebook page-flip flash lines in first 0.9s
            if (flashFrame > 0) {
                val panelColor = if (flashFrame % 2 == 0) RoyalGold.copy(alpha = 0.08f) else NeuralCyan.copy(alpha = 0.08f)
                drawRect(color = panelColor)
                for (l in 0..7) {
                    val y = size.height * ((l + (flashFrame % 3) * 0.3f) / 8f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f
                    )
                }
            }

            // Starburst warp streaks
            particles.forEach { p ->
                val dist = ((warpProgress.value * p.speed) % 1f) * maxDist
                val tailDist = (dist - 38f * p.speed).coerceAtLeast(0f)
                val sx = cx + cos(p.angle) * tailDist
                val sy = cy + sin(p.angle) * tailDist
                val ex = cx + cos(p.angle) * dist
                val ey = cy + sin(p.angle) * dist
                val col = if (p.isGold) AmberGlow else NeuralCyan
                drawLine(
                    color = col.copy(alpha = 0.55f),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = p.radius,
                    cap = StrokeCap.Round
                )
            }

            // Expanding VFX shockwave ring
            if (shockwaveAlpha.value > 0.01f) {
                val r = shockwaveRadius.value * maxDist
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, RoyalGold.copy(alpha = shockwaveAlpha.value), NeuralCyan.copy(alpha = shockwaveAlpha.value * 0.6f))
                    ),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 8f)
                )
            }
        }

        // Center Marvel-style Emblem & Typography
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(emblemScale.value)
                    .alpha(emblemAlpha.value)
            ) {
                // Outer glowing neural halo
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(RoyalGold.copy(alpha = 0.32f), NeuralCyan.copy(alpha = 0.14f), Color.Transparent)
                            )
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.img_notemaster_emblem_1797610897783),
                    contentDescription = "Note Master Emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(134.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.5.dp,
                            brush = Brush.linearGradient(listOf(RoyalGold, NeuralCyan, RoyalGold)),
                            shape = CircleShape
                        )
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Explosive "NOTE MASTER" Title Banner
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(titleScale.value)
                    .alpha(titleAlpha.value)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFB41B2D),
                                Color(0xFF1A235A),
                                Color(0xFF0E1438)
                            )
                        )
                    )
                    .border(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(listOf(RoyalGold, AmberGlow, NeuralCyan)),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 22.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "NOTE MASTER",
                    fontFamily = OutfitDisplayFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    letterSpacing = titleLetterSpacing.value.sp,
                    color = StarWhite,
                    textAlign = TextAlign.Center
                )
                // Sweeping lens flare overlay
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            translationX = flareSweep.value * 420f
                        }
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.48f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "AI STUDENT STUDIO • OFFLINE EDITION",
                fontFamily = OutfitDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 3.sp,
                color = NeuralCyan,
                modifier = Modifier.alpha(titleAlpha.value)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Phase 3: "Made by Niraj Neupane • Nepal, Dang" + Animated Nepal Flag
            AnimatedVisibility(
                visible = showCreatorStage == 1,
                enter = fadeIn(tween(500)),
                exit = fadeOut()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationY = creatorSlideY.value }
                        .alpha(creatorAlpha.value)
                        .clip(RoundedCornerShape(20.dp))
                        .background(IndigoElevated.copy(alpha = 0.85f))
                        .border(
                            1.5.dp,
                            Brush.horizontalGradient(listOf(RoyalGold, NeuralCyan, DeepGold)),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    NepalFlagCanvas(
                        modifier = Modifier.size(width = 40.dp, height = 48.dp),
                        animateWave = true
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "MADE BY NIRAJ NEUPANE",
                            fontFamily = OutfitDisplayFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            letterSpacing = 1.4.sp,
                            color = RoyalGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Dang, Nepal  •  दाङ, नेपाल",
                            fontFamily = OutfitDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = StarWhite
                        )
                    }
                }
            }
        }

        // Skip Button (48dp touch target)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
                .size(width = 76.dp, height = 48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(IndigoElevated.copy(alpha = 0.72f))
                .border(1.dp, RoyalGold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .clickable { onFinished() }
                .testTag("skip_intro_button")
        ) {
            Text(
                text = "Skip",
                color = AmberGlow,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
