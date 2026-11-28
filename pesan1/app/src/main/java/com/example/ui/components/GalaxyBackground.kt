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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GalaxyBgPrimary
import com.example.ui.theme.GalaxyBgSecondary
import com.example.ui.theme.GoldSecondary
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class StarSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val baseAlpha: Float,
    val twinkleSpeed: Float,
    val phase: Float,
    val isGold: Boolean,
    val parallaxDepth: Float,
)

@Composable
fun GalaxyBackground(
    brightenFactor: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val stars = remember {
        val rng = Random(20261127)
        List(210) { idx ->
            val isGold = idx % 7 == 0
            StarSpec(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = if (isGold) 1.0f + rng.nextFloat() * 1.4f else 0.55f + rng.nextFloat() * 1.35f,
                baseAlpha = 0.22f + rng.nextFloat() * 0.68f,
                twinkleSpeed = 0.7f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                isGold = isGold,
                parallaxDepth = 0.35f + rng.nextFloat() * 0.9f,
            )
        }
    }

    var pointerParallax by remember { mutableStateOf(Offset.Zero) }

    val transition = rememberInfiniteTransition(label = "galaxy_sky")
    val twinkleClock by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat() * 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "twinkle_clock",
    )

    // Shooting star cycle (occurs gently every ~9.5s)
    val shootingCycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shooting_star",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GalaxyBgPrimary)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull()
                        if (change != null && size.width > 0 && size.height > 0) {
                            val nx = ((change.position.x / size.width) - 0.5f).coerceIn(-0.5f, 0.5f)
                            val ny = ((change.position.y / size.height) - 0.5f).coerceIn(-0.5f, 0.5f)
                            pointerParallax = Offset(nx, ny)
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val minDim = minOf(w, h)

            // Deep midnight navy radial gradient
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GalaxyBgSecondary,
                        GalaxyBgPrimary,
                    ),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = maxOf(w, h) * 0.85f,
                )
            )

            // Subtle celestial indigo-gold nebula haze
            val nebulaAlpha = (0.07f + brightenFactor * 0.14f).coerceIn(0f, 0.32f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A254B).copy(alpha = nebulaAlpha * 1.4f),
                        GoldSecondary.copy(alpha = nebulaAlpha * 0.45f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.44f),
                    radius = minDim * 0.85f,
                ),
                radius = minDim * 0.85f,
                center = Offset(w * 0.5f, h * 0.44f),
            )

            val maxParallaxPx = 14.dp.toPx()

            // Twinkling stars
            for (star in stars) {
                val twinkle = 0.55f + 0.45f * sin(twinkleClock * star.twinkleSpeed + star.phase)
                val alpha = (star.baseAlpha * twinkle + brightenFactor * 0.12f).coerceIn(0.08f, 1f)
                val px = star.xFrac * w - pointerParallax.x * maxParallaxPx * star.parallaxDepth
                val py = star.yFrac * h - pointerParallax.y * maxParallaxPx * star.parallaxDepth
                val r = star.radiusDp.dp.toPx()
                val starColor = if (star.isGold) GoldSecondary else Color(0xFFF3F0E8)

                if (star.isGold && r > 1.4f.dp.toPx()) {
                    drawCircle(
                        color = starColor.copy(alpha = alpha * 0.22f),
                        radius = r * 2.6f,
                        center = Offset(px, py),
                    )
                }
                drawCircle(
                    color = starColor.copy(alpha = alpha),
                    radius = r,
                    center = Offset(px, py),
                )
            }

            // Occasional subtle shooting star in first 14% of cycle
            if (shootingCycle < 0.14f) {
                val progress = shootingCycle / 0.14f
                val fade = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
                val startX = w * (0.18f + 0.58f * progress)
                val startY = h * (0.10f + 0.24f * progress)
                val tailLen = minDim * 0.16f
                val tailEnd = Offset(startX - tailLen, startY - tailLen * 0.42f)

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            GoldSecondary.copy(alpha = 0.55f * fade),
                            Color(0xFFF3F0E8).copy(alpha = 0.92f * fade),
                        ),
                        start = tailEnd,
                        end = Offset(startX, startY),
                    ),
                    start = tailEnd,
                    end = Offset(startX, startY),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = Color(0xFFF3F0E8).copy(alpha = 0.9f * fade),
                    radius = 2.dp.toPx(),
                    center = Offset(startX, startY),
                )
            }
        }
    }
}
