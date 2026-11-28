package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.UniverseConfig
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.theme.GalaxyCardOverlay
import com.example.ui.theme.GalaxyTextMuted
import com.example.ui.theme.GalaxyTextPrimary
import com.example.ui.theme.GalaxyTextSecondary
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.PlayfairDisplayFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

@Composable
fun SurpriseScreen(
    isRevealed: Boolean,
    onRevealSurprise: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxPullPx = with(density) { 145.dp.toPx() }
    val triggerThresholdPx = with(density) { 105.dp.toPx() }

    val pullOffsetPx = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(isRevealed) {
        if (isRevealed) {
            pullOffsetPx.animateTo(maxPullPx * 0.85f, animationSpec = tween(250))
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, animationSpec = tween(950, easing = FastOutSlowInEasing))
        } else {
            pullOffsetPx.snapTo(0f)
            burstProgress.snapTo(0f)
        }
    }

    val idlePulse = rememberInfiniteTransition(label = "orb_pulse")
    val orbBob by idlePulse.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orb_bob",
    )

    val cdOrb = stringResource(R.string.cd_golden_thread_orb)

    com.example.ui.components.AdaptiveScreenContainer(modifier = modifier) { metrics ->
        val isWide = metrics.isWideSplitLayout
        val stageHeight = when {
            metrics.isShortViewport -> 228.dp
            isWide -> 295.dp
            else -> 270.dp
        }
        val maxContainer = if (isWide) 880.dp else 620.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWide) 36.dp else 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = maxContainer)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = UniverseConfig.surpriseTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = GalaxyTextPrimary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = UniverseConfig.surpriseSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GalaxyTextSecondary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(if (metrics.isShortViewport) 10.dp else 14.dp))

                // Golden thread & draggable ornament stage
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .height(stageHeight),
                    contentAlignment = Alignment.TopCenter,
                ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (!isRevealed) {
                                Modifier
                                    .pointerInput(isRevealed) {
                                        detectVerticalDragGestures(
                                            onDragEnd = {
                                                scope.launch {
                                                    if (pullOffsetPx.value >= triggerThresholdPx) {
                                                        onRevealSurprise()
                                                    } else {
                                                        pullOffsetPx.animateTo(
                                                            0f,
                                                            animationSpec = spring(dampingRatio = 0.55f, stiffness = 320f),
                                                        )
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                scope.launch {
                                                    pullOffsetPx.animateTo(0f, spring())
                                                }
                                            },
                                            onVerticalDrag = { change, dragAmount ->
                                                change.consume()
                                                // Natural elastic resistance as pull nears limit
                                                val ratio = (pullOffsetPx.value / maxPullPx).coerceIn(0f, 1f)
                                                val resistance = 1f - ratio * 0.45f
                                                val next = (pullOffsetPx.value + dragAmount * resistance)
                                                    .coerceIn(0f, maxPullPx)
                                                scope.launch {
                                                    pullOffsetPx.snapTo(next)
                                                    if (next >= triggerThresholdPx) {
                                                        onRevealSurprise()
                                                    }
                                                }
                                            },
                                        )
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Button,
                                    ) {
                                        scope.launch {
                                            pullOffsetPx.animateTo(maxPullPx * 0.85f, tween(350))
                                            onRevealSurprise()
                                        }
                                    }
                            } else {
                                Modifier
                            }
                        )
                        .semantics { contentDescription = cdOrb }
                        .testTag("golden_thread_area"),
                ) {
                    val cx = size.width / 2f
                    val baseThreadLen = 84.dp.toPx()
                    val orbY = baseThreadLen + pullOffsetPx.value + (if (isRevealed) 0f else orbBob.dp.toPx())
                    val orbRadius = 17.dp.toPx()
                    val pullFraction = (pullOffsetPx.value / triggerThresholdPx).coerceIn(0f, 1f)

                    // Botanical vine stem from top
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                com.example.ui.theme.BotanicalSage.copy(alpha = 0.7f),
                                GoldSecondary,
                            ),
                            startY = 0f,
                            endY = orbY,
                        ),
                        start = Offset(cx, 0f),
                        end = Offset(cx, orbY),
                        strokeWidth = (1.8 + pullFraction * 0.8).dp.toPx(),
                        cap = StrokeCap.Round,
                    )

                    // Tiny sage leaves along vine
                    drawCircle(
                        color = com.example.ui.theme.BotanicalSage.copy(alpha = 0.85f),
                        radius = 4.5.dp.toPx(),
                        center = Offset(cx - 5.dp.toPx(), orbY * 0.52f),
                    )
                    drawCircle(
                        color = com.example.ui.theme.BotanicalSage.copy(alpha = 0.85f),
                        radius = 4.dp.toPx(),
                        center = Offset(cx + 5.dp.toPx(), orbY * 0.72f),
                    )

                    if (!isRevealed) {
                        // Soft petal aura around flower bud
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GoldGlow.copy(alpha = 0.48f + pullFraction * 0.4f),
                                    Color.Transparent,
                                ),
                                center = Offset(cx, orbY),
                                radius = orbRadius * 2.5f,
                            ),
                            radius = orbRadius * 2.5f,
                            center = Offset(cx, orbY),
                        )

                        // Layered flower bud petals opening slightly as user pulls
                        val budSpread = 0.25f + pullFraction * 0.55f
                        for (i in 0 until 5) {
                            val ang = (-PI / 2.0 + i * (2.0 * PI / 5.0)).toFloat()
                            val px = cx + cos(ang) * orbRadius * budSpread
                            val py = orbY + sin(ang) * orbRadius * budSpread
                            drawCircle(
                                color = if (i % 2 == 0) GoldPrimary else GoldSecondary,
                                radius = orbRadius * 0.66f,
                                center = Offset(px, py),
                            )
                        }
                        drawCircle(
                            color = Color(0xFFFFF2DB),
                            radius = orbRadius * 0.42f,
                            center = Offset(cx, orbY),
                        )
                    } else {
                        // Full blooming flower + floating rose petals burst
                        val t = burstProgress.value
                        val haloAlpha = (0.65f - t * 0.22f).coerceIn(0.22f, 0.7f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GoldPrimary.copy(alpha = haloAlpha),
                                    GoldGlow.copy(alpha = haloAlpha * 0.4f),
                                    Color.Transparent,
                                ),
                                center = Offset(cx, orbY),
                                radius = orbRadius * (3.2f + t * 2.2f),
                            ),
                            radius = orbRadius * (3.2f + t * 2.2f),
                            center = Offset(cx, orbY),
                        )

                        // Open 6-petal flower
                        for (i in 0 until 6) {
                            val ang = (i / 6f) * (2f * PI.toFloat())
                            val px = cx + cos(ang) * orbRadius * 0.85f
                            val py = orbY + sin(ang) * orbRadius * 0.85f
                            drawCircle(
                                color = if (i % 2 == 0) GoldPrimary else GoldSecondary,
                                radius = orbRadius * 0.62f,
                                center = Offset(px, py),
                            )
                        }
                        drawCircle(
                            color = Color(0xFFFFF5D6),
                            radius = 6.5.dp.toPx(),
                            center = Offset(cx, orbY),
                        )

                        // Drifting rose-gold petal particles
                        val particleFade = (1f - t * 0.72f).coerceIn(0.18f, 1f)
                        for (i in 0 until 24) {
                            val angle = (i / 24f) * (2f * PI.toFloat())
                            val dist = (24.dp.toPx() + t * 108.dp.toPx()) * (0.75f + (i % 3) * 0.16f)
                            val px = cx + cos(angle) * dist
                            val py = orbY + sin(angle) * dist * 0.72f
                            drawCircle(
                                color = if (i % 2 == 0) GoldPrimary.copy(alpha = particleFade) else GoldSecondary.copy(alpha = particleFade * 0.85f),
                                radius = (3.2f - t * 1.2f).coerceAtLeast(1.2f).dp.toPx(),
                                center = Offset(px, py),
                            )
                        }
                    }
                }

                if (!isRevealed) {
                    Text(
                        text = stringResource(R.string.surprise_drag_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = GalaxyTextMuted,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp),
                    )
                }

                // Revealed surprise message card
                androidx.compose.animation.AnimatedVisibility(
                    visible = isRevealed,
                    enter = fadeIn(tween(550)) + scaleIn(initialScale = 0.92f, animationSpec = tween(550)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GalaxyCardOverlay,
                        border = BorderStroke(1.dp, GoldBorder),
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .fillMaxWidth()
                            .shadow(18.dp, RoundedCornerShape(12.dp), ambientColor = GoldGlow, spotColor = GoldGlow),
                    ) {
                        Text(
                            text = "“${UniverseConfig.surpriseMessage}”",
                            fontFamily = PlayfairDisplayFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 18.sp,
                            lineHeight = 27.sp,
                            color = GoldSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 24.dp, vertical = 20.dp)
                                .testTag("surprise_message_text"),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (metrics.isShortViewport) 16.dp else 24.dp))

            AnimatedVisibility(
                visible = isRevealed,
                enter = fadeIn(tween(500)),
            ) {
                GoldenPrimaryButton(
                    text = stringResource(R.string.cta_continue),
                    onClick = onContinue,
                    testTag = "surprise_continue_button",
                )
            }
            }
        }
    }
}
