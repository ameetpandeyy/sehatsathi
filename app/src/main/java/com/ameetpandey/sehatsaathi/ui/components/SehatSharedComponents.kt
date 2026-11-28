package com.ameetpandey.sehatsaathi.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.BilingualText
import com.ameetpandey.sehatsaathi.model.ConfirmedFactChip
import com.ameetpandey.sehatsaathi.model.VoiceStatus
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme

@Composable
fun BilingualBlock(
    text: BilingualText,
    modifier: Modifier = Modifier,
    primaryStyle: TextStyle = MaterialTheme.typography.headlineSmall,
    helperStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    primaryColor: Color = MaterialTheme.colorScheme.onSurface,
    helperColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Column(modifier = modifier) {
        Text(
            text = text.devanagari,
            style = primaryStyle,
            color = primaryColor
        )
        if (text.romanized.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text.romanized,
                style = helperStyle,
                color = helperColor
            )
        }
    }
}

@Composable
fun VoiceStatusPill(
    status: VoiceStatus,
    language: AppLanguage,
    isVoiceBlocked: Boolean,
    micInputLevel: Float = 0f,
    modifier: Modifier = Modifier
) {
    val clinical = SehatTheme.clinical
    val infiniteTransition = rememberInfiniteTransition(label = "voice_status_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val (containerColor, contentColor, icon, labelText) = when {
        status == VoiceStatus.LISTENING -> Quad(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary,
            Icons.Filled.Mic,
            SehatScriptCatalog.t(
                language,
                BilingualText("सुन रहा हूँ… बोलिए", "Listening… speak now"),
                BilingualText("ऐकत आहे… बोला", "Listening… speak now")
            )
        )
        status == VoiceStatus.SPEAKING -> Quad(
            clinical.accentContainer,
            clinical.accent,
            Icons.Filled.GraphicEq,
            SehatScriptCatalog.t(
                language,
                BilingualText("बोल रहा हूँ (माइक रुका है)", "Speaking (mic paused)"),
                BilingualText("बोलत आहे (माईक थांबला आहे)", "Speaking (mic paused)")
            )
        )
        isVoiceBlocked -> Quad(
            clinical.cautionContainer,
            clinical.caution,
            Icons.Filled.Info,
            SehatScriptCatalog.t(
                language,
                BilingualText("टैप और टाइप मोड सक्रिय", "Tap & text mode active"),
                BilingualText("टॅप आणि टाइप मोड सुरू", "Tap & text mode active")
            )
        )
        else -> Quad(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Outlined.HourglassTop,
            SehatScriptCatalog.t(
                language,
                BilingualText("आपके जवाब का इंतज़ार है", "Waiting for your reply"),
                BilingualText("तुमच्या उत्तराची वाट पाहत आहे", "Waiting for your reply")
            )
        )
    }

    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .scale(if (status == VoiceStatus.LISTENING || status == VoiceStatus.SPEAKING) pulse else 1f)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = "${labelText.devanagari} • ${labelText.romanized}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor
            )
            if (status == VoiceStatus.LISTENING) {
                MiniVoiceWave(
                    inputLevel = micInputLevel,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
fun ConfirmedFactsStrip(
    chips: List<ConfirmedFactChip>,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = chips.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        val clinical = SehatTheme.clinical
        Row(
            modifier = modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chips.forEach { chip ->
                val bg = if (chip.isWarning) clinical.cautionContainer else clinical.safeContainer
                val fg = if (chip.isWarning) clinical.caution else clinical.safe
                val border = if (chip.isWarning) clinical.cautionBorder else clinical.safeBorder

                Surface(
                    color = bg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (chip.isWarning) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = chip.label.devanagari,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = fg
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusRecoveryBanner(
    message: BilingualText?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        message?.let { msg ->
            val clinical = SehatTheme.clinical
            Surface(
                modifier = modifier.fillMaxWidth(),
                color = clinical.cautionContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, clinical.cautionBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = clinical.caution,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    BilingualBlock(
                        text = msg,
                        primaryStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                        helperStyle = MaterialTheme.typography.bodySmall,
                        primaryColor = clinical.caution,
                        helperColor = clinical.caution.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
