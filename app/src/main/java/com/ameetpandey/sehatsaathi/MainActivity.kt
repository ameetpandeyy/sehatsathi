package com.ameetpandey.sehatsaathi

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ameetpandey.sehatsaathi.ai.configureAppCheck
import com.ameetpandey.sehatsaathi.model.SessionStage
import com.ameetpandey.sehatsaathi.model.SplashPhase
import com.ameetpandey.sehatsaathi.ui.components.ConfirmedFactsStrip
import com.ameetpandey.sehatsaathi.ui.components.SehatTopBar
import com.ameetpandey.sehatsaathi.ui.components.VoiceControlDock
import com.ameetpandey.sehatsaathi.ui.screens.CaptureConcernStage
import com.ameetpandey.sehatsaathi.ui.screens.CaptureLocationStage
import com.ameetpandey.sehatsaathi.ui.screens.ConfirmConcernStage
import com.ameetpandey.sehatsaathi.ui.screens.ConfirmLocationStage
import com.ameetpandey.sehatsaathi.ui.screens.InteractiveCompanionScreen
import com.ameetpandey.sehatsaathi.ui.screens.NearbyCareMapScreen
import com.ameetpandey.sehatsaathi.ui.screens.OutcomeSummaryScreen
import com.ameetpandey.sehatsaathi.ui.screens.SessionCompleteScreen
import com.ameetpandey.sehatsaathi.ui.screens.SplashFlowHost
import com.ameetpandey.sehatsaathi.ui.screens.TeachBackScreen
import com.ameetpandey.sehatsaathi.ui.screens.TriageQuestionStage
import com.ameetpandey.sehatsaathi.ui.screens.WelcomeScreen
import com.ameetpandey.sehatsaathi.ui.theme.SehatSaathiTheme
import com.ameetpandey.sehatsaathi.viewmodel.SehatSaathiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            SehatSaathiTheme {
                SehatSaathiApp()
            }
        }
    }
}

@Composable
fun SehatSaathiApp() {
    val context = LocalContext.current
    val factory = remember(context) { SehatSaathiViewModel.factory(context) }
    val viewModel: SehatSaathiViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onMicPermissionResult(granted)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onLocationPermissionResult(granted)
    }

    LaunchedEffect(context, viewModel) {
        val hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.updateMicPermissionStatus(hasMicPermission)

        val hasLocationPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.updateLocationPermissionStatus(hasLocationPermission)
    }

    LaunchedEffect(viewModel) {
        viewModel.permissionRequestEvents.collect {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.locationPermissionRequestEvents.collect {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val showSplash = state.splashPhase != SplashPhase.COMPLETED

    BackHandler(enabled = !showSplash && state.stage !is SessionStage.Welcome) {
        viewModel.navigateBack()
    }

    AnimatedContent(
        targetState = showSplash,
        transitionSpec = {
            fadeIn(animationSpec = spring(stiffness = 380f)) togetherWith
                fadeOut(animationSpec = spring(stiffness = 380f))
        },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        label = "splash_to_app_transition"
    ) { isSplashActive ->
        if (isSplashActive) {
            SplashFlowHost(
                state = state,
                onBrandSplashDone = { viewModel.advanceToIntroSplash() },
                onSelectLanguage = { viewModel.selectLanguage(it, speakGreeting = false) },
                onPreviewVoice = { viewModel.previewIndianVoice() },
                onCompleteSplash = { viewModel.completeSplash() }
            )
        } else {
            val showVoiceDock = state.stage !is SessionStage.Welcome &&
                state.stage !is SessionStage.SessionComplete &&
                state.stage !is SessionStage.NearbyCareMap &&
                state.stage !is SessionStage.LiveCompanion
            val confirmedChips = remember(state.language, state.concernFacts, state.triageAnswers, state.matchedFacility) {
                viewModel.confirmedFactsList(state)
            }

            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 640.dp)) {
                    SehatTopBar(
                        state = state,
                        onNavigateBack = { viewModel.navigateBack() },
                        onSelectLanguage = { viewModel.selectLanguage(it) },
                        onResetSession = { viewModel.resetSessionAndClearPrivacy() }
                    )
                    if (state.stage !is SessionStage.Welcome &&
                        state.stage !is SessionStage.NearbyCareMap &&
                        state.stage !is SessionStage.LiveCompanion
                    ) {
                        ConfirmedFactsStrip(chips = confirmedChips)
                    }
                }
            }
        },
        bottomBar = {
            if (showVoiceDock) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    VoiceControlDock(
                        state = state,
                        onMicClick = { viewModel.onMicButtonClicked() },
                        onRepeatClick = { viewModel.onRepeatClicked() },
                        onToggleSlowClick = { viewModel.onToggleSlowPlayback() },
                        onToggleFallbackClick = { viewModel.onToggleManualFallback() },
                        onTextDraftChanged = { viewModel.onTextInputChanged(it) },
                        onSubmitText = { viewModel.onSubmitTextInput() },
                        modifier = Modifier.widthIn(max = 640.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = state.stage,
                transitionSpec = {
                    fadeIn(animationSpec = spring(stiffness = 450f)) togetherWith
                        fadeOut(animationSpec = spring(stiffness = 450f))
                },
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                label = "sehat_stage_transition"
            ) { stage ->
                when (stage) {
                    is SessionStage.Welcome -> WelcomeScreen(
                        state = state,
                        onSelectLanguage = { viewModel.selectLanguage(it) },
                        onStartSpeaking = { viewModel.startInteractiveCompanion() },
                        onStartTapFallback = { viewModel.startSession(preferTapFallback = true) },
                        onStartWithStarter = { viewModel.startInteractiveCompanion(initialUtterance = it) },
                        onDetectLocation = { viewModel.requestDetectNearestHospital() },
                        onSpeakNearestHospital = { viewModel.speakNearestHospitalDetails() },
                        onOpen3DCareMap = { viewModel.openNearbyCareMap() }
                    )

                    is SessionStage.CaptureConcern -> CaptureConcernStage(
                        state = state,
                        onQuickUtterance = { viewModel.submitQuickConcern(it) }
                    )

                    is SessionStage.ConfirmConcern -> ConfirmConcernStage(
                        state = state,
                        onConfirmYes = { viewModel.confirmConcernAndProceed() },
                        onOpenCorrection = { viewModel.openConcernCorrection() },
                        onUpdateRelation = { viewModel.updateConcernRelation(it) },
                        onUpdateDuration = { viewModel.updateConcernDuration(it) },
                        onApplyCorrection = { viewModel.applyConcernCorrection() }
                    )

                    is SessionStage.TriageQuestion -> TriageQuestionStage(
                        state = state,
                        questionIndex = stage.questionIndex,
                        onAnswer = { viewModel.submitTriageAnswer(it) }
                    )

                    is SessionStage.CaptureLocation -> CaptureLocationStage(
                        state = state,
                        onSelectQuickLocation = { viewModel.selectQuickLocation(it) },
                        onDetectLocation = { viewModel.requestDetectNearestHospital() },
                        onSelectNearestFacility = { viewModel.selectNearestFacilityForConsultation() }
                    )

                    is SessionStage.ConfirmLocation -> ConfirmLocationStage(
                        state = state,
                        onConfirmLocation = { viewModel.confirmLocationAndLookup() },
                        onRetryLocation = { viewModel.retryLocationInput() }
                    )

                    is SessionStage.OutcomeSummary -> OutcomeSummaryScreen(
                        state = state,
                        onRepeatSummary = { viewModel.onRepeatClicked() },
                        onToggleSlow = { viewModel.onToggleSlowPlayback() },
                        onOpen3DCareMap = { viewModel.openNearbyCareMap() },
                        onProceedTeachBack = { viewModel.proceedToTeachBack() }
                    )

                    is SessionStage.TeachBack -> TeachBackScreen(
                        state = state,
                        onTapTeachBackOption = { viewModel.submitTeachBackTapOption(it) },
                        onFinishSession = { viewModel.finishSession() }
                    )

                    is SessionStage.SessionComplete -> SessionCompleteScreen(
                        state = state,
                        onStartNewSession = { viewModel.resetSessionAndClearPrivacy() }
                    )

                    is SessionStage.NearbyCareMap -> NearbyCareMapScreen(
                        state = state,
                        hasGoogleMapsKey = viewModel.hasGoogleMapsKey,
                        onDetectLocation = { viewModel.requestDetectNearestHospital() },
                        onSelectCategory = { viewModel.selectCareCategoryFilter(it) },
                        onSelectSector = { viewModel.selectCareSectorFilter(it) },
                        onSelectPlace = { viewModel.selectMapPlace(it) },
                        onToggle3D = { viewModel.toggle3DMapMode() },
                        onToggleSatellite = { viewModel.toggleSatelliteMapLayer() },
                        onSpeakPlace = { viewModel.speakCarePlaceDetails(it) }
                    )

                    is SessionStage.LiveCompanion -> InteractiveCompanionScreen(
                        state = state,
                        onOrbOrMicClick = { viewModel.onMicButtonClicked() },
                        onToggleHandsFree = { viewModel.toggleHandsFreeVoiceMode() },
                        onToggleSlow = { viewModel.onToggleSlowPlayback() },
                        onQuickReplyTap = { viewModel.sendCompanionMessage(it, fromVoice = false) },
                        onTextDraftChanged = { viewModel.onTextInputChanged(it) },
                        onSubmitText = { viewModel.onSubmitTextInput() },
                        onReplayMessage = { viewModel.speakReply(it) },
                        onRetryError = { viewModel.retryLastCompanionMessage() },
                        onOpen3DCareMap = { category -> viewModel.openNearbyCareMap(category) }
                    )
                }
            }
        }
    }
        }
    }
}
