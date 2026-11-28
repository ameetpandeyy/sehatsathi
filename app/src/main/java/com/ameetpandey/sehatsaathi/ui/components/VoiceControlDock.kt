package com.ameetpandey.sehatsaathi.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.R
import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.BilingualText
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.model.SessionStage
import com.ameetpandey.sehatsaathi.model.VoiceStatus
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme

@Composable
fun VoiceControlDock(
    state: SehatSaathiUiState,
    onMicClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onToggleSlowClick: () -> Unit,
    onToggleFallbackClick: () -> Unit,
    onTextDraftChanged: (String) -> Unit,
    onSubmitText: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clinical = SehatTheme.clinical
    val lang = state.language
    val isListening = state.voiceStatus == VoiceStatus.LISTENING
    val showTextInputStage = state.stage is SessionStage.CaptureConcern ||
        state.stage is SessionStage.CaptureLocation ||
        state.stage is SessionStage.TeachBack ||
        state.stage is SessionStage.ConfirmConcern ||
        state.stage is SessionStage.ConfirmLocation

    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )
    val smoothMicLevel by animateFloatAsState(
        targetValue = if (isListening) state.micInputLevel.coerceIn(0f, 1f) else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "dock_mic_level"
    )
    val reactiveRingScale = ringScale + (smoothMicLevel * 0.22f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        border = BorderStroke(1.dp, clinical.subtleDivider.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Subtle microphone-reactive wave animation while actively listening
            AnimatedVisibility(
                visible = isListening,
                enter = fadeIn(tween(180)) + expandVertically(),
                exit = fadeOut(tween(160)) + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        MicrophoneWaveBar(
                            inputLevel = state.micInputLevel,
                            isListening = isListening
                        )
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "सुन रहा हूँ… बोलिए • Actively listening"
                            } else {
                                "ऐकत आहे… बोला • Actively listening"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Live partial transcript when listening
            AnimatedVisibility(
                visible = state.partialTranscript.isNotBlank(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "“${state.partialTranscript}…”",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // Text fallback input (surfaces automatically after 2 failed attempts, mic denied, or manual toggle)
            AnimatedVisibility(
                visible = showTextInputStage && state.shouldShowFallbackControls,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val placeholderText = when (state.stage) {
                    is SessionStage.CaptureConcern -> SehatScriptCatalog.t(
                        lang,
                        BilingualText("लिखें जैसे: कल रात से माँ को बुखार है", "Type e.g.: kal raat se maa ko fever hai"),
                        BilingualText("लिहा उदा.: आईला कालपासून ताप आहे", "Type e.g.: aai la kalpasun fever aahe")
                    )
                    is SessionStage.CaptureLocation -> SehatScriptCatalog.t(
                        lang,
                        BilingualText("गाँव या 6 अंकों का पिन कोड लिखें (413102)", "Village or 6-digit PIN (e.g., 413102)"),
                        BilingualText("गाव किंवा ६ अंकी पिन कोड लिहा (413102)", "Village or 6-digit PIN (e.g., 413102)")
                    )
                    else -> SehatScriptCatalog.t(
                        lang,
                        BilingualText("अपना जवाब यहाँ लिखें…", "Type your reply here…"),
                        BilingualText("तुमचे उत्तर येथे लिहा…", "Type your reply here…")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.textInputDraft,
                        onValueChange = onTextDraftChanged,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fallback_text_input"),
                        placeholder = {
                            Text(
                                text = placeholderText.romanized,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSubmitText() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        )
                    )
                    FilledIconButton(
                        onClick = onSubmitText,
                        enabled = state.textInputDraft.isNotBlank(),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("fallback_text_submit"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send typed reply"
                        )
                    }
                }
            }

            // Core controls row: Repeat | Slow 0.75x | Primary Mic FAB | Type Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Repeat & Slow Audio Controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockUtilityPill(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        label = if (lang == AppLanguage.HINDI) "फिर सुनें" else "पुन्हा ऐका",
                        subLabel = "Repeat",
                        active = false,
                        contentDescription = stringResource(R.string.cd_repeat_audio),
                        tag = "repeat_audio_button",
                        onClick = onRepeatClick
                    )
                    DockUtilityPill(
                        icon = Icons.Filled.SlowMotionVideo,
                        label = if (state.isSlowPlayback) "0.75x" else if (lang == AppLanguage.HINDI) "धीरे" else "हळू",
                        subLabel = if (state.isSlowPlayback) "Slow ON" else "Slow",
                        active = state.isSlowPlayback,
                        contentDescription = stringResource(R.string.cd_slow_toggle),
                        tag = "slow_playback_toggle",
                        onClick = onToggleSlowClick
                    )
                }

                // Prominent Central Mic Action Button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(68.dp)
                ) {
                    if (isListening) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .scale(reactiveRingScale)
                                .clip(CircleShape)
                                .background(
                                    clinical.accent.copy(alpha = 0.16f + smoothMicLevel * 0.18f)
                                )
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = when {
                            isListening -> clinical.accent
                            state.isVoiceBlocked -> MaterialTheme.colorScheme.surfaceVariant
                            else -> MaterialTheme.colorScheme.primary
                        },
                        shadowElevation = if (state.isVoiceBlocked) 0.dp else 4.dp,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onMicClick)
                            .testTag("mic_action_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when {
                                    isListening -> Icons.Filled.Stop
                                    state.isVoiceBlocked -> Icons.Filled.MicOff
                                    else -> Icons.Filled.Mic
                                },
                                contentDescription = stringResource(
                                    if (isListening) R.string.cd_mic_stop else R.string.cd_mic_start
                                ),
                                tint = if (state.isVoiceBlocked) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onPrimary
                                },
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Manual Keyboard / Tap Fallback Toggle
                if (showTextInputStage) {
                    DockUtilityPill(
                        icon = Icons.Filled.Keyboard,
                        label = if (lang == AppLanguage.HINDI) "लिखें" else "लिहा",
                        subLabel = "Type",
                        active = state.shouldShowFallbackControls,
                        contentDescription = "Toggle text keyboard fallback",
                        tag = "toggle_keyboard_fallback",
                        onClick = onToggleFallbackClick
                    )
                } else {
                    Spacer(modifier = Modifier.width(68.dp))
                }
            }
        }
    }
}

@Composable
private fun DockUtilityPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subLabel: String,
    active: Boolean,
    contentDescription: String,
    tag: String,
    onClick: () -> Unit
) {
    val bg = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
