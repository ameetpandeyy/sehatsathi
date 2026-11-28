package com.ameetpandey.sehatsaathi.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.R
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/**
 * Subtle dual-layered organic sine wave that responds smoothly to live SpeechRecognizer
 * microphone RMS levels (0f..1f) while the user is speaking.
 */
@Composable
fun MicrophoneWaveBar(
    inputLevel: Float,
    isListening: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = SehatTheme.clinical.accent
    val description = stringResource(R.string.cd_mic_wave_active)

    val targetAmplitude = if (isListening) {
        (0.16f + inputLevel.coerceIn(0f, 1f) * 0.84f)
    } else {
        0f
    }

    val smoothedAmplitude by animateFloatAsState(
        targetValue = targetAmplitude,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "mic_wave_amplitude"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "mic_wave_phase")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "primary_phase"
    )
    val secondaryPhase by infiniteTransition.animateFloat(
        initialValue = (2.0 * PI).toFloat(),
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "secondary_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .semantics { contentDescription = description }
            .testTag("mic_input_wave")
    ) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        val centerY = height / 2f
        val maxDisplacement = height * 0.40f
        val samples = 72

        // Soft ambient center baseline
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    primaryColor.copy(alpha = 0.16f),
                    accentColor.copy(alpha = 0.18f),
                    primaryColor.copy(alpha = 0.16f),
                    Color.Transparent
                )
            ),
            start = Offset(0f, centerY),
            end = Offset(width, centerY),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Back harmonic wave (warm terracotta tint)
        val backPath = Path()
        for (i in 0..samples) {
            val t = i.toFloat() / samples.toFloat()
            val x = t * width
            val envelope = sin(PI * t).toFloat().pow(1.6f)
            val wave = sin(t * 2.0 * PI * 2.2 + secondaryPhase).toFloat()
            val y = centerY + wave * envelope * maxDisplacement * smoothedAmplitude * 0.68f
            if (i == 0) backPath.moveTo(x, y) else backPath.lineTo(x, y)
        }
        drawPath(
            path = backPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.05f),
                    accentColor.copy(alpha = 0.42f),
                    accentColor.copy(alpha = 0.05f)
                )
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Foreground primary wave (deep clinical teal)
        val frontPath = Path()
        for (i in 0..samples) {
            val t = i.toFloat() / samples.toFloat()
            val x = t * width
            val envelope = sin(PI * t).toFloat().pow(1.45f)
            val wave = sin(t * 2.0 * PI * 1.85 + phase).toFloat()
            val y = centerY + wave * envelope * maxDisplacement * smoothedAmplitude
            if (i == 0) frontPath.moveTo(x, y) else frontPath.lineTo(x, y)
        }
        drawPath(
            path = frontPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.08f),
                    primaryColor.copy(alpha = 0.80f),
                    primaryColor.copy(alpha = 0.08f)
                )
            ),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Compact 5-bar subtle voice wave indicator rendered inside VoiceStatusPill while actively listening.
 */
@Composable
fun MiniVoiceWave(
    inputLevel: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val smoothedLevel by animateFloatAsState(
        targetValue = inputLevel.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mini_wave_level"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "mini_wave_drift")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mini_wave_phase"
    )

    Canvas(
        modifier = modifier
            .width(24.dp)
            .height(14.dp)
            .testTag("mini_voice_wave")
    ) {
        val barCount = 5
        val barWidth = size.width / (barCount * 1.85f)
        val gap = (size.width - barWidth * barCount) / (barCount - 1)
        val weights = floatArrayOf(0.55f, 0.85f, 1.0f, 0.85f, 0.55f)

        for (i in 0 until barCount) {
            val ripple = (0.5f + 0.5f * sin(drift + i * 1.05f)).toFloat()
            val levelFactor = (0.24f + smoothedLevel * 0.76f)
            val fraction = (0.22f + weights[i] * levelFactor * (0.45f + 0.55f * ripple)).coerceIn(0.20f, 1f)
            val barHeight = size.height * fraction
            val left = i * (barWidth + gap)
            val top = (size.height - barHeight) / 2f

            drawRoundRect(
                color = color.copy(alpha = 0.78f),
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
