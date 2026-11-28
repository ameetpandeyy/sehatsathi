package com.ameetpandey.sehatsaathi.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.R
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.model.SplashPhase
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme
import kotlinx.coroutines.delay

@Composable
fun SplashFlowHost(
    state: SehatSaathiUiState,
    onBrandSplashDone: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onPreviewVoice: () -> Unit,
    onCompleteSplash: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = state.splashPhase,
        transitionSpec = {
            fadeIn(tween(420)) togetherWith fadeOut(tween(320))
        },
        modifier = modifier.fillMaxSize(),
        label = "splash_phase_transition"
    ) { phase ->
        when (phase) {
            SplashPhase.BRAND_REVEAL -> BrandRevealSplashScreen(
                state = state,
                onFinishBrandReveal = onBrandSplashDone
            )
            SplashPhase.WELCOME_INTRO -> WelcomeIntroSplashScreen(
                state = state,
                onSelectLanguage = onSelectLanguage,
                onPreviewVoice = onPreviewVoice,
                onEnterHome = onCompleteSplash
            )
            SplashPhase.COMPLETED -> Unit
        }
    }
}

@Composable
private fun BrandRevealSplashScreen(
    state: SehatSaathiUiState,
    onFinishBrandReveal: () -> Unit
) {
    val clinical = SehatTheme.clinical
    var revealed by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessLow
        ),
        label = "brand_logo_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "brand_content_alpha"
    )

    val pulseTransition = rememberInfiniteTransition(label = "brand_halo_pulse")
    val haloScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "brand_halo_scale"
    )

    LaunchedEffect(Unit) {
        revealed = true
        delay(2000L)
        onFinishBrandReveal()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(onClick = onFinishBrandReveal)
            .testTag("brand_splash_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_splash_wellness_1795864930838),
            contentDescription = stringResource(R.string.cd_splash_art),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle warm gradient veil to guarantee high text legibility across all screen ratios
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
                            Color.Transparent,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top subtle country/bilingual trust pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, clinical.subtleDivider),
                modifier = Modifier.alpha(contentAlpha)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "हिन्दी • मराठी • भारतीय स्वास्थ्य साथी",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Center Brand Emblem + Typography
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(contentAlpha)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(144.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(136.dp)
                            .scale(haloScale)
                            .clip(CircleShape)
                            .background(clinical.accent.copy(alpha = 0.14f))
                    )
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 8.dp,
                        border = BorderStroke(3.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(98.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_sehat_saathi_icon_1795856497858),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "सेहत साथी",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "SEHAT SAATHI",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = clinical.accent,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "वयस्क बुखार देखभाल और सरकारी अस्पताल मार्गदर्शन\nVoice-First Indian Adult Fever Care Companion",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom Indian Voice Readiness Bar
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, clinical.subtleDivider),
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .alpha(contentAlpha)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (state.isIndianVoiceVerified) {
                                "भारतीय आवाज़ तैयार • ${state.activeVoiceModelLabel}"
                            } else {
                                "भारतीय आवाज़ मॉडल तैयार हो रहे हैं…"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeIntroSplashScreen(
    state: SehatSaathiUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onPreviewVoice: () -> Unit,
    onEnterHome: () -> Unit
) {
    val lang = state.language
    val clinical = SehatTheme.clinical
    var currentPage by rememberSaveable { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Brand badge + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_sehat_saathi_icon_1795856497858),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Sehat Saathi",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                TextButton(
                    onClick = onEnterHome,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("splash_skip_button")
                ) {
                    Text(
                        text = if (lang == AppLanguage.HINDI) "छोड़ें • Skip" else "वगळा • Skip",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Middle Interactive Splash Page Content
            AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    val forward = targetState >= initialState
                    (slideInHorizontally { if (forward) it / 3 else -it / 3 } + fadeIn(tween(240))) togetherWith
                        (slideOutHorizontally { if (forward) -it / 3 else it / 3 } + fadeOut(tween(180)))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "intro_splash_page"
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (page == 0) {
                        SplashVoiceAndLanguageSlide(
                            state = state,
                            onSelectLanguage = onSelectLanguage,
                            onPreviewVoice = onPreviewVoice
                        )
                    } else {
                        SplashHowItWorksSlide(language = lang)
                    }
                }
            }

            // Bottom Pagination Dots + Primary CTA
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(2) { idx ->
                        val active = idx == currentPage
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 26.dp else 8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else clinical.subtleDivider
                                )
                        )
                    }
                }

                Button(
                    onClick = {
                        if (currentPage == 0) currentPage = 1 else onEnterHome()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag(if (currentPage == 0) "splash_next_button" else "splash_enter_home_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (currentPage == 0) {
                            if (lang == AppLanguage.HINDI) "आगे बढ़ें • Next" else "पुढे जा • Next"
                        } else {
                            if (lang == AppLanguage.HINDI) "सेहत साथी शुरू करें • Get Started" else "सेहत साथी सुरू करा • Get Started"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SplashVoiceAndLanguageSlide(
    state: SehatSaathiUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onPreviewVoice: () -> Unit
) {
    val lang = state.language
    val clinical = SehatTheme.clinical

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.RecordVoiceOver,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = if (lang == AppLanguage.HINDI) {
                    "स्वाभाविक भारतीय आवाज़ में बोलें और सुनें"
                } else {
                    "नैसर्गिक भारतीय आवाजात बोला आणि ऐका"
                },
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (lang == AppLanguage.HINDI) {
                    "अपनी भाषा चुनें। सेहत साथी अपने-आप स्वाभाविक भारतीय आवाज़ में आपसे बात करेगा।"
                } else {
                    "तुमची भाषा निवडा. सेहत साथी आपोआप नैसर्गिक भारतीय आवाजात तुमच्याशी बोलेल."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // Language Selection
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (lang == AppLanguage.HINDI) "अपनी भाषा चुनें • Select Language" else "तुमची भाषा निवडा • Select Language",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppLanguage.entries.forEach { option ->
                val selected = state.language == option
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else clinical.subtleDivider
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectLanguage(option) }
                        .testTag("splash_lang_${option.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = option.devanagariName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = option.romanName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Automatic Indian Voice Readiness + Preview (no manual voice selection)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, clinical.subtleDivider),
        modifier = Modifier.fillMaxWidth()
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == AppLanguage.HINDI) "स्वाभाविक भारतीय आवाज़" else "नैसर्गिक भारतीय आवाज",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = state.activeVoiceModelLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = clinical.safe
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = clinical.safeContainer
                ) {
                    Text(
                        text = if (lang == AppLanguage.HINDI) "तैयार • Ready" else "तयार • Ready",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = clinical.safe,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = onPreviewVoice,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("splash_preview_voice_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.cd_preview_voice),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLanguage.HINDI) "आवाज़ सुनें • Preview Voice" else "आवाज ऐका • Preview Voice",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SplashHowItWorksSlide(language: AppLanguage) {
    val clinical = SehatTheme.clinical

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, clinical.subtleDivider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (language == AppLanguage.HINDI) {
                    "सेहत साथी 3 सरल कदमों में मदद करता है"
                } else {
                    "सेहत साथी ३ सोप्या टप्प्यांत मदत करतो"
                },
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Simple, calm guidance for adult fever care — no login, no jargon, and private on your phone.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SplashGuideStepRow(
                stepNumber = "1",
                icon = Icons.Filled.Mic,
                accent = MaterialTheme.colorScheme.primary,
                title = if (language == AppLanguage.HINDI) "लक्षण बोलें • Speak Symptoms" else "लक्षणे बोला • Speak Symptoms",
                detail = if (language == AppLanguage.HINDI) {
                    "हिन्दी, मराठी या मिली-जुली भाषा में बताएँ कि किसे और कब से बुखार है।"
                } else {
                    "हिंदी, मराठी किंवा मिश्र भाषेत कोणाला व कधीपासून ताप आहे ते सांगा."
                }
            )

            SplashGuideStepRow(
                stepNumber = "2",
                icon = Icons.Filled.Shield,
                accent = clinical.accent,
                title = if (language == AppLanguage.HINDI) "3 सुरक्षा सवाल • 3 Safety Checks" else "३ सुरक्षा प्रश्न • 3 Safety Checks",
                detail = if (language == AppLanguage.HINDI) {
                    "खतरे के संकेतों की जाँच ताकि ज़रूरी होने पर तुरंत 108 या इमरजेंसी की सलाह मिले।"
                } else {
                    "धोक्याच्या लक्षणांची तपासणी, जेणेकरून गरज असल्यास लगेच १०८ किंवा तातडीचा सल्ला मिळेल."
                }
            )

            SplashGuideStepRow(
                stepNumber = "3",
                icon = Icons.Filled.LocalHospital,
                accent = clinical.safe,
                title = if (language == AppLanguage.HINDI) "नज़दीकी सरकारी अस्पताल • Nearest Hospital" else "जवळचे सरकारी रुग्णालय • Nearest Hospital",
                detail = if (language == AppLanguage.HINDI) {
                    "अपने शहर के प्रमुख सरकारी अस्पताल, OPD समय और पंजीकरण की साफ जानकारी पाएँ।"
                } else {
                    "तुमच्या शहरातील प्रमुख सरकारी रुग्णालय, ओपीडी वेळ आणि नोंदणीची स्पष्ट माहिती मिळवा."
                }
            )
        }
    }
}

@Composable
private fun SplashGuideStepRow(
    stepNumber: String,
    icon: ImageVector,
    accent: Color,
    title: String,
    detail: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "$stepNumber. $title",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
