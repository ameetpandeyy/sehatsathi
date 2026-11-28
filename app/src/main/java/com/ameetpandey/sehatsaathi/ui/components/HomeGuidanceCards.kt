package com.ameetpandey.sehatsaathi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme

/**
 * Compact 3-step visual overview helping first-time caregivers instantly understand
 * how Sehat Saathi guides them from voice symptoms to safe hospital care.
 */
@Composable
fun HowItWorksStepsCard(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val clinical = SehatTheme.clinical

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, clinical.subtleDivider),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_how_it_works_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (language == AppLanguage.HINDI) "कैसे काम करता है • How It Works" else "हे कसे काम करते • How It Works",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "2 मिनट" else "२ मिनिटे",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStepTile(
                    step = "1",
                    icon = Icons.Filled.Mic,
                    accent = MaterialTheme.colorScheme.primary,
                    title = if (language == AppLanguage.HINDI) "बोलें" else "बोला",
                    subtitle = "Speak fever",
                    modifier = Modifier.weight(1f)
                )
                MiniStepTile(
                    step = "2",
                    icon = Icons.Filled.Shield,
                    accent = clinical.accent,
                    title = if (language == AppLanguage.HINDI) "3 सवाल" else "३ प्रश्न",
                    subtitle = "Safety check",
                    modifier = Modifier.weight(1f)
                )
                MiniStepTile(
                    step = "3",
                    icon = Icons.Filled.LocalHospital,
                    accent = clinical.safe,
                    title = if (language == AppLanguage.HINDI) "अस्पताल" else "रुग्णालय",
                    subtitle = "Care / 108",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniStepTile(
    step: String,
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = "$step. $title",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Calm, high-contrast 108 emergency awareness callout on the Home screen.
 */
@Composable
fun EmergencyRedFlagBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val clinical = SehatTheme.clinical

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = clinical.urgentContainer,
        border = BorderStroke(1.2.dp, clinical.urgentBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_emergency_108_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(clinical.urgent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Emergency,
                    contentDescription = null,
                    tint = clinical.urgent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (language == AppLanguage.HINDI) {
                        "गंभीर लक्षण हों तो सीधे 108 पर कॉल करें"
                    } else {
                        "गंभीर लक्षणे असल्यास थेट १०८ वर कॉल करा"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = clinical.urgent
                )
                Text(
                    text = if (language == AppLanguage.HINDI) {
                        "साँस लेने में तकलीफ़, बेहोशी, दौरे या सीने में तेज़ दर्द होने पर तुरंत आपातकालीन अस्पताल जाएँ।"
                    } else {
                        "श्वास घेण्यास त्रास, बेशुद्धी, झटके किंवा छातीत तीव्र दुखणे असल्यास त्वरित आपत्कालीन रुग्णालयात जा."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = clinical.urgent.copy(alpha = 0.9f)
                )
            }
        }
    }
}
