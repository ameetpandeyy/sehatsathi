package com.ameetpandey.sehatsaathi.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.R
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.CarePlaceCategory
import com.ameetpandey.sehatsaathi.model.CompanionMood
import com.ameetpandey.sehatsaathi.model.CompanionUrgency
import com.ameetpandey.sehatsaathi.model.ConversationMessage
import com.ameetpandey.sehatsaathi.model.ConversationSpeaker
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.model.VoiceStatus
import com.ameetpandey.sehatsaathi.ui.components.BilingualBlock
import com.ameetpandey.sehatsaathi.ui.components.MicrophoneWaveBar
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme

@Composable
fun InteractiveCompanionScreen(
    state: SehatSaathiUiState,
    onOrbOrMicClick: () -> Unit,
    onToggleHandsFree: () -> Unit,
    onToggleSlow: () -> Unit,
    onQuickReplyTap: (String) -> Unit,
    onTextDraftChanged: (String) -> Unit,
    onSubmitText: () -> Unit,
    onReplayMessage: (String) -> Unit,
    onRetryError: () -> Unit,
    onOpen3DCareMap: (CarePlaceCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val isSpeaking = state.voiceStatus == VoiceStatus.SPEAKING
    val isListening = state.voiceStatus == VoiceStatus.LISTENING
    val isThinking = state.isCompanionThinking

    LaunchedEffect(state.conversationHistory.size, isThinking, state.companionErrorMessage) {
        val targetIndex = (state.conversationHistory.size + (if (isThinking) 1 else 0) + (if (state.companionErrorMessage != null) 1 else 0))
            .coerceAtLeast(1) - 1
        if (targetIndex >= 0) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // 1. Living Companion Presence Header (Animated Aura + Hands-Free + Slow + 3D Map)
        CompanionPresenceHeader(
            state = state,
            isSpeaking = isSpeaking,
            isListening = isListening,
            isThinking = isThinking,
            onOrbClick = onOrbOrMicClick,
            onToggleHandsFree = onToggleHandsFree,
            onToggleSlow = onToggleSlow,
            onOpen3DCareMap = { onOpen3DCareMap(CarePlaceCategory.ALL) }
        )

        // 2. Live Emergency 108 Strip when urgent red-flag is detected
        AnimatedVisibility(
            visible = state.companionUrgency == CompanionUrgency.EMERGENCY_108,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = clinical.urgentContainer,
                border = BorderStroke(1.5.dp, clinical.urgentBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Emergency,
                            contentDescription = null,
                            tint = clinical.urgent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "तुरंत 108 कॉल करें या 24x7 अस्पताल जाएँ"
                            } else {
                                "लगेच १०८ वर कॉल करा किंवा २४x७ रुग्णालयात जा"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = clinical.urgent
                        )
                    }
                    Button(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108")))
                            } catch (_: Exception) {
                                // Dialer unavailable
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = clinical.urgent,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("companion_call_108_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = stringResource(R.string.cd_call_emergency),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("108", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // 3. Conversational Message Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.conversationHistory, key = { it.id }) { msg ->
                CompanionMessageBubble(
                    message = msg,
                    language = lang,
                    onReplay = { onReplayMessage(msg.text.spoken) },
                    onOpen3DMap = { cat -> onOpen3DCareMap(cat) }
                )
            }

            if (isThinking) {
                item(key = "thinking_bubble") {
                    ThinkingCompanionBubble(language = lang)
                }
            }

            if (state.companionErrorMessage != null) {
                item(key = "error_bubble") {
                    CompanionErrorCard(
                        language = lang,
                        errorMessage = state.companionErrorMessage,
                        onRetry = onRetryError
                    )
                }
            }
        }

        // 4. Context-Aware Quick Reply Pills
        if (state.companionQuickReplies.isNotEmpty() && !isThinking) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.companionQuickReplies.forEachIndexed { idx, chipText ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onQuickReplyTap(chipText) }
                            .testTag("companion_quick_reply_$idx")
                    ) {
                        Text(
                            text = chipText,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // 5. Fluid Voice + Typing Bottom Bar
        InteractiveInputBar(
            state = state,
            isListening = isListening,
            isSpeaking = isSpeaking,
            onMicClick = onOrbOrMicClick,
            onTextDraftChanged = onTextDraftChanged,
            onSubmitText = onSubmitText
        )
    }
}

@Composable
private fun CompanionPresenceHeader(
    state: SehatSaathiUiState,
    isSpeaking: Boolean,
    isListening: Boolean,
    isThinking: Boolean,
    onOrbClick: () -> Unit,
    onToggleHandsFree: () -> Unit,
    onToggleSlow: () -> Unit,
    onOpen3DCareMap: () -> Unit
) {
    val lang = state.language
    val clinical = SehatTheme.clinical

    val orbPrimary = when {
        state.companionMood == CompanionMood.URGENT -> clinical.urgent
        isListening -> clinical.accent
        else -> MaterialTheme.colorScheme.primary
    }

    val infinite = rememberInfiniteTransition(label = "companion_orb_motion")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isSpeaking || isThinking) 750 else 1700,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )
    val rippleExpand by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_ripple"
    )
    val smoothMicLevel by animateFloatAsState(
        targetValue = if (isListening) state.micInputLevel.coerceIn(0f, 1f) else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "header_mic_level"
    )

    val statusTitle = when {
        isListening -> if (lang == AppLanguage.HINDI) "सुन रही हूँ… बोलिए" else "ऐकत आहे… बोला"
        isThinking -> if (lang == AppLanguage.HINDI) "आपकी बात समझ रही हूँ…" else "तुमचे बोलणे समजत आहे…"
        isSpeaking -> if (lang == AppLanguage.HINDI) "बोल रही हैं • टोकने के लिए टैप करें" else "बोलत आहे • थांबवण्यासाठी टॅप करा"
        else -> if (lang == AppLanguage.HINDI) "बात करने के लिए टैप करें" else "बोलण्यासाठी टॅप करा"
    }

    Surface(
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, clinical.subtleDivider.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            orbPrimary.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Interactive Living Presence Orb
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOrbClick)
                        .testTag("companion_presence_orb")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = this.center
                        val baseRadius = size.minDimension * 0.34f
                        if (isSpeaking || isListening) {
                            drawCircle(
                                color = orbPrimary.copy(alpha = (1f - rippleExpand) * 0.32f),
                                radius = baseRadius + rippleExpand * (size.minDimension * 0.16f),
                                center = center,
                                style = Stroke(width = 3f)
                            )
                        }
                        val auraRadius = baseRadius * (pulse + smoothMicLevel * 0.20f)
                        drawCircle(
                            color = orbPrimary.copy(alpha = 0.18f),
                            radius = auraRadius,
                            center = center
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = orbPrimary,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(46.dp)
                            .scale(if (isListening) 1f + smoothMicLevel * 0.10f else 1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when {
                                    isListening -> Icons.Filled.Mic
                                    isSpeaking -> Icons.Filled.GraphicEq
                                    else -> Icons.Filled.Mic
                                },
                                contentDescription = stringResource(R.string.cd_companion_orb),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = orbPrimary
                    )
                    Text(
                        text = if (state.isHandsFreeVoiceMode) {
                            if (lang == AppLanguage.HINDI) {
                                "हैंड्स-फ़्री चालू • जवाब के बाद खुद सुनेगा"
                            } else {
                                "हँड्स-फ्री सुरू • उत्तरानंतर स्वतः ऐकेल"
                            }
                        } else {
                            if (lang == AppLanguage.HINDI) {
                                "बोलने के लिए माइक बटन दबाएँ"
                            } else {
                                "बोलण्यासाठी माईक बटण दाबा"
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live mic wave + streaming partial speech when actively listening
            AnimatedVisibility(
                visible = isListening,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MicrophoneWaveBar(
                        inputLevel = state.micInputLevel,
                        isListening = true
                    )
                    if (state.partialTranscript.isNotBlank()) {
                        Text(
                            text = "“${state.partialTranscript}…”",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Compact Utility Pills: Hands-Free | Slow 0.75x | 3D Care Map
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeaderCompactChip(
                    icon = Icons.Filled.HeadsetMic,
                    label = if (state.isHandsFreeVoiceMode) {
                        if (lang == AppLanguage.HINDI) "ऑटो-सुनें ON" else "ऑटो-ऐका ON"
                    } else {
                        if (lang == AppLanguage.HINDI) "ऑटो-सुनें OFF" else "ऑटो-ऐका OFF"
                    },
                    active = state.isHandsFreeVoiceMode,
                    activeColor = MaterialTheme.colorScheme.primary,
                    contentDescription = stringResource(R.string.cd_hands_free_toggle),
                    tag = "hands_free_toggle",
                    onClick = onToggleHandsFree
                )

                HeaderCompactChip(
                    icon = Icons.Filled.SlowMotionVideo,
                    label = if (state.isSlowPlayback) "0.75x ON" else if (lang == AppLanguage.HINDI) "धीरे सुनें" else "हळू ऐका",
                    active = state.isSlowPlayback,
                    activeColor = MaterialTheme.colorScheme.primary,
                    contentDescription = stringResource(R.string.cd_slow_toggle),
                    tag = "companion_slow_toggle",
                    onClick = onToggleSlow
                )

                HeaderCompactChip(
                    icon = Icons.Filled.Map,
                    label = if (lang == AppLanguage.HINDI) "3D केयर मैप" else "3D केअर मॅप",
                    active = true,
                    activeColor = clinical.accent,
                    contentDescription = stringResource(R.string.cd_map_3d_toggle),
                    tag = "companion_open_map_pill",
                    onClick = onOpen3DCareMap
                )
            }
        }
    }
}

@Composable
private fun HeaderCompactChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    contentDescription: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (active) activeColor.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (active) activeColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompanionMessageBubble(
    message: ConversationMessage,
    language: AppLanguage,
    onReplay: () -> Unit,
    onOpen3DMap: (CarePlaceCategory) -> Unit
) {
    val clinical = SehatTheme.clinical
    val isAssistant = message.speaker == ConversationSpeaker.ASSISTANT

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAssistant) Arrangement.Start else Arrangement.End
    ) {
        if (isAssistant) {
            val bubbleBorder = when (message.urgency) {
                CompanionUrgency.EMERGENCY_108 -> clinical.urgentBorder
                CompanionUrgency.SEE_DOCTOR_TODAY -> clinical.cautionBorder
                CompanionUrgency.ROUTINE -> clinical.subtleDivider
            }
            val bubbleBg = when (message.urgency) {
                CompanionUrgency.EMERGENCY_108 -> clinical.urgentContainer.copy(alpha = 0.72f)
                else -> MaterialTheme.colorScheme.surface
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = 6.dp,
                    topEnd = 22.dp,
                    bottomStart = 22.dp,
                    bottomEnd = 22.dp
                ),
                color = bubbleBg,
                border = BorderStroke(1.2.dp, bubbleBorder),
                shadowElevation = 1.dp,
                modifier = Modifier.widthIn(max = 330.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == AppLanguage.HINDI) "सेहत साथी" else "सेहत साथी",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (message.urgency == CompanionUrgency.EMERGENCY_108) {
                                clinical.urgent
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                        IconButton(
                            onClick = onReplay,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("replay_msg_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.cd_repeat_audio),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    BilingualBlock(
                        text = message.text,
                        primaryStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        helperStyle = MaterialTheme.typography.bodySmall
                    )

                    message.suggestCareMapCategory?.let { category ->
                        OutlinedButton(
                            onClick = { onOpen3DMap(category) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, clinical.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("inline_open_map_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = null,
                                tint = clinical.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            val catLabel = if (language == AppLanguage.HINDI) {
                                category.devanagariHindi
                            } else {
                                category.devanagariMarathi
                            }
                            Text(
                                text = if (language == AppLanguage.HINDI) {
                                    "3D मैप पर नज़दीकी $catLabel देखें"
                                } else {
                                    "3D मॅपवर जवळचे $catLabel पहा"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = clinical.accent
                            )
                        }
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 22.dp,
                    topEnd = 6.dp,
                    bottomStart = 22.dp,
                    bottomEnd = 22.dp
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.widthIn(max = 290.dp)
            ) {
                Text(
                    text = message.text.devanagari,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                )
            }
        }
    }
}

@Composable
private fun ThinkingCompanionBubble(language: AppLanguage) {
    val infinite = rememberInfiniteTransition(label = "thinking_dots")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Restart
        ),
        label = "dots_phase"
    )
    Surface(
        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(3) { idx ->
                    val active = phase.toInt() % 3 == idx
                    Box(
                        modifier = Modifier
                            .size(if (active) 9.dp else 7.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = if (active) 1f else 0.35f)
                            )
                    )
                }
            }
            Text(
                text = if (language == AppLanguage.HINDI) "सेहत साथी सोच रही हैं…" else "सेहत साथी विचार करत आहे…",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CompanionErrorCard(
    language: AppLanguage,
    errorMessage: String,
    onRetry: () -> Unit
) {
    val clinical = SehatTheme.clinical
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = clinical.cautionContainer,
        border = BorderStroke(1.2.dp, clinical.cautionBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = clinical.caution,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (language == AppLanguage.HINDI) {
                        "जवाब लाने में दिक्कत आई"
                    } else {
                        "उत्तर मिळवण्यात अडचण आली"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = clinical.caution
                )
            }
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("companion_retry_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, clinical.caution)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = clinical.caution, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.HINDI) "फिर कोशिश करें • Retry" else "पुन्हा प्रयत्न करा • Retry",
                    color = clinical.caution,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun InteractiveInputBar(
    state: SehatSaathiUiState,
    isListening: Boolean,
    isSpeaking: Boolean,
    onMicClick: () -> Unit,
    onTextDraftChanged: (String) -> Unit,
    onSubmitText: () -> Unit
) {
    val lang = state.language
    val clinical = SehatTheme.clinical
    val hasDraft = state.textInputDraft.isNotBlank()

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, clinical.subtleDivider.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = state.textInputDraft,
                onValueChange = onTextDraftChanged,
                modifier = Modifier
                    .weight(1f)
                    .testTag("companion_text_input"),
                placeholder = {
                    Text(
                        text = if (lang == AppLanguage.HINDI) {
                            "बोलें या यहाँ लिखें…"
                        } else {
                            "बोला किंवा येथे लिहा…"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (hasDraft) onSubmitText() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                )
            )

            Surface(
                shape = CircleShape,
                color = when {
                    hasDraft -> MaterialTheme.colorScheme.primary
                    isListening -> clinical.accent
                    else -> MaterialTheme.colorScheme.primary
                },
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .clickable(onClick = if (hasDraft) onSubmitText else onMicClick)
                    .testTag(if (hasDraft) "companion_send_button" else "companion_mic_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when {
                            hasDraft -> Icons.AutoMirrored.Filled.Send
                            isListening -> Icons.Filled.Stop
                            isSpeaking -> Icons.Filled.Mic
                            else -> Icons.Filled.Mic
                        },
                        contentDescription = stringResource(
                            if (isListening) R.string.cd_mic_stop else R.string.cd_mic_start
                        ),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
