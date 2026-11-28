package com.ameetpandey.sehatsaathi.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ClinicalExtendedColors(
    val urgent: Color = UrgentCrimson,
    val urgentContainer: Color = UrgentRoseContainer,
    val urgentBorder: Color = UrgentBorder,
    val caution: Color = CautionOchre,
    val cautionContainer: Color = CautionAmberContainer,
    val cautionBorder: Color = CautionBorder,
    val safe: Color = SageGreen,
    val safeContainer: Color = SageContainer,
    val safeBorder: Color = SageBorder,
    val accent: Color = Terracotta,
    val accentContainer: Color = ApricotTint,
    val softSand: Color = SoftSand,
    val subtleDivider: Color = SubtleOutline
)

val LocalClinicalColors = staticCompositionLocalOf { ClinicalExtendedColors() }

private val SehatLightColorScheme = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = SoftMint,
    onPrimaryContainer = DeepTealDark,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = ApricotTint,
    onSecondaryContainer = TerracottaDark,
    tertiary = SageGreen,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = SageGreen,
    background = WarmCream,
    onBackground = CharcoalInk,
    surface = CrispIvory,
    onSurface = CharcoalInk,
    surfaceVariant = SoftSand,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = CrispIvory,
    surfaceContainerLow = WarmCream,
    surfaceContainer = SoftSand,
    surfaceContainerHigh = WarmSandVariant,
    outline = SubtleOutline,
    outlineVariant = WarmSandVariant,
    error = UrgentCrimson,
    onError = Color.White,
    errorContainer = UrgentRoseContainer,
    onErrorContainer = UrgentCrimson
)

val SehatShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SehatSaathiTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalClinicalColors provides ClinicalExtendedColors()
    ) {
        MaterialTheme(
            colorScheme = SehatLightColorScheme,
            typography = SehatTypography,
            shapes = SehatShapes,
            content = content
        )
    }
}

object SehatTheme {
    val clinical: ClinicalExtendedColors
        @Composable
        get() = LocalClinicalColors.current
}
