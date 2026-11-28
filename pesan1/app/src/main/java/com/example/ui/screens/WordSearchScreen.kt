package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.UniverseConfig
import com.example.ui.GridCell
import com.example.ui.WordSearchState
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.theme.GalaxyBgPrimary
import com.example.ui.theme.GalaxyCardBg
import com.example.ui.theme.GalaxyTextMuted
import com.example.ui.theme.GalaxyTextPrimary
import com.example.ui.theme.GalaxyTextSecondary
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.PlayfairDisplayFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun WordSearchScreen(
    state: WordSearchState,
    onActiveSelectionChanged: (List<GridCell>) -> Unit,
    onCommitSelection: (List<GridCell>) -> Unit,
    onClearMismatch: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.showMismatchFlash) {
        if (state.showMismatchFlash) {
            delay(650L)
            onClearMismatch()
        }
    }

    var tapAnchor by remember { mutableStateOf<GridCell?>(null) }

    com.example.ui.components.AdaptiveScreenContainer(modifier = modifier) { metrics ->
        val isWide = metrics.isWideSplitLayout
        val hPad = if (isWide) 36.dp else 18.dp
        val maxContainerWidth = if (isWide) 920.dp else 620.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = hPad, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val headerAndProgress: @Composable (Alignment.Horizontal, TextAlign) -> Unit = { align, textAlign ->
                Column(
                    horizontalAlignment = align,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = UniverseConfig.wordSearchTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = GalaxyTextPrimary,
                        textAlign = textAlign,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = UniverseConfig.wordSearchSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GalaxyTextSecondary,
                        textAlign = textAlign,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = UniverseConfig.wordSearchHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldSecondary.copy(alpha = 0.85f),
                        textAlign = textAlign,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Word status chips (accessibility + non-color-only status)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UniverseConfig.targetWords.forEach { word ->
                            val found = state.foundWords.contains(word)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (found) GoldPrimary.copy(alpha = 0.18f) else GalaxyCardBg.copy(alpha = 0.7f),
                                border = BorderStroke(
                                    1.dp,
                                    if (found) GoldPrimary else GoldBorder.copy(alpha = 0.45f)
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (found) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = GoldSecondary,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                    Text(
                                        text = word,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (found) GoldSecondary else GalaxyTextMuted,
                                        fontWeight = if (found) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val gridBlock: @Composable () -> Unit = {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    val spacing = if (isWide) 10.dp else 8.dp
                    val maxGridSide = minOf(maxWidth - 12.dp, if (isWide) 324.dp else 284.dp)
                    val cellSize = ((maxGridSide - spacing * 4) / 5f).coerceIn(42.dp, 56.dp)
                    val gridTotalSize = cellSize * 5 + spacing * 4

                var gridPxSize by remember { mutableStateOf(IntSize.Zero) }
                val density = LocalDensity.current
                val dragThresholdPx = with(density) { 8.dp.toPx() }
                val spacingPx = with(density) { spacing.toPx() }
                val cellPx = with(density) { cellSize.toPx() }

                fun offsetToCell(pos: Offset): GridCell? {
                    if (gridPxSize.width <= 0 || gridPxSize.height <= 0) return null
                    val step = cellPx + spacingPx
                    val col = (pos.x / step).toInt()
                    val row = (pos.y / step).toInt()
                    if (row !in 0..4 || col !in 0..4) return null
                    return GridCell(row, col)
                }

                Box(
                    modifier = Modifier.size(gridTotalSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(spacing),
                        modifier = Modifier
                            .size(gridTotalSize)
                            .onSizeChanged { gridPxSize = it }
                            .pointerInput(state.foundWords, tapAnchor) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val startCell = offsetToCell(down.position) ?: return@awaitEachGesture
                                    down.consume()

                                    var isDragging = false
                                    var currentList = listOf(startCell)
                                    onActiveSelectionChanged(currentList)

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id }
                                            ?: event.changes.firstOrNull()
                                            ?: break

                                        if (!change.pressed) {
                                            change.consume()
                                            if (isDragging) {
                                                tapAnchor = null
                                                onCommitSelection(currentList)
                                            } else {
                                                // Tap interaction fallback: 2-tap line selection
                                                val prevAnchor = tapAnchor
                                                if (prevAnchor == null) {
                                                    tapAnchor = startCell
                                                    onActiveSelectionChanged(listOf(startCell))
                                                } else if (prevAnchor == startCell) {
                                                    tapAnchor = null
                                                    onActiveSelectionChanged(emptyList())
                                                } else if (prevAnchor.row == startCell.row || prevAnchor.col == startCell.col) {
                                                    val line = buildOrthogonalLine(prevAnchor, startCell)
                                                    tapAnchor = null
                                                    onCommitSelection(line)
                                                } else {
                                                    tapAnchor = startCell
                                                    onActiveSelectionChanged(listOf(startCell))
                                                }
                                            }
                                            break
                                        }

                                        val distance = (change.position - down.position).getDistance()
                                        if (distance > dragThresholdPx) {
                                            isDragging = true
                                        }
                                        if (isDragging) {
                                            change.consume()
                                            val targetCell = offsetToCell(change.position)
                                            if (targetCell != null) {
                                                val snapped = buildOrthogonalLine(startCell, targetCell)
                                                if (snapped != currentList) {
                                                    currentList = snapped
                                                    onActiveSelectionChanged(currentList)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            .testTag("word_search_grid"),
                    ) {
                        UniverseConfig.wordSearchGrid.forEachIndexed { r, rowChars ->
                            Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                                rowChars.forEachIndexed { c, ch ->
                                    val cell = GridCell(r, c)
                                    val isFound = state.foundCells.contains(cell)
                                    val isSelected = state.activeSelection.contains(cell)
                                    WordGridTile(
                                        letter = ch,
                                        isFound = isFound,
                                        isSelected = isSelected,
                                        isMismatch = state.showMismatchFlash && !isFound,
                                        size = cellSize,
                                    )
                                }
                            }
                        }
                    }

                    // Soft golden particle burst on word discovery
                    WordDiscoveryParticles(
                        celebrationTick = state.celebrationTick,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                }
            }

            val statusAndContinueBlock: @Composable (Alignment.Horizontal, TextAlign) -> Unit = { align, textAlign ->
                val statusText = when {
                    state.allWordsFound -> stringResource(R.string.word_search_found_all)
                    state.showMismatchFlash -> stringResource(R.string.word_search_try_again)
                    state.lastDiscoveredWord != null ->
                        stringResource(R.string.word_search_found_format, state.lastDiscoveredWord)
                    else -> stringResource(
                        R.string.word_search_progress_format,
                        state.foundWords.size,
                        UniverseConfig.targetWords.size,
                    )
                }

                Column(
                    horizontalAlignment = align,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when {
                            state.allWordsFound || state.lastDiscoveredWord != null -> GoldSecondary
                            state.showMismatchFlash -> GalaxyTextMuted
                            else -> GalaxyTextSecondary
                        },
                        textAlign = textAlign,
                        modifier = Modifier.testTag("word_search_status"),
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(
                            R.string.word_search_progress_format,
                            state.foundWords.size,
                            UniverseConfig.targetWords.size,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = GalaxyTextMuted,
                        textAlign = textAlign,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (state.allWordsFound) {
                        GoldenPrimaryButton(
                            text = stringResource(R.string.cta_continue),
                            onClick = onContinue,
                            enabled = true,
                            testTag = "word_search_continue_button",
                        )
                    } else {
                        GoldenPrimaryButton(
                            text = stringResource(R.string.cta_continue),
                            onClick = {},
                            enabled = false,
                            testTag = "word_search_continue_button",
                        )
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier
                        .widthIn(max = maxContainerWidth)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(36.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        headerAndProgress(Alignment.Start, TextAlign.Start)
                        Spacer(modifier = Modifier.height(22.dp))
                        statusAndContinueBlock(Alignment.Start, TextAlign.Start)
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        gridBlock()
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContainerWidth)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    headerAndProgress(Alignment.CenterHorizontally, TextAlign.Center)
                    Spacer(modifier = Modifier.height(if (metrics.isShortViewport) 14.dp else 20.dp))
                    gridBlock()
                    Spacer(modifier = Modifier.height(16.dp))
                    statusAndContinueBlock(Alignment.CenterHorizontally, TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun WordGridTile(
    letter: Char,
    isFound: Boolean,
    isSelected: Boolean,
    isMismatch: Boolean,
    size: androidx.compose.ui.unit.Dp,
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isFound -> GoldPrimary
            isSelected -> GoldSecondary
            isMismatch -> Color(0xFF1D182A)
            else -> GalaxyCardBg.copy(alpha = 0.88f)
        },
        animationSpec = tween(220),
        label = "tile_bg",
    )

    val textColor by animateColorAsState(
        targetValue = if (isFound || isSelected) GalaxyBgPrimary else GalaxyTextPrimary,
        animationSpec = tween(220),
        label = "tile_text",
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isFound || isSelected -> GoldSecondary
            else -> Color.White.copy(alpha = 0.08f)
        },
        animationSpec = tween(220),
        label = "tile_border",
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isSelected -> 1.07f
            isFound -> 1.02f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 400f),
        label = "tile_scale",
    )

    val stateLabel = when {
        isFound -> "found"
        isSelected -> "selected"
        else -> "unselected"
    }

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (isFound || isSelected) {
                    Modifier.shadow(10.dp, RoundedCornerShape(10.dp), ambientColor = GoldGlow, spotColor = GoldGlow)
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .semantics {
                contentDescription = "Letter $letter, $stateLabel"
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter.toString(),
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = textColor,
        )
    }
}

@Composable
private fun WordDiscoveryParticles(
    celebrationTick: Int,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(1f) }
    var activeTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(celebrationTick) {
        if (celebrationTick > 0) {
            activeTick = celebrationTick
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(850))
        }
    }

    if (activeTick > 0 && progress.value < 0.99f) {
        Canvas(modifier = modifier) {
            val t = progress.value
            val alpha = (1f - t).coerceIn(0f, 1f)
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension * 0.55f

            for (i in 0 until 18) {
                val angle = (i / 18f) * (2f * PI.toFloat()) + activeTick * 0.4f
                val dist = maxR * (0.25f + t * 0.85f) * (0.7f + (i % 3) * 0.18f)
                val px = cx + cos(angle) * dist
                val py = cy + sin(angle) * dist
                drawCircle(
                    color = GoldSecondary.copy(alpha = alpha * 0.85f),
                    radius = (2.8f - t * 1.5f).coerceAtLeast(1f).dp.toPx(),
                    center = Offset(px, py),
                )
            }
        }
    }
}

private fun buildOrthogonalLine(start: GridCell, end: GridCell): List<GridCell> {
    val dRow = end.row - start.row
    val dCol = end.col - start.col
    return if (abs(dCol) >= abs(dRow)) {
        val step = if (dCol >= 0) 1 else -1
        val count = abs(dCol)
        (0..count).map { offset -> GridCell(start.row, start.col + offset * step) }
    } else {
        val step = if (dRow >= 0) 1 else -1
        val count = abs(dRow)
        (0..count).map { offset -> GridCell(start.row + offset * step, start.col) }
    }
}
