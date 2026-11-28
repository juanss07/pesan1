package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.GalaxyBgPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.StylusSilver
import com.example.ui.theme.VinylCharcoal
import com.example.ui.theme.VinylGroove

@Composable
fun VinylPlayer(
    isSpinning: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val discRotation = remember { Animatable(0f) }

    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            var lastNanos = 0L
            while (true) {
                val nextAngle = withFrameNanos { frameNanos ->
                    val angle = if (lastNanos != 0L) {
                        val dtSec = (frameNanos - lastNanos) / 1_000_000_000f
                        (discRotation.value + dtSec * 90f) % 360f
                    } else {
                        discRotation.value
                    }
                    lastNanos = frameNanos
                    angle
                }
                discRotation.snapTo(nextAngle)
            }
        }
    }

    val stylusAngle by animateFloatAsState(
        targetValue = if (isSpinning) 6f else -24f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "stylus_angle",
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (isSpinning) 0.58f else 0.16f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "vinyl_glow",
    )

    val cdVinyl = stringResource(R.string.cd_vinyl_record)

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val discSize = when {
            maxWidth >= 560.dp && maxHeight >= 300.dp -> 184.dp
            maxWidth >= 420.dp -> 158.dp
            maxWidth < 340.dp -> 124.dp
            else -> 136.dp
        }
        val containerSize = discSize + 72.dp

        Box(
            modifier = Modifier.size(containerSize),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { contentDescription = cdVinyl }
            ) {
                val center = Offset(size.width * 0.45f, size.height * 0.54f)
                val discRadius = discSize.toPx() / 2f

                // Soft golden halo behind vinyl
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GoldGlow.copy(alpha = glowAlpha),
                            GoldPrimary.copy(alpha = glowAlpha * 0.28f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = discRadius * 1.55f,
                    ),
                    radius = discRadius * 1.55f,
                    center = center,
                )

                // Soft drop shadow
                drawCircle(
                    color = Color.Black.copy(alpha = 0.52f),
                    radius = discRadius * 1.03f,
                    center = Offset(center.x + 2.dp.toPx(), center.y + 6.dp.toPx()),
                )

                // Rotating vinyl disc
                rotate(degrees = discRotation.value, pivot = center) {
                    // Main dark charcoal body
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF2B1A30),
                                VinylCharcoal,
                                Color(0xFF100813),
                            ),
                            center = center,
                            radius = discRadius,
                        ),
                        radius = discRadius,
                        center = center,
                    )

                    // Outer rim highlight
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = discRadius - 1.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx()),
                    )

                    // Concentric record grooves
                    val grooveFractions = listOf(0.89f, 0.80f, 0.71f, 0.62f, 0.53f, 0.44f)
                    grooveFractions.forEachIndexed { idx, frac ->
                        drawCircle(
                            color = if (idx % 2 == 0) VinylGroove else Color.White.copy(alpha = 0.05f),
                            radius = discRadius * frac,
                            center = center,
                            style = Stroke(width = 0.9.dp.toPx()),
                        )
                    }

                    // Diagonal thin light reflection highlight
                    drawArc(
                        color = Color.White.copy(alpha = 0.09f),
                        startAngle = -55f,
                        sweepAngle = 42f,
                        useCenter = false,
                        topLeft = Offset(center.x - discRadius * 0.82f, center.y - discRadius * 0.82f),
                        size = androidx.compose.ui.geometry.Size(discRadius * 1.64f, discRadius * 1.64f),
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.07f),
                        startAngle = 125f,
                        sweepAngle = 38f,
                        useCenter = false,
                        topLeft = Offset(center.x - discRadius * 0.82f, center.y - discRadius * 0.82f),
                        size = androidx.compose.ui.geometry.Size(discRadius * 1.64f, discRadius * 1.64f),
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                    )

                    // Gold center label
                    val labelRadius = discRadius * 0.34f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(GoldSecondary, GoldPrimary, GoldDark),
                            center = Offset(center.x - labelRadius * 0.25f, center.y - labelRadius * 0.25f),
                            radius = labelRadius * 1.4f,
                        ),
                        radius = labelRadius,
                        center = center,
                    )

                    // Subtle 5-petal blossom emblem on the center label
                    for (p in 0 until 5) {
                        val angleRad = (p * 72.0) * (kotlin.math.PI / 180.0)
                        val px = center.x + (kotlin.math.cos(angleRad) * labelRadius * 0.42f).toFloat()
                        val py = center.y + (kotlin.math.sin(angleRad) * labelRadius * 0.42f).toFloat()
                        drawCircle(
                            color = GalaxyBgPrimary.copy(alpha = 0.28f),
                            radius = labelRadius * 0.20f,
                            center = Offset(px, py),
                        )
                    }

                    // Subtle inner label ring & alignment mark so spin is clearly perceptible
                    drawCircle(
                        color = GalaxyBgPrimary.copy(alpha = 0.35f),
                        radius = labelRadius * 0.72f,
                        center = center,
                        style = Stroke(width = 0.8.dp.toPx()),
                    )
                    drawCircle(
                        color = GalaxyBgPrimary.copy(alpha = 0.45f),
                        radius = 2.dp.toPx(),
                        center = Offset(center.x + labelRadius * 0.48f, center.y),
                    )

                    // Tiny center spindle hole
                    drawCircle(
                        color = GalaxyBgPrimary,
                        radius = 3.5.dp.toPx(),
                        center = center,
                    )
                }

                // Tonearm / Stylus mounted top-right
                val pivot = Offset(center.x + discRadius * 1.04f, center.y - discRadius * 0.76f)
                rotate(degrees = stylusAngle, pivot = pivot) {
                    // Stylus pivot base
                    drawCircle(
                        color = Color(0xFF331F38),
                        radius = 10.dp.toPx(),
                        center = pivot,
                    )
                    drawCircle(
                        color = StylusSilver.copy(alpha = 0.75f),
                        radius = 5.dp.toPx(),
                        center = pivot,
                    )

                    // Tonearm shaft
                    val elbow = Offset(pivot.x - 10.dp.toPx(), pivot.y + discRadius * 0.66f)
                    val tip = Offset(elbow.x - 18.dp.toPx(), elbow.y + 18.dp.toPx())
                    drawLine(
                        color = StylusSilver,
                        start = pivot,
                        end = elbow,
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = StylusSilver,
                        start = elbow,
                        end = tip,
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round,
                    )

                    // Cartridge head
                    drawCircle(
                        color = GoldSecondary,
                        radius = 4.2.dp.toPx(),
                        center = tip,
                    )
                }
            }

            // Invisible circular hit target over the vinyl disc
            Box(
                modifier = Modifier
                    .size(discSize + 24.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onTap,
                    )
                    .testTag("vinyl_player")
            )
        }
    }
}
