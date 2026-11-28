package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.UniverseConfig
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GalaxyBgPrimary
import com.example.ui.theme.GalaxyCardOverlay
import com.example.ui.theme.GalaxySliderBorder
import com.example.ui.theme.GalaxyTextMuted
import com.example.ui.theme.GalaxyTextPrimary
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary

@Composable
fun SuccessModal(
    visible: Boolean,
    initialMessage: String,
    initialPhone: String,
    onSendWhatsApp: (message: String, phone: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var messageText by remember(visible) {
        mutableStateOf(initialMessage.ifBlank { UniverseConfig.whatsAppDefaultMessage })
    }
    var phoneText by remember(visible) {
        mutableStateOf(initialPhone)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(420)),
        exit = fadeOut(tween(350)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GalaxyBgPrimary.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(420, easing = FastOutSlowInEasing),
                ) + fadeIn(tween(420)),
                exit = scaleOut(targetScale = 0.94f, animationSpec = tween(300)) + fadeOut(tween(300)),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GalaxyCardOverlay,
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .widthIn(max = 500.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 32.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = GoldGlow,
                            spotColor = GoldGlow,
                        )
                        .testTag("success_modal"),
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = UniverseConfig.popupTitle,
                            fontFamily = CormorantGaramondFamily,
                            fontSize = 32.sp,
                            color = GoldPrimary,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = UniverseConfig.popupSubtitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldSecondary,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = UniverseConfig.popupMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GalaxyTextPrimary.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            label = {
                                Text(
                                    text = stringResource(R.string.popup_whatsapp_message_label),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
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
                                .testTag("whatsapp_message_input"),
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = phoneText,
                            onValueChange = { phoneText = it },
                            label = {
                                Text(
                                    text = stringResource(R.string.popup_whatsapp_phone_label),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(12.dp),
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
                                .testTag("whatsapp_phone_input"),
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        GoldenPrimaryButton(
                            text = stringResource(R.string.popup_whatsapp_send),
                            enabled = messageText.isNotBlank(),
                            onClick = { onSendWhatsApp(messageText, phoneText) },
                            testTag = "whatsapp_send_button",
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("success_modal_close_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.popup_close),
                                style = MaterialTheme.typography.labelSmall,
                                color = GalaxyTextMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}
