package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.UniverseConfig
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GalaxyCardOverlay
import com.example.ui.theme.GalaxyTextPrimary
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import kotlinx.coroutines.delay

@Composable
fun ConfessionScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var cardVisible by remember { mutableStateOf(false) }
    var textRevealStep by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        cardVisible = true
        for (i in 1..UniverseConfig.confessionParagraphs.size + 1) {
            delay(130L)
            textRevealStep = i
        }
    }

    val twinkleTransition = rememberInfiniteTransition(label = "confession_stars")
    val starPulseA by twinkleTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "star_a",
    )
    val starPulseB by twinkleTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "star_b",
    )

    val cardAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (cardVisible) 1f else 0f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "card_alpha",
    )
    val cardOffsetY by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (cardVisible) 0f else 28f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "card_offset",
    )

    com.example.ui.components.AdaptiveScreenContainer(modifier = modifier) { metrics ->
        val isExpanded = metrics.widthClass == com.example.ui.components.LayoutWidthClass.EXPANDED
        val cardMaxWidth = when (metrics.widthClass) {
            com.example.ui.components.LayoutWidthClass.EXPANDED -> 620.dp
            com.example.ui.components.LayoutWidthClass.MEDIUM -> 540.dp
            com.example.ui.components.LayoutWidthClass.COMPACT -> 460.dp
        }
        val innerHPad = if (isExpanded) 36.dp else 22.dp
        val innerVPad = if (metrics.isShortViewport) 22.dp else 30.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isExpanded) 36.dp else 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = cardMaxWidth)
                    .fillMaxWidth(if (isExpanded) 1f else 0.96f)
                    .graphicsLayer {
                        alpha = cardAlpha
                        translationY = cardOffsetY
                    },
                contentAlignment = Alignment.Center,
            ) {
                // Decorative twinkling golden stars around the card
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = GoldSecondary.copy(alpha = starPulseA * 0.75f),
                        radius = 2.4.dp.toPx(),
                        center = Offset(10.dp.toPx(), 18.dp.toPx()),
                    )
                    drawCircle(
                        color = GoldSecondary.copy(alpha = starPulseB * 0.65f),
                        radius = 2.0.dp.toPx(),
                        center = Offset(size.width - 12.dp.toPx(), 34.dp.toPx()),
                    )
                    drawCircle(
                        color = GoldPrimary.copy(alpha = starPulseB * 0.75f),
                        radius = 2.2.dp.toPx(),
                        center = Offset(16.dp.toPx(), size.height - 20.dp.toPx()),
                    )
                    drawCircle(
                        color = GoldSecondary.copy(alpha = starPulseA * 0.7f),
                        radius = 2.6.dp.toPx(),
                        center = Offset(size.width - 10.dp.toPx(), size.height - 26.dp.toPx()),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GalaxyCardOverlay,
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(12.dp),
                            ambientColor = GoldGlow,
                            spotColor = GoldGlow,
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = innerHPad, vertical = innerVPad),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                    // Small rose-gold five-petal blossom ornament
                    BlossomOrnament(
                        alpha = starPulseA,
                        modifier = Modifier.size(26.dp),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = UniverseConfig.confessionTitle,
                        fontFamily = CormorantGaramondFamily,
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        letterSpacing = 1.0.sp,
                        color = GoldPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(13.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        UniverseConfig.confessionParagraphs.forEachIndexed { index, paragraph ->
                            val visible = textRevealStep > index
                            val pAlpha by androidx.compose.animation.core.animateFloatAsState(
                                targetValue = if (visible) 1f else 0f,
                                animationSpec = tween(420),
                                label = "p_alpha_$index",
                            )
                            val pShift by androidx.compose.animation.core.animateFloatAsState(
                                targetValue = if (visible) 0f else 10f,
                                animationSpec = tween(420),
                                label = "p_shift_$index",
                            )
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyLarge,
                                color = GalaxyTextPrimary.copy(alpha = 0.94f),
                                modifier = Modifier.graphicsLayer {
                                    alpha = pAlpha
                                    translationY = pShift
                                },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    GoldenPrimaryButton(
                        text = UniverseConfig.confessionButton,
                        onClick = onContinue,
                        testTag = "confession_ok_button",
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun BlossomOrnament(
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val petalR = size.minDimension * 0.24f
        val orbit = size.minDimension * 0.21f

        drawCircle(
            color = GoldGlow.copy(alpha = alpha * 0.45f),
            radius = size.minDimension * 0.5f,
            center = Offset(cx, cy),
        )
        for (i in 0 until 5) {
            val angle = (-kotlin.math.PI / 2.0 + i * (2.0 * kotlin.math.PI / 5.0)).toFloat()
            val px = cx + kotlin.math.cos(angle) * orbit
            val py = cy + kotlin.math.sin(angle) * orbit
            drawCircle(
                color = GoldPrimary.copy(alpha = 0.72f + 0.28f * alpha),
                radius = petalR,
                center = Offset(px, py),
            )
        }
        drawCircle(
            color = GoldSecondary,
            radius = petalR * 0.65f,
            center = Offset(cx, cy),
        )
    }
}
