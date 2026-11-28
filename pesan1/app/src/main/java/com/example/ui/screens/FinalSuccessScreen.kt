package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.UniverseConfig
import com.example.ui.components.GoldenGhostButton
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GalaxyTextMuted
import com.example.ui.theme.GalaxyTextPrimary
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.PlayfairDisplayFamily

@Composable
fun FinalSuccessScreen(
    onOpenWhatsApp: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val transition = rememberInfiniteTransition(label = "final_orbits")
    val orbitSpin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbit_spin",
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_pulse",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(650)),
        modifier = modifier.fillMaxSize(),
    ) {
        com.example.ui.components.AdaptiveScreenContainer { metrics ->
            val isWide = metrics.widthClass != com.example.ui.components.LayoutWidthClass.COMPACT
            val maxW = if (metrics.widthClass == com.example.ui.components.LayoutWidthClass.EXPANDED) 760.dp else 620.dp
            val wreathSize = if (metrics.isShortViewport) 112.dp else if (isWide) 156.dp else 136.dp
            val quoteFontSize = if (isWide) 32.sp else if (metrics.availableWidth < 360.dp) 24.sp else 28.sp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isWide) 36.dp else 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxW)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Canvas(modifier = Modifier.size(wreathSize)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.38f

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(GoldGlow.copy(alpha = glowPulse * 0.55f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = r * 1.45f,
                            ),
                            radius = r * 1.45f,
                            center = Offset(cx, cy),
                        )

                        rotate(degrees = orbitSpin, pivot = Offset(cx, cy)) {
                            drawCircle(
                                color = com.example.ui.theme.BotanicalSage.copy(alpha = 0.55f),
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.4.dp.toPx()),
                            )
                            for (i in 0 until 8) {
                                val ang = (i / 8f) * (2f * kotlin.math.PI.toFloat())
                                val fx = cx + kotlin.math.cos(ang) * r
                                val fy = cy + kotlin.math.sin(ang) * r
                                drawCircle(
                                    color = if (i % 2 == 0) GoldPrimary else GoldSecondary,
                                    radius = 4.2.dp.toPx(),
                                    center = Offset(fx, fy),
                                )
                            }
                        }

                        // Center glowing heart
                        val hw = 19.dp.toPx()
                        val heart = Path().apply {
                            moveTo(cx, cy + hw * 0.42f)
                            cubicTo(
                                cx - hw * 0.68f, cy + hw * 0.02f,
                                cx - hw * 0.56f, cy - hw * 0.52f,
                                cx, cy - hw * 0.14f,
                            )
                            cubicTo(
                                cx + hw * 0.56f, cy - hw * 0.52f,
                                cx + hw * 0.68f, cy + hw * 0.02f,
                                cx, cy + hw * 0.42f,
                            )
                            close()
                        }
                        drawPath(path = heart, color = GoldPrimary)
                    }

                    Spacer(modifier = Modifier.height(if (metrics.isShortViewport) 14.dp else 22.dp))

                    Text(
                        text = "“${UniverseConfig.finalMessage}”",
                        fontFamily = CormorantGaramondFamily,
                        fontSize = quoteFontSize,
                        lineHeight = (quoteFontSize.value + 10f).sp,
                        letterSpacing = 0.8.sp,
                        color = GalaxyTextPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = UniverseConfig.footerText,
                        fontFamily = PlayfairDisplayFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 15.sp,
                        color = GoldSecondary.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(if (metrics.isShortViewport) 18.dp else 28.dp))

                    GoldenPrimaryButton(
                        text = stringResource(R.string.final_whatsapp_cta),
                        onClick = onOpenWhatsApp,
                        testTag = "final_whatsapp_button",
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    GoldenGhostButton(
                        text = stringResource(R.string.final_restart),
                        onClick = onRestart,
                        testTag = "restart_button",
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = UniverseConfig.brandTitle,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.4.sp,
                        color = GalaxyTextMuted.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}
