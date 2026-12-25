package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AnimationQuality
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.LocalUltronAccent
import com.example.ui.theme.ObsidianBlack
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phase: Float
)

@Composable
fun HudBackground(
    animationQuality: AnimationQuality,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = LocalUltronAccent.current
    val particles = remember(animationQuality) {
        val rng = Random(42)
        val count = when (animationQuality) {
            AnimationQuality.FULL -> 26
            AnimationQuality.BALANCED -> 14
            AnimationQuality.ECO -> 6
        }
        List(count) {
            AmbientParticle(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 0.8f + rng.nextFloat() * 1.8f,
                speedFactor = 0.4f + rng.nextFloat() * 0.9f,
                phase = rng.nextFloat() * 6.283f
            )
        }
    }

    val driftTransition = rememberInfiniteTransition(label = "hud_drift")
    val drift by driftTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (animationQuality == AnimationQuality.ECO) 26000 else 16000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "hud_drift_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Radial cosmic navy aura behind center
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.secondary.copy(alpha = 0.16f),
                        DeepSpaceNavy.copy(alpha = 0.85f),
                        ObsidianBlack
                    ),
                    center = Offset(w * 0.5f, h * 0.36f),
                    radius = maxOf(w, h) * 0.72f
                )
            )

            // Secondary subtle bottom-right glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.tertiary.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.88f, h * 0.84f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.88f, h * 0.84f)
            )

            // Ultra-subtle sci-fi HUD grid
            val step = 48.dp.toPx()
            val gridColor = accent.primary.copy(alpha = 0.032f)
            var x = 0f
            while (x < w) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }

            // Corner HUD targeting brackets
            val pad = 14.dp.toPx()
            val len = 22.dp.toPx()
            val bracketColor = accent.primary.copy(alpha = 0.28f)
            val stroke = 2.dp.toPx()
            // Top-left
            drawLine(bracketColor, Offset(pad, pad), Offset(pad + len, pad), stroke, StrokeCap.Round)
            drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + len), stroke, StrokeCap.Round)
            // Top-right
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad - len, pad), stroke, StrokeCap.Round)
            drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad, pad + len), stroke, StrokeCap.Round)

            // Ambient micro-particles
            particles.forEach { p ->
                val px = (p.xFraction * w + sin(drift * p.speedFactor + p.phase) * 14f)
                val py = (p.yFraction * h + sin(drift * 0.7f * p.speedFactor + p.phase * 1.4f) * 18f)
                val alpha = 0.14f + 0.18f * (0.5f + 0.5f * sin(drift + p.phase))
                drawCircle(
                    color = accent.primary.copy(alpha = alpha),
                    radius = p.radiusDp.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }
        content()
    }
}
