package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.R
import com.example.config.MemoryConfigItem
import com.example.config.UniverseConfig
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.theme.GalaxyBgPrimary
import com.example.ui.theme.GalaxyCardOverlay
import com.example.ui.theme.GalaxyTextMuted
import com.example.ui.theme.GalaxyTextPrimary
import com.example.ui.theme.GalaxyTextSecondary
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PolaroidCaptionInk
import com.example.ui.theme.PolaroidPaper
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun MemoriesScreen(
    customPhotoUris: Map<String, Uri>,
    revealedMemoryIds: Set<String>,
    focusedMemoryId: String?,
    onToggleFocus: (String) -> Unit,
    onRevealMemory: (String) -> Unit,
    onUpdatePhoto: (String, Uri) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingMemoryId by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val targetId = pendingMemoryId
        if (uri != null && targetId != null) {
            onUpdatePhoto(targetId, uri)
        }
        pendingMemoryId = null
    }

    val totalCount = UniverseConfig.memories.size
    val revealedCount = UniverseConfig.memories.count { revealedMemoryIds.contains(it.id) }
    val allRevealed = revealedCount >= totalCount

    com.example.ui.components.AdaptiveScreenContainer(modifier = modifier) { metrics ->
        val isWide = metrics.widthClass != com.example.ui.components.LayoutWidthClass.COMPACT
        val hPad = if (metrics.widthClass == com.example.ui.components.LayoutWidthClass.EXPANDED) 36.dp else 18.dp
        val maxContainer = if (metrics.widthClass == com.example.ui.components.LayoutWidthClass.EXPANDED) 860.dp else 650.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = hPad, vertical = 16.dp),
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
                    text = UniverseConfig.memoriesTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = GalaxyTextPrimary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = UniverseConfig.memoriesSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GalaxyTextSecondary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(if (metrics.isShortViewport) 18.dp else 28.dp))

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    val cardWidth = when {
                        maxWidth >= 680.dp -> 232.dp
                        maxWidth >= 500.dp -> 204.dp
                        maxWidth < 340.dp -> ((maxWidth - 8.dp) / 2f).coerceIn(124.dp, 152.dp)
                        else -> ((maxWidth - 16.dp) / 2f).coerceIn(138.dp, 182.dp)
                    }
                    val overlapSpacing = when {
                        maxWidth >= 680.dp -> 28.dp
                        isWide -> 16.dp
                        else -> (-10).dp
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(overlapSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UniverseConfig.memories.forEach { item ->
                            val isFocused = focusedMemoryId == item.id
                            val isRevealed = revealedMemoryIds.contains(item.id)
                            PolaroidCard(
                                item = item,
                                customUri = customPhotoUris[item.id],
                                isFocused = isFocused,
                                isRevealed = isRevealed,
                                cardWidth = cardWidth,
                                onTap = { onToggleFocus(item.id) },
                                onRevealed = { onRevealMemory(item.id) },
                                onReplacePhoto = {
                                    pendingMemoryId = item.id
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.zIndex(if (isFocused) 2f else 1f),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = if (allRevealed) {
                        stringResource(R.string.memories_replace_hint)
                    } else {
                        stringResource(R.string.memories_scratch_hint, revealedCount, totalCount)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allRevealed) GalaxyTextMuted else GoldSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("memories_hint_text"),
                )

                Spacer(modifier = Modifier.height(22.dp))

                GoldenPrimaryButton(
                    text = stringResource(R.string.cta_continue),
                    onClick = onContinue,
                    enabled = allRevealed,
                    testTag = "memories_continue_button",
                )
            }
        }
    }
}

@Composable
private fun PolaroidCard(
    item: MemoryConfigItem,
    customUri: Uri?,
    isFocused: Boolean,
    isRevealed: Boolean,
    cardWidth: Dp,
    onTap: () -> Unit,
    onRevealed: () -> Unit,
    onReplacePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFocused) 0f else item.initialRotationDeg,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "polaroid_rotation",
    )
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "polaroid_scale",
    )
    val shadowElev by animateDpAsState(
        targetValue = if (isFocused) 22.dp else 10.dp,
        animationSpec = tween(durationMillis = 300),
        label = "polaroid_shadow",
    )

    Surface(
        shape = RoundedCornerShape(4.dp),
        color = PolaroidPaper,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
        modifier = modifier
            .width(cardWidth)
            .graphicsLayer {
                rotationZ = rotation
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = shadowElev,
                shape = RoundedCornerShape(4.dp),
                ambientColor = if (isFocused) GoldGlow else Color.Black,
                spotColor = if (isFocused) GoldGlow else Color.Black,
            )
            .clickable(
                enabled = isRevealed,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap,
            )
            .testTag("polaroid_${item.id}"),
    ) {
        Column(
            modifier = Modifier.padding(start = 9.dp, end = 9.dp, top = 9.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(GalaxyBgPrimary),
            ) {
                if (customUri != null) {
                    AsyncImage(
                        model = customUri,
                        contentDescription = item.caption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = item.defaultDrawableRes),
                        contentDescription = item.caption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Interactive botanical rose-gold scratch foil overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isRevealed,
                    enter = fadeIn(tween(240)),
                    exit = fadeOut(tween(520)),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    ScratchFoilOverlay(
                        cardId = item.id,
                        isRevealed = isRevealed,
                        onRevealed = onRevealed,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Subtle zero-permission Photo Picker swap action after photo is revealed
                androidx.compose.animation.AnimatedVisibility(
                    visible = isRevealed,
                    enter = fadeIn(tween(320)),
                    exit = fadeOut(tween(200)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                ) {
                    IconButton(
                        onClick = onReplacePhoto,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(GalaxyCardOverlay.copy(alpha = 0.72f))
                            .testTag("replace_photo_${item.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = stringResource(R.string.memories_change_photo),
                            tint = GoldSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.caption,
                fontFamily = PlayfairDisplayFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 13.sp,
                color = PolaroidCaptionInk,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ScratchFoilOverlay(
    cardId: String,
    isRevealed: Boolean,
    onRevealed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridCols = 8
    val gridRows = 10
    val totalCells = gridCols * gridRows
    val revealThresholdCells = (totalCells * 0.45f).toInt()

    val density = LocalDensity.current
    val brushRadiusPx = with(density) { 21.dp.toPx() }

    val scratchPath = remember(cardId) { Path() }
    val coveredGrid = remember(cardId) { BooleanArray(totalCells) }
    var coveredCount by remember(cardId) { mutableIntStateOf(0) }
    var strokeVersion by remember(cardId) { mutableIntStateOf(0) }
    var hasStartedScratching by remember(cardId) { mutableStateOf(false) }
    var activePointerPos by remember(cardId) { mutableStateOf<Offset?>(null) }
    var boxSize by remember(cardId) { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(isRevealed) {
        if (!isRevealed) {
            scratchPath.reset()
            coveredGrid.fill(false)
            coveredCount = 0
            strokeVersion = 0
            hasStartedScratching = false
            activePointerPos = null
        }
    }

    fun markCircleAt(pos: Offset) {
        if (boxSize.width <= 0 || boxSize.height <= 0) return
        val cellW = boxSize.width.toFloat() / gridCols
        val cellH = boxSize.height.toFloat() / gridRows
        val minC = ((pos.x - brushRadiusPx) / cellW).toInt().coerceIn(0, gridCols - 1)
        val maxC = ((pos.x + brushRadiusPx) / cellW).toInt().coerceIn(0, gridCols - 1)
        val minR = ((pos.y - brushRadiusPx) / cellH).toInt().coerceIn(0, gridRows - 1)
        val maxR = ((pos.y + brushRadiusPx) / cellH).toInt().coerceIn(0, gridRows - 1)
        for (r in minR..maxR) {
            for (c in minC..maxC) {
                val idx = r * gridCols + c
                if (!coveredGrid[idx]) {
                    val cx = (c + 0.5f) * cellW
                    val cy = (r + 0.5f) * cellH
                    if (hypot(cx - pos.x, cy - pos.y) <= brushRadiusPx * 1.05f) {
                        coveredGrid[idx] = true
                        coveredCount++
                    }
                }
            }
        }
    }

    fun markSegment(from: Offset, to: Offset) {
        val dist = hypot(to.x - from.x, to.y - from.y)
        val stepSize = (brushRadiusPx * 0.45f).coerceAtLeast(4f)
        val steps = ceil(dist / stepSize).toInt().coerceAtLeast(1)
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            markCircleAt(
                Offset(
                    x = from.x + (to.x - from.x) * t,
                    y = from.y + (to.y - from.y) * t,
                )
            )
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { boxSize = it }
            .pointerInput(cardId, brushRadiusPx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    hasStartedScratching = true
                    var lastPos = down.position
                    activePointerPos = lastPos

                    scratchPath.moveTo(lastPos.x, lastPos.y)
                    scratchPath.lineTo(lastPos.x + 0.5f, lastPos.y + 0.5f)
                    markCircleAt(lastPos)
                    strokeVersion++

                    if (coveredCount >= revealThresholdCells) {
                        activePointerPos = null
                        onRevealed()
                        return@awaitEachGesture
                    }

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                            ?: break

                        if (!change.pressed) {
                            change.consume()
                            activePointerPos = null
                            break
                        }

                        change.consume()
                        val nextPos = change.position
                        scratchPath.quadraticTo(
                            lastPos.x,
                            lastPos.y,
                            (lastPos.x + nextPos.x) / 2f,
                            (lastPos.y + nextPos.y) / 2f,
                        )
                        scratchPath.lineTo(nextPos.x, nextPos.y)
                        markSegment(lastPos, nextPos)
                        lastPos = nextPos
                        activePointerPos = nextPos
                        strokeVersion++

                        if (coveredCount >= revealThresholdCells) {
                            activePointerPos = null
                            onRevealed()
                            break
                        }
                    }
                }
            }
            .testTag("scratch_overlay_$cardId"),
    ) {
        // Offscreen composited canvas so BlendMode.Clear punches transparent holes into the foil
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            // Consume state tick to invalidate Canvas on each scratch frame
            @Suppress("UNUSED_VARIABLE")
            val frameTick = strokeVersion

            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2B1730),
                        Color(0xFF4F2845),
                        Color(0xFF703B5A),
                        Color(0xFF391D38),
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
            )

            // Delicate rose-gold diagonal shimmer sheen
            drawLine(
                color = GoldSecondary.copy(alpha = 0.14f),
                start = Offset(size.width * 0.12f, 0f),
                end = Offset(0f, size.height * 0.25f),
                strokeWidth = 22.dp.toPx(),
            )
            drawLine(
                color = GoldPrimary.copy(alpha = 0.10f),
                start = Offset(size.width, size.height * 0.68f),
                end = Offset(size.width * 0.65f, size.height),
                strokeWidth = 24.dp.toPx(),
            )

            // Subtle floral motif watermark in corners
            val blossomCenters = listOf(
                Offset(size.width * 0.22f, size.height * 0.22f),
                Offset(size.width * 0.78f, size.height * 0.78f),
            )
            blossomCenters.forEach { bc ->
                for (p in 0 until 5) {
                    val ang = (-PI / 2.0 + p * (2.0 * PI / 5.0)).toFloat()
                    drawCircle(
                        color = GoldPrimary.copy(alpha = 0.14f),
                        radius = 4.5.dp.toPx(),
                        center = Offset(
                            bc.x + cos(ang) * 5.dp.toPx(),
                            bc.y + sin(ang) * 5.dp.toPx(),
                        ),
                    )
                }
                drawCircle(
                    color = GoldSecondary.copy(alpha = 0.22f),
                    radius = 2.5.dp.toPx(),
                    center = bc,
                )
            }

            // Inner metallic border
            drawRect(
                color = GoldBorder,
                style = Stroke(width = 1.5.dp.toPx()),
            )

            // Erase scratched regions down to transparent
            drawPath(
                path = scratchPath,
                color = Color.Black,
                style = Stroke(
                    width = brushRadiusPx * 2f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
                blendMode = BlendMode.Clear,
            )
        }

        // Active touch sparkle ring while rubbing
        activePointerPos?.let { pointer ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = GoldSecondary.copy(alpha = 0.55f),
                    radius = brushRadiusPx,
                    center = pointer,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }

        // Initial tactile prompt badge (fades out once the user begins rubbing)
        androidx.compose.animation.AnimatedVisibility(
            visible = !hasStartedScratching,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(GalaxyCardOverlay.copy(alpha = 0.72f))
                    .border(1.dp, GoldBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = GoldSecondary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.memories_scratch_card_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
