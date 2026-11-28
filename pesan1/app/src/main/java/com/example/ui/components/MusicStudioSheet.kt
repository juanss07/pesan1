package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ai.LyriaModelOption
import com.example.audio.MusicUiState
import com.example.ui.MusicGenUiState
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GalaxyBgPrimary
import com.example.ui.theme.GalaxyCardBg
import com.example.ui.theme.GalaxyCardOverlay
import com.example.ui.theme.GalaxySliderBorder
import com.example.ui.theme.GalaxyTextMuted
import com.example.ui.theme.GalaxyTextPrimary
import com.example.ui.theme.GalaxyTextSecondary
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary

private val RomanticPromptPresets = listOf(
    "Spring blossom garden piano and warm strings, gentle waltz tempo, romantic and soft",
    "Twilight rose garden harp and celesta lullaby under warm lantern glow",
    "Soft vinyl Rhodes chords in a blooming flower conservatory, dreamy and intimate",
    "Gentle acoustic guitar and warm botanical flute melody, 74 BPM",
)

@Composable
fun MusicStudioDialog(
    visible: Boolean,
    selectedModel: LyriaModelOption,
    musicGenState: MusicGenUiState,
    musicUiState: MusicUiState,
    onSelectModel: (LyriaModelOption) -> Unit,
    onGenerate: (String, LyriaModelOption) -> Unit,
    onUseOriginalTrack: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return

    var prompt by remember { mutableStateOf(RomanticPromptPresets.first()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = GalaxyCardOverlay,
            border = BorderStroke(1.dp, GoldBorder),
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .testTag("music_studio_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.lyria_studio_title),
                            fontFamily = CormorantGaramondFamily,
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldSecondary,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.popup_close),
                            tint = GalaxyTextSecondary,
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.lyria_studio_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GalaxyTextSecondary,
                )

                // Model length selector: lyria-3-clip-preview vs lyria-3-pro-preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LyriaModelOption.entries.forEach { option ->
                        val selected = option == selectedModel
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) GoldPrimary.copy(alpha = 0.18f) else GalaxyCardBg,
                            border = BorderStroke(1.dp, if (selected) GoldPrimary else GalaxySliderBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectModel(option) }
                                .testTag("lyria_model_${option.name.lowercase()}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) GoldSecondary else GalaxyTextPrimary,
                                )
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GalaxyTextMuted,
                                )
                            }
                        }
                    }
                }

                // Mood presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val shortLabels = listOf("Blossom Piano", "Rose Harp", "Vinyl Waltz", "Botanical Flute")
                    RomanticPromptPresets.forEachIndexed { idx, presetText ->
                        val active = prompt == presetText
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) GoldPrimary.copy(alpha = 0.16f) else GalaxyCardBg,
                            border = BorderStroke(1.dp, if (active) GoldPrimary else GalaxySliderBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { prompt = presetText },
                        ) {
                            Text(
                                text = shortLabels[idx],
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) GoldSecondary else GalaxyTextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = {
                        Text(
                            text = stringResource(R.string.lyria_prompt_label),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = GalaxySliderBorder,
                        focusedTextColor = GalaxyTextPrimary,
                        unfocusedTextColor = GalaxyTextPrimary,
                        focusedLabelColor = GoldSecondary,
                        unfocusedLabelColor = GalaxyTextMuted,
                        cursorColor = GoldPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lyria_prompt_input"),
                )

                // Generation Status
                when (musicGenState) {
                    is MusicGenUiState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GalaxyCardBg)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                color = GoldPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.lyria_generating_status, musicGenState.modelId),
                                style = MaterialTheme.typography.bodyMedium,
                                color = GoldSecondary,
                            )
                        }
                    }

                    is MusicGenUiState.Success -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GoldPrimary.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, GoldBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.lyria_ready_status, musicGenState.track.modelId),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldSecondary,
                                )
                                musicGenState.track.notesOrLyrics?.let { notes ->
                                    Text(
                                        text = notes,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GalaxyTextPrimary.copy(alpha = 0.9f),
                                    )
                                }
                            }
                        }
                    }

                    is MusicGenUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF2B1420),
                            border = BorderStroke(1.dp, Color(0xFFE07A96).copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lyria_error_banner"),
                        ) {
                            Text(
                                text = musicGenState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFFC8D6),
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    MusicGenUiState.Idle -> Unit
                }

                // Generate Button + Optional Restore Original
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (musicUiState.isCustomAiTrack) {
                        TextButton(onClick = onUseOriginalTrack) {
                            Text(
                                text = stringResource(R.string.lyria_use_original),
                                style = MaterialTheme.typography.labelSmall,
                                color = GalaxyTextSecondary,
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    val isGenerating = musicGenState is MusicGenUiState.Loading
                    GoldenPrimaryButton(
                        text = if (isGenerating) stringResource(R.string.lyria_composing_cta)
                        else stringResource(R.string.lyria_compose_cta),
                        onClick = { onGenerate(prompt, selectedModel) },
                        enabled = !isGenerating,
                        testTag = "generate_music_button",
                    )
                }
            }
        }
    }
}
