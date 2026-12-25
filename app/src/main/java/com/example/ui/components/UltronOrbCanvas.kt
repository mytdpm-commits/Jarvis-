package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AnimationQuality
import com.example.ui.model.OrbState
import com.example.ui.theme.ArcBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaPurple
import com.example.ui.theme.SolarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class OrbitParticle(
    val baseAngle: Float,
    val radiusRatio: Float,
    val speed: Float,
    val sizeDp: Float,
    val isSecondary: Boolean
)

/**
 * Centerpiece 3D-style holographic AI Orb with four distinct animated states:
 * IDLE (blue breathing), LISTENING (cyan & golden particles + waveform),
 * THINKING (purple plasma vortex), SPEAKING (pink & blue sound-reactive pulse).
 */
@Composable
fun UltronOrb(
    state: OrbState,
    audioLevel: Float,
    animationQuality: AnimationQuality,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accessibilityDescription: String = "Interactive ULTRON AI Orb"
) {
    val accent = LocalUltronAccent.current

    val targetPrimary = when (state) {
        OrbState.IDLE -> accent.secondary
        OrbState.LISTENING -> ElectricCyan
        OrbState.THINKING -> PlasmaPurple
        OrbState.SPEAKING -> NeonPink
    }
    val targetSecondary = when (state) {
        OrbState.IDLE -> accent.primary
        OrbState.LISTENING -> SolarGold
        OrbState.THINKING -> Color(0xFFD8B4FE)
        OrbState.SPEAKING -> ArcBlue
    }
    val targetCoreGlow = when (state) {
        OrbState.IDLE -> accent.primary
        OrbState.LISTENING -> ElectricCyan
        OrbState.THINKING -> PlasmaPurple
        OrbState.SPEAKING -> NeonPink
    }

    val primaryColor by animateColorAsState(targetPrimary, tween(450), label = "orb_primary")
    val secondaryColor by animateColorAsState(targetSecondary, tween(450), label = "orb_secondary")
    val coreGlowColor by animateColorAsState(targetCoreGlow, tween(450), label = "orb_core")

    val infinite = rememberInfiniteTransition(label = "ultron_orb")
    val spinDuration = when (state) {
        OrbState.IDLE -> 16000
        OrbState.LISTENING -> 9000
        OrbState.THINKING -> 3800
        OrbState.SPEAKING -> 6500
    }
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(spinDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_angle"
    )
    val counterAngle by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween((spinDuration * 0.72f).toInt().coerceAtLeast(1800), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_counter_angle"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    OrbState.IDLE -> 2800
                    OrbState.LISTENING -> 1100
                    OrbState.THINKING -> 900
                    OrbState.SPEAKING -> 620
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_breathe"
    )
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(if (state == OrbState.SPEAKING) 900 else 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_wave"
    )

    val particles = remember(animationQuality) {
        val rng = Random(2026)
        List(animationQuality.particleCount) { idx ->
            OrbitParticle(
                baseAngle = rng.nextFloat() * 360f,
                radiusRatio = 0.56f + rng.nextFloat() * 0.38f,
                speed = (0.45f + rng.nextFloat() * 1.15f) * if (idx % 2 == 0) 1f else -1f,
                sizeDp = 1.4f + rng.nextFloat() * 2.6f,
                isSecondary = idx % 3 == 0
            )
        }
    }

    val clampedLevel = audioLevel.coerceIn(0f, 1f)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .semantics { contentDescription = accessibilityDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, color = primaryColor),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = minOf(size.width, size.height)
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = minDim * 0.48f
            val voiceBoost = when (state) {
                OrbState.LISTENING -> clampedLevel * 0.14f
                OrbState.SPEAKING -> (0.06f + 0.08f * (0.5f + 0.5f * sin(wavePhase * 2f))) + clampedLevel * 0.08f
                OrbState.THINKING -> 0.04f * sin(wavePhase)
                OrbState.IDLE -> 0f
            }
            val coreRadius = minDim * 0.225f * (breathe + voiceBoost)

            // 1. Deep atmospheric bloom halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        coreGlowColor.copy(alpha = 0.40f),
                        primaryColor.copy(alpha = 0.18f),
                        secondaryColor.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerRadius * 1.05f
                ),
                radius = outerRadius * 1.05f,
                center = center
            )

            // 2. Outer static precision ring with tick marks
            val tickRingR = outerRadius * 0.94f
            drawCircle(
                color = primaryColor.copy(alpha = 0.18f),
                radius = tickRingR,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            val tickCount = 48
            for (i in 0 until tickCount) {
                val deg = i * (360f / tickCount)
                val rad = deg * (PI / 180.0)
                val isMajor = i % 6 == 0
                val innerR = tickRingR - (if (isMajor) 9.dp.toPx() else 4.dp.toPx())
                drawLine(
                    color = (if (isMajor) secondaryColor else primaryColor).copy(alpha = if (isMajor) 0.55f else 0.24f),
                    start = Offset(center.x + (cos(rad) * innerR).toFloat(), center.y + (sin(rad) * innerR).toFloat()),
                    end = Offset(center.x + (cos(rad) * tickRingR).toFloat(), center.y + (sin(rad) * tickRingR).toFloat()),
                    strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3. Holographic counter-rotating arc rings
            rotate(degrees = angle, pivot = center) {
                val r1 = outerRadius * 0.80f
                val tl1 = Offset(center.x - r1, center.y - r1)
                val sz1 = Size(r1 * 2f, r1 * 2f)
                val arcColors = listOf(primaryColor, secondaryColor, primaryColor.copy(alpha = 0.2f))
                for (i in 0..2) {
                    drawArc(
                        color = arcColors[i].copy(alpha = 0.78f),
                        startAngle = i * 120f + 10f,
                        sweepAngle = if (state == OrbState.THINKING) 86f else 68f,
                        useCenter = false,
                        topLeft = tl1,
                        size = sz1,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            rotate(degrees = counterAngle, pivot = center) {
                val r2 = outerRadius * 0.67f
                val tl2 = Offset(center.x - r2, center.y - r2)
                val sz2 = Size(r2 * 2f, r2 * 2f)
                for (i in 0..3) {
                    drawArc(
                        color = (if (i % 2 == 0) secondaryColor else primaryColor).copy(alpha = 0.62f),
                        startAngle = i * 90f + 18f,
                        sweepAngle = 44f,
                        useCenter = false,
                        topLeft = tl2,
                        size = sz2,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // 4. Radial audio waveform ring (vivid in LISTENING & SPEAKING, subtle in IDLE/THINKING)
            val barCount = 44
            val waveBaseR = outerRadius * 0.56f
            val maxBarLen = when (state) {
                OrbState.LISTENING -> minDim * (0.045f + clampedLevel * 0.10f)
                OrbState.SPEAKING -> minDim * (0.055f + 0.045f * (0.5f + 0.5f * sin(wavePhase)))
                OrbState.THINKING -> minDim * 0.032f
                OrbState.IDLE -> minDim * 0.014f
            }
            for (i in 0 until barCount) {
                val deg = i * (360f / barCount)
                val rad = deg * (PI / 180.0)
                val harmonic = when (state) {
                    OrbState.LISTENING -> 0.35f + 0.65f * kotlin.math.abs(sin(wavePhase * 1.8f + i * 0.55f))
                    OrbState.SPEAKING -> 0.28f + 0.72f * kotlin.math.abs(sin(wavePhase * 2.2f + i * 0.42f))
                    OrbState.THINKING -> 0.35f + 0.65f * (0.5f + 0.5f * sin(wavePhase * 2f + i * 0.28f))
                    OrbState.IDLE -> 0.35f + 0.65f * (0.5f + 0.5f * sin(wavePhase + i * 0.25f))
                }
                val barLen = maxBarLen * harmonic
                val rStart = waveBaseR
                val rEnd = waveBaseR + barLen
                val barColor = if (i % 2 == 0) primaryColor else secondaryColor
                drawLine(
                    color = barColor.copy(alpha = if (state == OrbState.IDLE) 0.28f else 0.85f),
                    start = Offset(center.x + (cos(rad) * rStart).toFloat(), center.y + (sin(rad) * rStart).toFloat()),
                    end = Offset(center.x + (cos(rad) * rEnd).toFloat(), center.y + (sin(rad) * rEnd).toFloat()),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 5. Glowing orbiting particles
            particles.forEach { p ->
                val dynamicAngle = p.baseAngle + angle * p.speed
                val rad = dynamicAngle * (PI / 180.0)
                val pr = outerRadius * p.radiusRatio * (0.96f + 0.05f * sin(wavePhase + p.baseAngle))
                val px = center.x + (cos(rad) * pr).toFloat()
                val py = center.y + (sin(rad) * pr).toFloat()
                val pColor = if (p.isSecondary) secondaryColor else primaryColor
                val alphaBoost = if (state == OrbState.LISTENING || state == OrbState.SPEAKING) 0.92f else 0.58f
                drawCircle(
                    color = pColor.copy(alpha = alphaBoost),
                    radius = p.sizeDp.dp.toPx(),
                    center = Offset(px, py)
                )
                drawCircle(
                    color = pColor.copy(alpha = alphaBoost * 0.26f),
                    radius = (p.sizeDp * 2.5f).dp.toPx(),
                    center = Offset(px, py)
                )
            }

            // 6. 3D-style translucent plasma sphere core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        secondaryColor.copy(alpha = 0.88f),
                        primaryColor.copy(alpha = 0.82f),
                        ObsidianBlack.copy(alpha = 0.88f)
                    ),
                    center = Offset(center.x - coreRadius * 0.24f, center.y - coreRadius * 0.28f),
                    radius = coreRadius * 1.18f
                ),
                radius = coreRadius,
                center = center
            )

            // 7. Inner holographic energy ribbons inside the sphere
            rotate(degrees = counterAngle * 1.3f, pivot = center) {
                val ri = coreRadius * 0.72f
                drawOval(
                    color = Color.White.copy(alpha = 0.45f),
                    topLeft = Offset(center.x - ri, center.y - ri * 0.42f),
                    size = Size(ri * 2f, ri * 0.84f),
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
            rotate(degrees = angle * 1.15f + 55f, pivot = center) {
                val ri = coreRadius * 0.82f
                drawOval(
                    color = secondaryColor.copy(alpha = 0.58f),
                    topLeft = Offset(center.x - ri, center.y - ri * 0.36f),
                    size = Size(ri * 2f, ri * 0.72f),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }

            // 8. Specular glass rim highlight
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = coreRadius,
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.42f),
                radius = coreRadius * 0.16f,
                center = Offset(center.x - coreRadius * 0.32f, center.y - coreRadius * 0.32f)
            )
        }
    }
}

@Composable
fun MiniOrbBadge(
    state: OrbState = OrbState.IDLE,
    modifier: Modifier = Modifier
) {
    UltronOrb(
        state = state,
        audioLevel = if (state == OrbState.IDLE) 0f else 0.55f,
        animationQuality = AnimationQuality.ECO,
        onClick = {},
        modifier = modifier.size(48.dp),
        accessibilityDescription = "ULTRON core indicator"
    )
}
