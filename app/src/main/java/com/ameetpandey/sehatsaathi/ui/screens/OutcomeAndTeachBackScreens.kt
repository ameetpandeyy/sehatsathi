package com.ameetpandey.sehatsaathi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.BilingualText
import com.ameetpandey.sehatsaathi.model.CareOutcome
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.ui.components.BilingualBlock
import com.ameetpandey.sehatsaathi.ui.components.StatusRecoveryBanner
import com.ameetpandey.sehatsaathi.ui.components.VoiceStatusPill
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme

@Composable
fun OutcomeSummaryScreen(
    state: SehatSaathiUiState,
    onRepeatSummary: () -> Unit,
    onToggleSlow: () -> Unit,
    onOpen3DCareMap: () -> Unit,
    onProceedTeachBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outcome = state.outcome ?: return
    val lang = state.language
    val clinical = SehatTheme.clinical

    val (bannerBg, bannerFg, bannerBorder, bannerIcon) = when (outcome) {
        is CareOutcome.RoutineFacility -> OutcomeStyle(
            bg = MaterialTheme.colorScheme.primaryContainer,
            fg = MaterialTheme.colorScheme.primary,
            border = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            icon = Icons.Filled.LocalHospital
        )
        is CareOutcome.UrgentEscalation -> OutcomeStyle(
            bg = clinical.urgentContainer,
            fg = clinical.urgent,
            border = clinical.urgentBorder,
            icon = Icons.Filled.Emergency
        )
        is CareOutcome.UnclearSafetyEscalation -> OutcomeStyle(
            bg = clinical.cautionContainer,
            fg = clinical.caution,
            border = clinical.cautionBorder,
            icon = Icons.Filled.Warning
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VoiceStatusPill(
            status = state.voiceStatus,
            language = lang,
            isVoiceBlocked = state.isVoiceBlocked,
            micInputLevel = state.micInputLevel
        )

        // Hero Outcome Banner (FR-05 Large-Text Summary)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = bannerBg,
            border = BorderStroke(1.6.dp, bannerBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = bannerIcon,
                        contentDescription = null,
                        tint = bannerFg,
                        modifier = Modifier.size(30.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = bannerFg
                    ) {
                        Text(
                            text = outcome.badge.devanagari,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                BilingualBlock(
                    text = outcome.title,
                    primaryStyle = MaterialTheme.typography.headlineMedium,
                    helperStyle = MaterialTheme.typography.bodyLarge,
                    primaryColor = bannerFg,
                    helperColor = bannerFg.copy(alpha = 0.85f)
                )

                // Prominent Inline Audio Playback Controls (Repeat + Slow 0.75x)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRepeatSummary,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("outcome_repeat_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, bannerFg)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = bannerFg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.HINDI) "फिर से सुनें" else "पुन्हा ऐका",
                            style = MaterialTheme.typography.labelLarge,
                            color = bannerFg
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleSlow,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("outcome_slow_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, bannerFg),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (state.isSlowPlayback) bannerFg.copy(alpha = 0.14f) else Color.Transparent
                        )
                    ) {
                        Icon(
                            Icons.Filled.SlowMotionVideo,
                            contentDescription = null,
                            tint = bannerFg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isSlowPlayback) "0.75x ON" else if (lang == AppLanguage.HINDI) "धीरे सुनें" else "हळू ऐका",
                            style = MaterialTheme.typography.labelLarge,
                            color = bannerFg
                        )
                    }
                }
            }
        }

        // Clinical Escalation Explanation (for Urgent or Unclear)
        if (outcome is CareOutcome.UrgentEscalation) {
            EscalationReasonCard(
                label = if (lang == AppLanguage.HINDI) "क्यों तुरंत कदम ज़रूरी है:" else "तातडीची गरज का आहे:",
                reason = outcome.emergencyNote,
                accentColor = clinical.urgent
            )
        } else if (outcome is CareOutcome.UnclearSafetyEscalation) {
            EscalationReasonCard(
                label = if (lang == AppLanguage.HINDI) "अस्पष्ट उत्तर सुरक्षा नियम:" else "अस्पष्ट उत्तर सुरक्षा नियम:",
                reason = outcome.unresolvedReason,
                accentColor = clinical.caution
            )
        }

        // Large-Text What / When / Where Structured Directives
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, clinical.subtleDivider),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ActionDetailRow(
                    icon = Icons.Filled.MedicalServices,
                    heading = if (lang == AppLanguage.HINDI) "क्या करें • WHAT TO DO" else "काय करावे • WHAT TO DO",
                    content = outcome.whatToDo,
                    accent = bannerFg
                )
                HorizontalDivider(color = clinical.subtleDivider.copy(alpha = 0.6f))
                ActionDetailRow(
                    icon = Icons.Filled.AccessTime,
                    heading = if (lang == AppLanguage.HINDI) "कब करें • WHEN" else "कधी करावे • WHEN",
                    content = outcome.whenToAct,
                    accent = bannerFg
                )
                HorizontalDivider(color = clinical.subtleDivider.copy(alpha = 0.6f))
                ActionDetailRow(
                    icon = Icons.Filled.LocationOn,
                    heading = if (lang == AppLanguage.HINDI) "कहाँ जाएँ • WHERE" else "कुठे जावे • WHERE",
                    content = outcome.whereToGo,
                    accent = bannerFg
                )
            }
        }

        // Health Facility Hours & Registration Steps
        if (outcome is CareOutcome.RoutineFacility) {
            val facility = outcome.facility
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == AppLanguage.HINDI) "पंजीकरण और समय • Hours & Registration" else "नोंदणी व वेळ • Hours & Registration",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = facility.careLevelBadge.devanagari,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    BilingualBlock(
                        text = facility.emergencyHours,
                        primaryStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        helperStyle = MaterialTheme.typography.bodySmall,
                        primaryColor = clinical.safe
                    )

                    HorizontalDivider(color = clinical.subtleDivider.copy(alpha = 0.5f))

                    facility.registrationSteps.forEach { step ->
                        BilingualBlock(
                            text = step,
                            primaryStyle = MaterialTheme.typography.bodyLarge,
                            helperStyle = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Secondary CTA -> Explore 3D Map for all Govt & Private Hospitals, Clinics & Labs
        OutlinedButton(
            onClick = onOpen3DCareMap,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("outcome_open_3d_map_button"),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.4.dp, clinical.accent.copy(alpha = 0.75f))
        ) {
            Icon(
                imageVector = Icons.Filled.Map,
                contentDescription = null,
                tint = clinical.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (lang == AppLanguage.HINDI) {
                    "3D मैप पर अस्पताल, क्लिनिक व लैब देखें • 3D Map"
                } else {
                    "3D मॅपवर रुग्णालय, क्लिनिक व लॅब पहा • 3D Map"
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = clinical.accent
            )
        }

        // Primary CTA -> FR-06 Teach-Back Check Understanding
        Button(
            onClick = onProceedTeachBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("proceed_teach_back_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = if (lang == AppLanguage.HINDI) {
                    "समझ की जाँच करें • Check Understanding"
                } else {
                    "समजून घेतले का तपासा • Check Understanding"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }

        // Clinical Guidance Reminder
        Text(
            text = SehatScriptCatalog.clinicalGuidanceDisclaimer(lang).romanized,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
fun TeachBackScreen(
    state: SehatSaathiUiState,
    onTapTeachBackOption: (Boolean) -> Unit,
    onFinishSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outcome = state.outcome ?: return
    val lang = state.language
    val clinical = SehatTheme.clinical
    val tb = state.teachBackState

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VoiceStatusPill(
            status = state.voiceStatus,
            language = lang,
            isVoiceBlocked = state.isVoiceBlocked,
            micInputLevel = state.micInputLevel
        )

        StatusRecoveryBanner(message = state.statusBannerMessage)

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, clinical.subtleDivider),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (lang == AppLanguage.HINDI) "अंतिम चरण • अपने शब्दों में दोहराएँ" else "शेवटचा टप्पा • तुमच्या शब्दांत सांगा",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                BilingualBlock(
                    text = outcome.simpleTeachBackQuestion,
                    primaryStyle = MaterialTheme.typography.headlineSmall,
                    helperStyle = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Evaluation Checklist & Targeted Simplification (FR-06)
        if (tb.isEvaluated) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (tb.allUnderstood) clinical.safeContainer else clinical.cautionContainer,
                border = BorderStroke(
                    1.4.dp,
                    if (tb.allUnderstood) clinical.safeBorder else clinical.cautionBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (tb.allUnderstood) {
                            if (lang == AppLanguage.HINDI) "बहुत बढ़िया! सभी ज़रूरी बातें स्पष्ट हैं।" else "खूप छान! सर्व महत्त्वाच्या गोष्टी स्पष्ट आहेत."
                        } else {
                            if (lang == AppLanguage.HINDI) "एक ज़रूरी बात छूट गई — सरल भाषा में फिर सुनें:" else "एक महत्त्वाची गोष्ट राहिली — सोप्या भाषेत पुन्हा ऐका:"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (tb.allUnderstood) clinical.safe else clinical.caution
                    )

                    tb.items.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (item.matched) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (item.matched) clinical.safe else clinical.caution,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = item.label.devanagari,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    tb.missedReminder?.let { reminder ->
                        HorizontalDivider(color = clinical.cautionBorder)
                        BilingualBlock(
                            text = reminder,
                            primaryStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            helperStyle = MaterialTheme.typography.bodySmall,
                            primaryColor = clinical.caution,
                            helperColor = clinical.caution.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Tap-Response Fallback Cards (FR-06 fallback mode)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (lang == AppLanguage.HINDI) {
                    "बोलकर बताएँ, या टैप करके पुष्टि करें • Tap response in fallback mode:"
                } else {
                    "बोलून सांगा, किंवा टॅप करून खात्री करा • Tap response in fallback mode:"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val completeOptionText = when (outcome) {
                is CareOutcome.RoutineFacility -> SehatScriptCatalog.t(
                    lang,
                    BilingualText(
                        "मैं अगले OPD समय में ${outcome.facility.name.devanagari} जाकर डॉक्टर से जाँच करवाऊँगा।",
                        "I will visit ${outcome.facility.name.romanized} during the next OPD hours for a doctor check."
                    ),
                    BilingualText(
                        "मी पुढच्या ओपीडी वेळेत ${outcome.facility.name.devanagari} येथे जाऊन डॉक्टरांना दाखवेन.",
                        "I will visit ${outcome.facility.name.romanized} during the next OPD hours for a doctor check."
                    )
                )
                is CareOutcome.UrgentEscalation -> SehatScriptCatalog.t(
                    lang,
                    BilingualText(
                        "मैं अभी तुरंत 24x7 आपातकालीन अस्पताल ले जाऊँगा या 108 पर कॉल करूँगा।",
                        "I will go right now to the 24x7 emergency hospital or call 108 ambulance."
                    ),
                    BilingualText(
                        "मी आत्ताच लगेच २४x७ तातडीच्या रुग्णालयात नेईन किंवा १०८ वर कॉल करेन.",
                        "I will go right now to the 24x7 emergency hospital or call 108 ambulance."
                    )
                )
                is CareOutcome.UnclearSafetyEscalation -> SehatScriptCatalog.t(
                    lang,
                    BilingualText(
                        "मैं आज ही डॉक्टर / स्वास्थ्य केंद्र में दिखाऊँगा, और हालत बिगड़ी तो 108 पर कॉल करूँगा।",
                        "I will get checked by a doctor today, and call 108 immediately if symptoms worsen."
                    ),
                    BilingualText(
                        "मी आजच डॉक्टर / आरोग्य केंद्रात दाखवेन, आणि त्रास वाढल्यास १०८ वर कॉल करेन.",
                        "I will get checked by a doctor today, and call 108 immediately if symptoms worsen."
                    )
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onTapTeachBackOption(true) }
                    .testTag("teach_back_tap_complete")
            ) {
                BilingualBlock(
                    text = completeOptionText,
                    primaryStyle = MaterialTheme.typography.titleMedium,
                    helperStyle = MaterialTheme.typography.bodySmall,
                    primaryColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, clinical.subtleDivider),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onTapTeachBackOption(false) }
                    .testTag("teach_back_tap_incomplete")
            ) {
                BilingualBlock(
                    text = SehatScriptCatalog.t(
                        lang,
                        BilingualText("अभी सिर्फ़ घर पर पानी दूँगा, बाद में देखूँगा।", "I will just give water at home and wait for now."),
                        BilingualText("सध्या फक्त घरी पाणी देईन, नंतर पाहू.", "I will just give water at home and wait for now.")
                    ),
                    primaryStyle = MaterialTheme.typography.bodyMedium,
                    helperStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        if (tb.isEvaluated && tb.allUnderstood) {
            Button(
                onClick = onFinishSession,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("finish_session_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = clinical.safe)
            ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLanguage.HINDI) "सत्र पूरा करें • Finish Session" else "सत्र पूर्ण करा • Finish Session",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun SessionCompleteScreen(
    state: SehatSaathiUiState,
    onStartNewSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = clinical.safeContainer,
            border = BorderStroke(1.5.dp, clinical.safeBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = clinical.safe,
                    modifier = Modifier.size(56.dp)
                )
                BilingualBlock(
                    text = SehatScriptCatalog.t(
                        lang,
                        BilingualText(
                            "धन्यवाद! अब आपको अगला कदम, समय और स्थान स्पष्ट है।",
                            "Dhanyavaad! You have confirmed what to do next, when, and where."
                        ),
                        BilingualText(
                            "धन्यवाद! आता तुम्हाला पुढचे पाऊल, वेळ आणि ठिकाण स्पष्ट आहे.",
                            "Dhanyavaad! You have confirmed what to do next, when, and where."
                        )
                    ),
                    primaryStyle = MaterialTheme.typography.headlineSmall,
                    helperStyle = MaterialTheme.typography.bodyMedium,
                    primaryColor = clinical.safe
                )
            }
        }

        state.outcome?.let { outcome ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, clinical.subtleDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = outcome.title.devanagari,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    BilingualBlock(
                        text = outcome.whenToAct,
                        primaryStyle = MaterialTheme.typography.bodyMedium,
                        helperStyle = MaterialTheme.typography.bodySmall
                    )
                    BilingualBlock(
                        text = outcome.whereToGo,
                        primaryStyle = MaterialTheme.typography.bodyMedium,
                        helperStyle = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (lang == AppLanguage.HINDI) {
                        "गोपनीयता: नया सत्र शुरू करने पर इस बातचीत का कोई ऑडियो या टेक्स्ट सेव नहीं रहेगा।"
                    } else {
                        "गोपनीयता: नवीन सत्र सुरू केल्यावर या संभाषणाचा कोणताही ऑडिओ किंवा मजकूर जतन राहणार नाही."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = onStartNewSession,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .testTag("start_new_session_button"),
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (lang == AppLanguage.HINDI) {
                    "नया सत्र शुरू करें और डेटा मिटाएँ • Start Fresh"
                } else {
                    "नवीन सत्र सुरू करा व डेटा पुसा • Start Fresh"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun EscalationReasonCard(
    label: String,
    reason: BilingualText,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
            BilingualBlock(
                text = reason,
                primaryStyle = MaterialTheme.typography.bodyLarge,
                helperStyle = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ActionDetailRow(
    icon: ImageVector,
    heading: String,
    content: BilingualText,
    accent: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(22.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            BilingualBlock(
                text = content,
                primaryStyle = MaterialTheme.typography.titleMedium,
                helperStyle = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private data class OutcomeStyle(
    val bg: Color,
    val fg: Color,
    val border: Color,
    val icon: ImageVector
)
