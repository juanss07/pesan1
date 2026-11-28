package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.UniverseConfig
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.theme.GalaxyBgPrimary
import com.example.ui.theme.GalaxyCardBg
import com.example.ui.theme.GalaxyCardOverlay
import com.example.ui.theme.GalaxySliderBorder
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
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

@Composable
fun OrbitsScreen(
    orbitAligned: Boolean,
    showNoPressureDialog: Boolean,
    onOrbitAligned: () -> Unit,
    onShowNoPressureDialog: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val sliderProgress = remember { Animatable(if (orbitAligned) 1f else 0f) }
    val celebrationBurst = remember { Animatable(if (orbitAligned) 1f else 0f) }

    LaunchedEffect(orbitAligned) {
        if (orbitAligned) {
            sliderProgress.animateTo(1f, tween(250))
            celebrationBurst.snapTo(0f)
            celebrationBurst.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
        } else {
            sliderProgress.snapTo(0f)
            celebrationBurst.snapTo(0f)
        }
    }

    com.example.ui.components.AdaptiveScreenContainer(modifier = modifier) { metrics ->
        val isWide = metrics.widthClass != com.example.ui.components.LayoutWidthClass.COMPACT
        val maxW = if (metrics.widthClass == com.example.ui.components.LayoutWidthClass.EXPANDED) 760.dp else 620.dp
        val orbitsHeight = when {
            metrics.isShortViewport -> 115.dp
            isWide -> 165.dp
            else -> 142.dp
        }
        val vGap = if (metrics.isShortViewport) 16.dp else 24.dp
        val dodgeScale = if (metrics.availableWidth < 380.dp) 0.58f else 1f

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWide) 36.dp else 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = maxW)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = UniverseConfig.orbitsTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = GalaxyTextPrimary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = UniverseConfig.finalQuestion,
                    fontFamily = PlayfairDisplayFamily,
                    fontSize = if (isWide) 26.sp else 22.sp,
                    lineHeight = if (isWide) 34.sp else 30.sp,
                    color = GoldSecondary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(vGap))

                // Dual orbits converging + heart symbol on alignment
                ConvergingOrbitsVisual(
                    progress = sliderProgress.value,
                    aligned = orbitAligned,
                    burstProgress = celebrationBurst.value,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(orbitsHeight),
                )

                Spacer(modifier = Modifier.height(vGap))

                // Capsule Blossom Slider
                OrbitStarSlider(
                    progress = sliderProgress.value,
                    locked = orbitAligned,
                    onProgressChanged = { next ->
                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                            sliderProgress.snapTo(next)
                        }
                    },
                    onDragEnded = { finalProgress ->
                        scope.launch {
                            if (finalProgress >= 0.90f) {
                                sliderProgress.animateTo(1f, tween(180))
                                if (!orbitAligned) {
                                    onOrbitAligned()
                                }
                            } else {
                                sliderProgress.animateTo(
                                    0f,
                                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
                                )
                            }
                        }
                    },
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Yes (only selectable option) + playful unselectable No button
                var noTapAttempts by remember(orbitAligned) { mutableIntStateOf(0) }
                val dodgeOffsets = remember {
                    listOf(
                        0 to 0,
                        36 to -14,
                        -38 to 14,
                        32 to 16,
                        -30 to -16,
                    )
                }
                val noLabels = remember {
                    listOf(
                        null,
                        "Gabisa 🙈",
                        "Yakin? 🌸",
                        "Cuma bisa Yes 💕",
                        "Tetep No? 😝",
                    )
                }
                val currentOffsetPair = dodgeOffsets[noTapAttempts % dodgeOffsets.size]
                val noOffsetX by animateDpAsState(
                    targetValue = (currentOffsetPair.first * dodgeScale).dp,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
                    label = "no_btn_x",
                )
                val noOffsetY by animateDpAsState(
                    targetValue = (currentOffsetPair.second * dodgeScale).dp,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
                    label = "no_btn_y",
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GoldenPrimaryButton(
                        text = stringResource(R.string.orbits_yes_button),
                        enabled = !orbitAligned,
                        onClick = {
                            scope.launch {
                                sliderProgress.animateTo(1f, tween(260))
                                if (!orbitAligned) {
                                    onOrbitAligned()
                                }
                            }
                        },
                        testTag = "orbits_yes_button",
                    )

                    OutlinedButton(
                        onClick = { noTapAttempts++ },
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, GalaxySliderBorder.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = GalaxyCardBg.copy(alpha = 0.45f),
                            contentColor = GalaxyTextMuted,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .offset(x = noOffsetX, y = noOffsetY)
                            .alpha(0.68f)
                            .testTag("orbits_no_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = GalaxyTextMuted,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = noLabels[noTapAttempts % noLabels.size]
                                ?: stringResource(R.string.orbits_no_button),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                if (noTapAttempts > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.orbits_no_locked_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldSecondary.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("no_locked_hint"),
                    )
                }
            }
        }
    }

    if (showNoPressureDialog) {
        AlertDialog(
            onDismissRequest = { onShowNoPressureDialog(false) },
            containerColor = GalaxyCardOverlay,
            titleContentColor = GoldSecondary,
            textContentColor = GalaxyTextPrimary,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = stringResource(R.string.orbits_no_pressure_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldSecondary,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.orbits_no_pressure_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GalaxyTextPrimary.copy(alpha = 0.9f),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { onShowNoPressureDialog(false) },
                    modifier = Modifier.testTag("no_pressure_return_button"),
                ) {
                    Text(
                        text = stringResource(R.string.orbits_return),
                        color = GoldPrimary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
        )
    }
}

@Composable
private fun OrbitStarSlider(
    progress: Float,
    locked: Boolean,
    onProgressChanged: (Float) -> Unit,
    onDragEnded: (Float) -> Unit,
) {
    val thumbSize = 40.dp
    val trackHeight = 48.dp // 48dp minimum touch target height
    val horizontalPad = 4.dp

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val trackWidth = minOf(maxWidth - 16.dp, if (maxWidth >= 560.dp) 360.dp else 290.dp)
        val density = LocalDensity.current
        val usableTravelPx = with(density) { (trackWidth - thumbSize - horizontalPad * 2).toPx() }.coerceAtLeast(1f)

        val latestProgress by rememberUpdatedState(progress)
        val thumbCenterPadPx = with(density) { (horizontalPad + thumbSize / 2f).toPx() }

        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(RoundedCornerShape(999.dp))
                .background(GalaxyCardBg.copy(alpha = 0.85f))
                .border(
                    width = 1.dp,
                    color = if (progress > 0.7f) GoldPrimary.copy(alpha = 0.65f) else GalaxySliderBorder,
                    shape = RoundedCornerShape(999.dp),
                )
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
                }
                .pointerInput(locked, usableTravelPx) {
                    if (locked) return@pointerInput
                    var dragProgress = 0f
                    var hasTriggered = false
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            dragProgress = latestProgress
                            hasTriggered = false
                            val touchFrac = ((startOffset.x - thumbCenterPadPx) / usableTravelPx)
                                .coerceIn(0f, 1f)
                            if (touchFrac in (dragProgress + 0.01f)..0.35f) {
                                dragProgress = touchFrac
                                onProgressChanged(dragProgress)
                            }
                        },
                        onDragEnd = {
                            if (!hasTriggered) {
                                onDragEnded(dragProgress)
                            }
                        },
                        onDragCancel = {
                            if (!hasTriggered) {
                                onDragEnded(dragProgress)
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            if (hasTriggered) return@detectHorizontalDragGestures
                            val deltaFrac = dragAmount / usableTravelPx
                            dragProgress = (dragProgress + deltaFrac).coerceIn(0f, 1f)
                            onProgressChanged(dragProgress)
                            if (dragProgress >= 0.92f) {
                                hasTriggered = true
                                onDragEnded(1f)
                            }
                        },
                    )
                }
                .testTag("orbit_star_slider"),
            contentAlignment = Alignment.CenterStart,
        ) {
            // Golden progress fill inside capsule
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(thumbSize + with(density) { (usableTravelPx * progress).toDp() } + horizontalPad)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                GoldDark.copy(alpha = 0.28f),
                                GoldPrimary.copy(alpha = 0.45f),
                            )
                        )
                    )
            )

            // Instruction text fading as user drags right
            Text(
                text = stringResource(R.string.orbits_slider_instruction),
                style = MaterialTheme.typography.labelSmall,
                color = GalaxyTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 34.dp, end = 12.dp)
                    .alpha((1f - progress * 1.8f).coerceIn(0f, 1f)),
            )

            // Glowing Golden Star Thumb
            val xOffsetPx = (usableTravelPx * progress).roundToInt()
            Box(
                modifier = Modifier
                    .padding(start = horizontalPad)
                    .offset { IntOffset(xOffsetPx, 0) }
                    .size(thumbSize)
                    .shadow(
                        elevation = 14.dp,
                        shape = CircleShape,
                        ambientColor = GoldGlow,
                        spotColor = GoldGlow,
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF3CC), GoldSecondary, GoldPrimary)
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    drawBlossomIcon(
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.minDimension * 0.42f,
                        petalColor = GalaxyBgPrimary,
                        centerColor = GoldSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConvergingOrbitsVisual(
    progress: Float,
    aligned: Boolean,
    burstProgress: Float,
    modifier: Modifier = Modifier,
) {
    val heartScale by animateFloatAsState(
        targetValue = if (aligned) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 260f),
        label = "heart_scale",
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val orbitRadius = minOf(size.height * 0.42f, size.width * 0.24f)
        val separation = (1f - progress) * orbitRadius * 0.92f

        val leftCenter = Offset(cx - separation, cy)
        val rightCenter = Offset(cx + separation, cy)

        // Left & Right delicate botanical wreath rings
        drawCircle(
            color = com.example.ui.theme.BotanicalSage.copy(alpha = 0.42f + progress * 0.35f),
            radius = orbitRadius,
            center = leftCenter,
            style = Stroke(width = 1.4.dp.toPx()),
        )
        drawCircle(
            color = GoldPrimary.copy(alpha = 0.42f + progress * 0.35f),
            radius = orbitRadius,
            center = rightCenter,
            style = Stroke(width = 1.4.dp.toPx()),
        )

        // Twin approaching 5-petal flowers
        val leftFlowerPos = Offset(leftCenter.x - orbitRadius * (1f - progress * 0.85f), cy)
        val rightFlowerPos = Offset(rightCenter.x + orbitRadius * (1f - progress * 0.85f), cy)

        drawBlossomIcon(
            center = leftFlowerPos,
            radius = 10.dp.toPx(),
            petalColor = GoldPrimary,
            centerColor = Color(0xFFFFF5D6),
        )
        drawBlossomIcon(
            center = rightFlowerPos,
            radius = 10.dp.toPx(),
            petalColor = GoldSecondary,
            centerColor = GoldPrimary,
        )

        // When aligned: radiant heart + petal shower
        if (heartScale > 0.02f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldGlow.copy(alpha = 0.68f * heartScale), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = orbitRadius * 1.2f,
                ),
                radius = orbitRadius * 1.2f,
                center = Offset(cx, cy),
            )

            drawHeartSymbol(
                center = Offset(cx, cy),
                sizePx = 22.dp.toPx() * heartScale,
                color = GoldPrimary,
            )

            if (burstProgress < 0.99f) {
                val fade = (1f - burstProgress).coerceIn(0f, 1f)
                for (i in 0 until 22) {
                    val angle = (i / 22f) * (2f * PI.toFloat())
                    val dist = (18.dp.toPx() + burstProgress * orbitRadius * 1.5f)
                    drawCircle(
                        color = if (i % 2 == 0) GoldPrimary.copy(alpha = fade * 0.85f) else GoldSecondary.copy(alpha = fade * 0.85f),
                        radius = 2.8.dp.toPx(),
                        center = Offset(cx + cos(angle) * dist, cy + sin(angle) * dist),
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBlossomIcon(
    center: Offset,
    radius: Float,
    petalColor: Color,
    centerColor: Color,
) {
    val petalR = radius * 0.45f
    val orbit = radius * 0.44f
    for (i in 0 until 5) {
        val angle = (-PI / 2.0 + i * (2.0 * PI / 5.0)).toFloat()
        val px = center.x + cos(angle) * orbit
        val py = center.y + sin(angle) * orbit
        drawCircle(
            color = petalColor,
            radius = petalR,
            center = Offset(px, py),
        )
    }
    drawCircle(
        color = centerColor,
        radius = petalR * 0.62f,
        center = center,
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHeartSymbol(
    center: Offset,
    sizePx: Float,
    color: Color,
) {
    val w = sizePx
    val h = sizePx
    val path = Path().apply {
        moveTo(center.x, center.y + h * 0.42f)
        cubicTo(
            center.x - w * 0.68f, center.y + h * 0.02f,
            center.x - w * 0.56f, center.y - h * 0.52f,
            center.x, center.y - h * 0.14f,
        )
        cubicTo(
            center.x + w * 0.56f, center.y - h * 0.52f,
            center.x + w * 0.68f, center.y + h * 0.02f,
            center.x, center.y + h * 0.42f,
        )
        close()
    }
    drawPath(path = path, color = color)
}
