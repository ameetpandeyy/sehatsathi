package com.ameetpandey.sehatsaathi.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.R
import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.ConversationMessage
import com.ameetpandey.sehatsaathi.model.ConversationSpeaker
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.ui.components.BilingualBlock
import com.ameetpandey.sehatsaathi.ui.components.EmergencyRedFlagBanner
import com.ameetpandey.sehatsaathi.ui.components.HowItWorksStepsCard
import com.ameetpandey.sehatsaathi.ui.components.NearestHospitalCard
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeScreen(
    state: SehatSaathiUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onStartSpeaking: () -> Unit,
    onStartTapFallback: () -> Unit,
    onStartWithStarter: (String) -> Unit,
    onDetectLocation: () -> Unit,
    onSpeakNearestHospital: () -> Unit,
    onOpen3DCareMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical

    val infiniteTransition = rememberInfiniteTransition(label = "central_mic_breath")
    val auraScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_scale"
    )

    val quickStarters = if (lang == AppLanguage.HINDI) {
        listOf(
            "माँ को कल रात से बुखार है" to "kal raat se maa ko fever hai",
            "पिताजी को 2 दिन से बुखार है" to "pitaji ko do din se bukhar hai",
            "मुझे आज से बुखार है" to "mujhe aaj se bukhar hai"
        )
    } else {
        listOf(
            "आईला कालपासून ताप आहे" to "aai la kalpasun fever aahe",
            "बाबांना २ दिवसांपासून ताप आहे" to "babanna don divsanpasun taap aahe",
            "मला आजपासून ताप आहे" to "mala aajpasun taap aahe"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (state.privacyClearedNotice) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = clinical.safeContainer,
                border = BorderStroke(1.dp, clinical.safeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = clinical.safe,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (lang == AppLanguage.HINDI) {
                            "पिछला सत्र साफ़ कर दिया गया है • Previous session cleared"
                        } else {
                            "मागील सत्र साफ केले आहे • Previous session cleared"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = clinical.safe
                    )
                }
            }
        }

        // 1. Focal Hero Card: Clear Promise + Start Speaking Orb + 1-Tap Starters (Above the fold!)
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Compact Editorial Banner Strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 5.4f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_caregiver_1795856498670),
                        contentDescription = stringResource(R.string.cd_hero_illustration),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.10f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.52f)
                                    )
                                )
                            )
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.94f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "वयस्क बुखार जाँच • Adult Fever Guide"
                            } else {
                                "प्रौढ ताप तपासणी • Adult Fever Guide"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Core Voice Action & Language Switcher
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    clinical.accentContainer.copy(alpha = 0.42f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Quick Bilingual Language Selector Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LanguageChoiceCard(
                            language = AppLanguage.HINDI,
                            subtitle = "हिन्दी • Hinglish",
                            selected = state.language == AppLanguage.HINDI,
                            tag = "lang_hindi_card",
                            onClick = { onSelectLanguage(AppLanguage.HINDI) },
                            modifier = Modifier.weight(1f)
                        )
                        LanguageChoiceCard(
                            language = AppLanguage.MARATHI,
                            subtitle = "मराठी • Marathish",
                            selected = state.language == AppLanguage.MARATHI,
                            tag = "lang_marathi_card",
                            onClick = { onSelectLanguage(AppLanguage.MARATHI) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Prominent Central 'Start speaking' Voice Orb
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(152.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(144.dp)
                                .scale(auraScale)
                                .clip(CircleShape)
                                .background(clinical.accent.copy(alpha = 0.13f))
                        )
                        Box(
                            modifier = Modifier
                                .size(126.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 8.dp,
                            border = BorderStroke(3.dp, clinical.accent.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onStartSpeaking)
                                .testTag("start_speaking_button")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = stringResource(R.string.cd_mic_start),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Start speaking",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.HINDI) "सेहत साथी से खुलकर बात करें" else "सेहत साथीशी मोकळेपणाने बोला",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "माइक दबाएँ या नीचे एक बात चुनें — लाइव बातचीत अपने आप चलेगी"
                            } else {
                                "माईक दाबा किंवा खालील एक विषय निवडा — लाइव्ह संवाद लगेच सुरू होईल"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    // 1-Tap Quick Fever Starters (teaches what to say + launches flow immediately)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickStarters.forEachIndexed { idx, (label, utterance) ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onStartWithStarter(utterance) }
                                    .testTag("home_starter_chip_$idx")
                            ) {
                                Text(
                                    text = "“$label”",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onStartTapFallback,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_fallback_button"),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.2.dp, clinical.accent.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TouchApp,
                            contentDescription = null,
                            tint = clinical.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "चरण-दर-चरण टैप जाँच • Guided Step Check"
                            } else {
                                "टप्प्याटप्प्याने टॅप तपासणी • Guided Step Check"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = clinical.accent
                        )
                    }
                }
            }
        }

        // 2. Crystal-Clear 3-Step Visual Care Guide
        HowItWorksStepsCard(language = lang)

        // 3. Nearest Public Health Facility via Play Services Location
        NearestHospitalCard(
            state = state,
            onDetectLocation = onDetectLocation,
            onSpeakNearestHospital = onSpeakNearestHospital,
            onOpen3DCareMap = onOpen3DCareMap
        )

        // 5. Urgent 108 Awareness Banner
        EmergencyRedFlagBanner(language = lang)

        // 6. Recent Conversation History (shown cleanly when active)
        if (state.conversationHistory.isNotEmpty()) {
            RecentConversationCard(
                language = lang,
                messages = state.conversationHistory
            )
        }

        // 7. Compact Clinical Guidance & Privacy Footer
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, clinical.subtleDivider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BilingualBlock(
                        text = SehatScriptCatalog.clinicalGuidanceDisclaimer(lang),
                        primaryStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        helperStyle = MaterialTheme.typography.labelSmall,
                        primaryColor = MaterialTheme.colorScheme.onSurface,
                        helperColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Privacy: Audio and transcripts stay in memory only and clear when your session ends.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun RecentConversationCard(
    language: AppLanguage,
    messages: List<ConversationMessage>,
    modifier: Modifier = Modifier
) {
    val clinical = SehatTheme.clinical

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, clinical.subtleDivider),
        modifier = modifier
            .fillMaxWidth()
            .testTag("conversation_history_panel")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Forum,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (language == AppLanguage.HINDI) "हाल की बातचीत • Recent Session" else "अलीकडील संभाषण • Recent Session",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "${messages.size} turns",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = clinical.subtleDivider.copy(alpha = 0.65f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                messages.takeLast(6).forEach { msg ->
                    val isAssistant = msg.speaker == ConversationSpeaker.ASSISTANT
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isAssistant) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            clinical.accentContainer.copy(alpha = 0.7f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = if (isAssistant) "Sehat Saathi" else "You (${msg.stepLabel ?: "Caregiver"})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isAssistant) MaterialTheme.colorScheme.primary else clinical.accent
                            )
                            BilingualBlock(
                                text = msg.text,
                                primaryStyle = MaterialTheme.typography.bodyMedium,
                                helperStyle = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageChoiceCard(
    language: AppLanguage,
    subtitle: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = language.devanagariName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected language",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
