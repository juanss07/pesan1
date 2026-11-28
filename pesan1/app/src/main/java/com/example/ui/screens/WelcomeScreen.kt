package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.config.UniverseConfig
import com.example.ui.components.AdaptiveScreenContainer
import com.example.ui.components.GoldenGhostButton
import com.example.ui.components.LayoutWidthClass
import com.example.ui.components.VinylPlayer
import com.example.ui.theme.GalaxyTextMuted
import com.example.ui.theme.GalaxyTextPrimary
import com.example.ui.theme.GalaxyTextSecondary
import com.example.ui.theme.GoldSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(
    isSpinning: Boolean,
    onStartJourney: () -> Unit,
    onJourneyReadyToAdvance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var contentVisible by remember { mutableStateOf(false) }
    var transitionTriggered by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        contentVisible = true
    }

    val triggerLaunch: () -> Unit = {
        if (!transitionTriggered) {
            transitionTriggered = true
            onStartJourney()
            scope.launch {
                delay(1050L)
                onJourneyReadyToAdvance()
            }
        }
    }

    AnimatedVisibility(
        visible = contentVisible,
        enter = fadeIn(tween(650)),
        modifier = modifier.fillMaxSize(),
    ) {
        AdaptiveScreenContainer { metrics ->
            val horizontalPad = when (metrics.widthClass) {
                LayoutWidthClass.EXPANDED -> 40.dp
                LayoutWidthClass.MEDIUM -> 32.dp
                LayoutWidthClass.COMPACT -> 22.dp
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPad, vertical = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (metrics.isWideSplitLayout) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(
                                text = UniverseConfig.welcomeTitle,
                                style = MaterialTheme.typography.displayLarge,
                                color = GalaxyTextPrimary,
                                textAlign = TextAlign.Start,
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = UniverseConfig.welcomeSubtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = GalaxyTextSecondary,
                                textAlign = TextAlign.Start,
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = UniverseConfig.welcomeInstruction,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSpinning) GoldSecondary else GalaxyTextMuted,
                                textAlign = TextAlign.Start,
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            GoldenGhostButton(
                                text = UniverseConfig.welcomeButton,
                                onClick = triggerLaunch,
                                enabled = !transitionTriggered,
                                testTag = "begin_journey_button",
                            )
                        }

                        Box(
                            modifier = Modifier.weight(0.95f),
                            contentAlignment = Alignment.Center,
                        ) {
                            VinylPlayer(
                                isSpinning = isSpinning,
                                onTap = triggerLaunch,
                            )
                        }
                    }
                } else {
                    val verticalGap = if (metrics.isShortViewport) 16.dp else 30.dp
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = UniverseConfig.welcomeTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = GalaxyTextPrimary,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = UniverseConfig.welcomeSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GalaxyTextSecondary,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(verticalGap))

                        VinylPlayer(
                            isSpinning = isSpinning,
                            onTap = triggerLaunch,
                        )

                        Spacer(modifier = Modifier.height(if (metrics.isShortViewport) 14.dp else 22.dp))

                        Text(
                            text = UniverseConfig.welcomeInstruction,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSpinning) GoldSecondary else GalaxyTextMuted,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(if (metrics.isShortViewport) 14.dp else 22.dp))

                        GoldenGhostButton(
                            text = UniverseConfig.welcomeButton,
                            onClick = triggerLaunch,
                            enabled = !transitionTriggered,
                            testTag = "begin_journey_button",
                        )
                    }
                }
            }
        }
    }
}
