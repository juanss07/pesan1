package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.R
import com.example.audio.MusicUiState
import com.example.ui.UniverseStep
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

@Composable
fun UniverseTopBar(
    currentStep: UniverseStep,
    explore3DMode: Boolean,
    musicState: MusicUiState,
    onBackClick: () -> Unit,
    onToggleExplore3D: () -> Unit,
    onOpenLyriaStudio: () -> Unit,
    onToggleMute: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAudioPopover by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isUltraCompact = maxWidth < 360.dp
        val isWide = maxWidth >= 720.dp

        Row(
            modifier = Modifier
                .widthIn(max = 1080.dp)
                .fillMaxWidth()
                .padding(horizontal = if (isWide) 12.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
        // Left: Back button + compact 3D Explore toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = currentStep != UniverseStep.WELCOME || explore3DMode,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250)),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = GalaxyTextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
                }
            }
        }

        // Center: minimal orbital progress dots
        MinimalProgressIndicator(currentStep = currentStep)

        // Right: Lyria AI composer + Music speaker + expandable volume control
        Box(contentAlignment = Alignment.CenterEnd) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = onOpenLyriaStudio,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(GalaxyCardBg.copy(alpha = 0.78f))
                        .border(1.dp, GoldBorder, CircleShape)
                        .testTag("open_lyria_studio_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_open_lyria_studio),
                        tint = GoldSecondary,
                        modifier = Modifier.size(17.dp),
                    )
                }

                if (musicState.hasInteracted) {
                    IconButton(
                        onClick = { showAudioPopover = !showAudioPopover },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("music_tune_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.cd_music_settings),
                            tint = GalaxyTextMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                MusicSpeakerButton(
                    musicState = musicState,
                    onClick = onToggleMute,
                )
            }

            if (showAudioPopover) {
                Popup(
                    alignment = Alignment.TopEnd,
                    onDismissRequest = { showAudioPopover = false },
                    properties = PopupProperties(focusable = true),
                ) {
                    Surface(
                        modifier = Modifier
                            .padding(top = 54.dp, end = 4.dp)
                            .widthIn(min = 220.dp, max = 260.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = GalaxyCardOverlay,
                        border = BorderStroke(1.dp, GoldBorder),
                        shadowElevation = 12.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = musicState.activeTrackLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = GalaxyTextPrimary,
                                maxLines = 1,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = when {
                                        musicState.isMuted -> stringResource(R.string.music_muted)
                                        musicState.isPlaying -> stringResource(R.string.music_playing)
                                        else -> stringResource(R.string.music_paused)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldSecondary,
                                )
                                IconButton(
                                    onClick = onTogglePlayPause,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(GoldPrimary.copy(alpha = 0.14f))
                                        .testTag("music_play_pause_button"),
                                ) {
                                    Icon(
                                        imageVector = if (musicState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_music_settings),
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            Slider(
                                value = if (musicState.isMuted) 0f else musicState.volume,
                                onValueChange = onVolumeChange,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldPrimary,
                                    activeTrackColor = GoldPrimary,
                                    inactiveTrackColor = GoldBorder,
                                ),
                                modifier = Modifier.testTag("music_volume_slider"),
                            )
                        }
                    }
                }
            }
        }
        }
/**
 * Compact collapsible floating control dock (<= 12% viewport footprint, solid rgba surface)
 * for inspecting the full-bleed Three.js 3D models.
 */
@Composable
fun ThreeDExploreDock(
    activePreset: ThreeDScenePreset,
    onSelectPreset: (ThreeDScenePreset) -> Unit,
    onResetCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var collapsed by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = GalaxyCardOverlay,
        border = BorderStroke(1.dp, GoldBorder),
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .widthIn(max = 520.dp)
            .testTag("three_d_explore_dock"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "3D Garden • Drag to Orbit, Pinch to Zoom",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldSecondary,
                )
                IconButton(
                    onClick = onResetCamera,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.explore_3d_reset),
                        tint = GalaxyTextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                IconButton(
                    onClick = { collapsed = !collapsed },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = if (collapsed) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = GalaxyTextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            AnimatedVisibility(visible = !collapsed) {
                Row(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThreeDScenePreset.entries.forEach { preset ->
                        val selected = preset == activePreset
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) GoldPrimary else GalaxyCardBg,
                            border = BorderStroke(1.dp, if (selected) GoldSecondary else GalaxySliderBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onSelectPreset(preset) }
                                .testTag("three_d_preset_${preset.jsKey}"),
                        ) {
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) GalaxyBgPrimary else GalaxyTextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicSpeakerButton(
    musicState: MusicUiState,
    onClick: () -> Unit,
) {
    val pulseTransition = rememberInfiniteTransition(label = "speaker_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "speaker_ring",
    )

    val isSoundActive = musicState.hasInteracted && musicState.isPlaying && !musicState.isMuted

    Box(contentAlignment = Alignment.Center) {
        if (isSoundActive) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer {
                        scaleX = ringScale
                        scaleY = ringScale
                    }
                    .border(1.dp, GoldPrimary.copy(alpha = 0.25f), CircleShape)
            )
        }
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(GalaxyCardBg.copy(alpha = 0.78f))
                .border(1.dp, GoldBorder, CircleShape)
                .testTag("music_mute_button"),
        ) {
            Icon(
                imageVector = if (musicState.isMuted || !musicState.isPlaying) {
                    Icons.AutoMirrored.Rounded.VolumeOff
                } else {
                    Icons.AutoMirrored.Rounded.VolumeUp
                },
                contentDescription = if (musicState.isMuted) {
                    stringResource(R.string.cd_music_toggle_unmute)
                } else {
                    stringResource(R.string.cd_music_toggle_mute)
                },
                tint = if (isSoundActive) GoldSecondary else GalaxyTextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun MinimalProgressIndicator(
    currentStep: UniverseStep,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UniverseStep.entries.forEach { step ->
            val isCurrent = step == currentStep
            val isPassed = step.number < currentStep.number
            val width by animateDpAsState(
                targetValue = if (isCurrent) 14.dp else 5.dp,
                animationSpec = tween(350),
                label = "dot_width",
            )
            Box(
                modifier = Modifier
                    .height(5.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCurrent -> GoldPrimary
                            isPassed -> GoldPrimary.copy(alpha = 0.52f)
                            else -> Color(0xFF283149)
                        }
                    )
            )
        }
    }
}

@Composable
fun GoldenPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = tween(150),
        label = "btn_scale",
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GoldPrimary,
            contentColor = GalaxyBgPrimary,
            disabledContainerColor = GoldDark.copy(alpha = 0.25f),
            disabledContentColor = GalaxyTextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(999.dp),
                        ambientColor = GoldGlow,
                        spotColor = GoldGlow,
                    )
                } else {
                    Modifier
                }
            )
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun GoldenGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = tween(150),
        label = "ghost_btn_scale",
    )

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                if (enabled) listOf(GoldPrimary.copy(alpha = 0.75f), GoldSecondary.copy(alpha = 0.9f))
                else listOf(GoldBorder.copy(alpha = 0.25f), GoldBorder.copy(alpha = 0.25f))
            ),
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GalaxyCardBg.copy(alpha = 0.78f),
            contentColor = GoldSecondary,
            disabledContainerColor = GalaxyCardBg.copy(alpha = 0.35f),
            disabledContentColor = GalaxyTextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 30.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
