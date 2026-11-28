package com.ameetpandey.sehatsaathi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.BilingualText
import com.ameetpandey.sehatsaathi.model.FeverDuration
import com.ameetpandey.sehatsaathi.model.PatientRelation
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.model.TriageAnswer
import com.ameetpandey.sehatsaathi.ui.components.BilingualBlock
import com.ameetpandey.sehatsaathi.ui.components.NearestHospitalCard
import com.ameetpandey.sehatsaathi.ui.components.StatusRecoveryBanner
import com.ameetpandey.sehatsaathi.ui.components.VoiceStatusPill
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaptureConcernStage(
    state: SehatSaathiUiState,
    onQuickUtterance: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (lang == AppLanguage.HINDI) "चरण 1 • अपनी बात बताएँ" else "टप्पा १ • त्रास सांगा",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                BilingualBlock(
                    text = SehatScriptCatalog.captureConcernPrompt(lang),
                    primaryStyle = MaterialTheme.typography.headlineMedium,
                    helperStyle = MaterialTheme.typography.bodyMedium
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "आप ऐसे बोल सकते हैं (मिली-जुली भाषा भी चलेगी):"
                            } else {
                                "तुम्ही असे बोलू शकता (मिश्र भाषाही चालेल):"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val examples = if (lang == AppLanguage.HINDI) {
                            listOf(
                                "“kal raat se maa ko fever hai”",
                                "“मेरे पिताजी को दो दिन से बुखार है”",
                                "“mujhe aaj subah se bukhar hai”"
                            )
                        } else {
                            listOf(
                                "“aai la kalpasun fever aahe”",
                                "“माझ्या वडिलांना दोन दिवसांपासून ताप आहे”",
                                "“mala aaj sakalpasun taap aahe”"
                            )
                        }
                        examples.forEach { sample ->
                            Text(
                                text = "• $sample",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Quick tap examples when fallback is open or user prefers tapping
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (lang == AppLanguage.HINDI) {
                    "या जल्दी चुनने के लिए टैप करें • Quick tap options:"
                } else {
                    "किंवा पटकन निवडण्यासाठी टॅप करा • Quick tap options:"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val quickOptions = if (lang == AppLanguage.HINDI) {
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
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickOptions.forEachIndexed { idx, (label, raw) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onQuickUtterance(raw) }
                            .testTag("quick_concern_chip_$idx")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfirmConcernStage(
    state: SehatSaathiUiState,
    onConfirmYes: () -> Unit,
    onOpenCorrection: () -> Unit,
    onUpdateRelation: (PatientRelation) -> Unit,
    onUpdateDuration: (FeverDuration) -> Unit,
    onApplyCorrection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical
    val readback = SehatScriptCatalog.concernReadback(lang, state.concernFacts)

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

        // What I Heard Quote Card
        if (state.concernFacts.rawTranscript.isNotBlank()) {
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
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (lang == AppLanguage.HINDI) "मैंने यह सुना • What I heard:" else "मी हे ऐकले • What I heard:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "“${state.concernFacts.rawTranscript}”",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Spoken Readback Confirmation Card (FR-02)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (lang == AppLanguage.HINDI) "पुष्टि करें • Please Confirm" else "खात्री करा • Please Confirm",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                BilingualBlock(
                    text = readback,
                    primaryStyle = MaterialTheme.typography.headlineMedium,
                    helperStyle = MaterialTheme.typography.bodyLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onConfirmYes,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("confirm_concern_yes_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (lang == AppLanguage.HINDI) "हाँ, सही है" else "हो, बरोबर",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Yes, right",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenCorrection,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("confirm_concern_fix_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, clinical.accent)
                    ) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = null,
                            tint = clinical.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (lang == AppLanguage.HINDI) "बदलें" else "बदला",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = clinical.accent
                            )
                            Text(
                                text = "Correct",
                                style = MaterialTheme.typography.labelSmall,
                                color = clinical.accent
                            )
                        }
                    }
                }
            }
        }

        // Inline Correction Editor
        AnimatedVisibility(visible = state.isEditingConcern) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, clinical.accent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.HINDI) "किसे बुखार है? • Who has fever?" else "कोणाला ताप आहे? • Who has fever?",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PatientRelation.entries.forEach { rel ->
                            val selected = state.concernFacts.relation == rel
                            val label = SehatScriptCatalog.relationLabel(lang, rel)
                            SelectableChoiceChip(
                                label = label.devanagari,
                                selected = selected,
                                tag = "edit_relation_${rel.name.lowercase()}",
                                onClick = { onUpdateRelation(rel) }
                            )
                        }
                    }

                    Text(
                        text = if (lang == AppLanguage.HINDI) "कब से बुखार है? • Since when?" else "कधीपासून ताप आहे? • Since when?",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            FeverDuration.TODAY,
                            FeverDuration.SINCE_LAST_NIGHT,
                            FeverDuration.TWO_DAYS,
                            FeverDuration.THREE_OR_MORE_DAYS
                        ).forEach { dur ->
                            val selected = state.concernFacts.duration == dur
                            val label = SehatScriptCatalog.durationLabel(lang, dur)
                            SelectableChoiceChip(
                                label = label.devanagari,
                                selected = selected,
                                tag = "edit_duration_${dur.name.lowercase()}",
                                onClick = { onUpdateDuration(dur) }
                            )
                        }
                    }

                    Button(
                        onClick = onApplyCorrection,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("apply_concern_correction_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.HINDI) "सुधार लागू करें • Update Readback" else "बदल जतन करा • Update Readback",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TriageQuestionStage(
    state: SehatSaathiUiState,
    questionIndex: Int,
    onAnswer: (TriageAnswer) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical
    val questions = SehatScriptCatalog.triageQuestions(lang)
    val qSpec = questions.getOrNull(questionIndex) ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            VoiceStatusPill(
                status = state.voiceStatus,
                language = lang,
                isVoiceBlocked = state.isVoiceBlocked,
                micInputLevel = state.micInputLevel
            )
            Text(
                text = "${qSpec.stepNumber} / ${qSpec.totalSteps}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        LinearProgressIndicator(
            progress = { qSpec.stepNumber.toFloat() / qSpec.totalSteps.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        StatusRecoveryBanner(message = state.statusBannerMessage)

        // Single Focused Safety Question Card (FR-03)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, clinical.subtleDivider),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BilingualBlock(
                    text = qSpec.title,
                    primaryStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    helperStyle = MaterialTheme.typography.labelSmall,
                    primaryColor = MaterialTheme.colorScheme.primary,
                    helperColor = MaterialTheme.colorScheme.onSurfaceVariant
                )

                BilingualBlock(
                    text = qSpec.prompt,
                    primaryStyle = MaterialTheme.typography.headlineMedium,
                    helperStyle = MaterialTheme.typography.bodyLarge
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BilingualBlock(
                        text = qSpec.examples,
                        primaryStyle = MaterialTheme.typography.bodyMedium,
                        helperStyle = MaterialTheme.typography.bodySmall,
                        primaryColor = MaterialTheme.colorScheme.onSurface,
                        helperColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Large Accessible Yes / No / Not Sure Controls (Always tappable, highlighted in fallback mode)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.shouldShowFallbackControls) {
                Text(
                    text = if (lang == AppLanguage.HINDI) {
                        "नीचे एक विकल्प चुनें • Select one answer below:"
                    } else {
                        "खालील एक पर्याय निवडा • Select one answer below:"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = clinical.accent
                )
            }

            TriageAnswerCard(
                devanagari = if (lang == AppLanguage.HINDI) "हाँ, यह लक्षण है" else "हो, हे लक्षण आहे",
                romanized = "Yes — Trigger immediate medical guidance",
                icon = Icons.Filled.Warning,
                accentColor = clinical.urgent,
                containerColor = clinical.urgentContainer,
                borderColor = clinical.urgentBorder,
                tag = "triage_answer_yes",
                onClick = { onAnswer(TriageAnswer.YES) }
            )

            TriageAnswerCard(
                devanagari = if (lang == AppLanguage.HINDI) "नहीं, ऐसा नहीं है" else "नाही, असे काही नाही",
                romanized = "No — Continue check",
                icon = Icons.Filled.Check,
                accentColor = clinical.safe,
                containerColor = clinical.safeContainer,
                borderColor = clinical.safeBorder,
                tag = "triage_answer_no",
                onClick = { onAnswer(TriageAnswer.NO) }
            )

            TriageAnswerCard(
                devanagari = if (lang == AppLanguage.HINDI) "पता नहीं / पक्का नहीं" else "माहीत नाही / खात्री नाही",
                romanized = "Not sure — Escalates safely (never assumed No)",
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                accentColor = clinical.caution,
                containerColor = clinical.cautionContainer,
                borderColor = clinical.cautionBorder,
                tag = "triage_answer_unknown",
                onClick = { onAnswer(TriageAnswer.UNKNOWN) }
            )
        }
    }
}

@Composable
private fun TriageAnswerCard(
    devanagari: String,
    romanized: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.4.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = devanagari,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
                Text(
                    text = romanized,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaptureLocationStage(
    state: SehatSaathiUiState,
    onSelectQuickLocation: (String) -> Unit,
    onDetectLocation: () -> Unit,
    onSelectNearestFacility: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical
    val featuredIds = setOf(
        "hosp_sassoon_pune",
        "hosp_kem_mumbai",
        "hosp_safdarjung_delhi",
        "hosp_kgmu_lucknow",
        "hosp_gmch_nagpur",
        "hosp_sms_jaipur",
        "hosp_victoria_bengaluru",
        "hosp_gandhi_hyderabad",
        "phc_baramati",
        "phc_rampur"
    )
    val quickFacilities = SehatScriptCatalog.healthFacilities(lang).filter { it.id in featuredIds }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (lang == AppLanguage.HINDI) "नज़दीकी स्वास्थ्य केंद्र खोजें" else "जवळचे आरोग्य केंद्र शोधा",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                BilingualBlock(
                    text = SehatScriptCatalog.captureLocationPrompt(lang),
                    primaryStyle = MaterialTheme.typography.headlineSmall,
                    helperStyle = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Play Services Location Auto-Detect Card
        NearestHospitalCard(
            state = state,
            onDetectLocation = onDetectLocation,
            onSelectNearestFacility = onSelectNearestFacility
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (lang == AppLanguage.HINDI) {
                    "प्रमुख शहर / क्षेत्र / पिन कोड (टैप करें या कोई भी भारतीय शहर बोलें):"
                } else {
                    "प्रमुख शहरे / क्षेत्र / पिन कोड (टॅप करा किंवा कोणतेही भारतीय शहर बोला):"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickFacilities.forEach { facility ->
                    val label = "${facility.cityName.romanized} • ${facility.pinCode}"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectQuickLocation(facility.pinCode) }
                            .testTag("location_pin_${facility.pinCode}")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmLocationStage(
    state: SehatSaathiUiState,
    onConfirmLocation: () -> Unit,
    onRetryLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical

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
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (lang == AppLanguage.HINDI) "स्थान की पुष्टि करें • Confirm Location" else "ठिकाणाची खात्री करा • Confirm Location",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                BilingualBlock(
                    text = SehatScriptCatalog.locationReadback(lang, state.pendingLocationInput),
                    primaryStyle = MaterialTheme.typography.headlineMedium,
                    helperStyle = MaterialTheme.typography.bodyLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onConfirmLocation,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("confirm_location_yes_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.HINDI) "हाँ, खोजें" else "हो, शोधा",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = onRetryLocation,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("confirm_location_retry_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, clinical.accent)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = clinical.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lang == AppLanguage.HINDI) "दोबारा बताएँ" else "पुन्हा सांगा",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = clinical.accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableChoiceChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}
