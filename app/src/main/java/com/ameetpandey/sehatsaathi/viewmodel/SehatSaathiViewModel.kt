package com.ameetpandey.sehatsaathi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ameetpandey.sehatsaathi.ai.FirebaseSehatCompanionAiService
import com.ameetpandey.sehatsaathi.ai.NoOpSehatCompanionAiService
import com.ameetpandey.sehatsaathi.ai.SehatCompanionAiProvider
import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.domain.BilingualNluParser
import com.ameetpandey.sehatsaathi.domain.ConfirmationIntent
import com.ameetpandey.sehatsaathi.domain.TriageDecisionEngine
import com.ameetpandey.sehatsaathi.domain.TriageStepDecision
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.BilingualText
import com.ameetpandey.sehatsaathi.model.CareOutcome
import com.ameetpandey.sehatsaathi.model.CarePlaceCategory
import com.ameetpandey.sehatsaathi.model.CareSectorFilter
import com.ameetpandey.sehatsaathi.model.CompanionMood
import com.ameetpandey.sehatsaathi.model.CompanionUrgency
import com.ameetpandey.sehatsaathi.model.ConcernFacts
import com.ameetpandey.sehatsaathi.model.ConfirmedFactChip
import com.ameetpandey.sehatsaathi.model.ConversationMessage
import com.ameetpandey.sehatsaathi.model.ConversationSpeaker
import com.ameetpandey.sehatsaathi.model.FeverDuration
import com.ameetpandey.sehatsaathi.model.IndianVoiceProfile
import com.ameetpandey.sehatsaathi.model.NearbyCarePlace
import com.ameetpandey.sehatsaathi.model.PatientRelation
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.model.SessionStage
import com.ameetpandey.sehatsaathi.model.SplashPhase
import com.ameetpandey.sehatsaathi.model.TeachBackState
import com.ameetpandey.sehatsaathi.model.TriageAnswer
import com.ameetpandey.sehatsaathi.model.TriageQuestionId
import com.ameetpandey.sehatsaathi.model.UserGender
import com.ameetpandey.sehatsaathi.model.VoiceStatus
import com.ameetpandey.sehatsaathi.location.DeviceLocationProvider
import com.ameetpandey.sehatsaathi.location.DeviceLocationResult
import com.ameetpandey.sehatsaathi.location.NearbyCareLookupProvider
import com.ameetpandey.sehatsaathi.location.NoOpDeviceLocationProvider
import com.ameetpandey.sehatsaathi.location.NoOpNearbyCareLookupService
import com.ameetpandey.sehatsaathi.location.PlayServicesLocationProvider
import com.ameetpandey.sehatsaathi.location.RealNearbyCareLookupService
import com.ameetpandey.sehatsaathi.voice.AndroidVoiceController
import com.ameetpandey.sehatsaathi.voice.NoOpVoiceEngine
import com.ameetpandey.sehatsaathi.voice.SpeechFailureReason
import com.ameetpandey.sehatsaathi.voice.VoiceControllerCallbacks
import com.ameetpandey.sehatsaathi.voice.VoiceEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Main ViewModel owning the Android SpeechRecognizer & TextToSpeech VoiceEngine directly.
 * Strictly enforces half-duplex turn-taking: whenever the app speaks a Hindi or Marathi prompt,
 * SpeechRecognizer is stopped immediately and any in-flight recognition callbacks are dropped
 * while VoiceStatus.SPEAKING is active to prevent audio feedback loops.
 */
class SehatSaathiViewModel(
    private val voiceEngine: VoiceEngine = NoOpVoiceEngine(),
    private val locationProvider: DeviceLocationProvider = NoOpDeviceLocationProvider(),
    private val nearbyCareLookup: NearbyCareLookupProvider = NoOpNearbyCareLookupService(),
    private val companionAi: SehatCompanionAiProvider = NoOpSehatCompanionAiService()
) : ViewModel(), VoiceControllerCallbacks {

    val hasGoogleMapsKey: Boolean
        get() = nearbyCareLookup.hasValidGoogleMapsKey

    private val _uiState = MutableStateFlow(
        SehatSaathiUiState(
            isSpeechRecognizerAvailable = voiceEngine.isRecognitionAvailable,
            isTtsAvailable = voiceEngine.isTtsAvailable,
            locationPermissionGranted = locationProvider.hasLocationPermission()
        )
    )
    val uiState: StateFlow<SehatSaathiUiState> = _uiState.asStateFlow()

    private val _permissionRequestEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val permissionRequestEvents: SharedFlow<Unit> = _permissionRequestEvents.asSharedFlow()

    private val _locationPermissionRequestEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val locationPermissionRequestEvents: SharedFlow<Unit> = _locationPermissionRequestEvents.asSharedFlow()

    private var lastSpokenText: String = ""
    private var stageBeforeMap: SessionStage = SessionStage.Welcome
    private var autoListenJob: Job? = null

    init {
        voiceEngine.setCallbacks(this)
        voiceEngine.warmUpVoiceProfile(_uiState.value.language, _uiState.value.voiceProfile)
    }

    fun advanceToIntroSplash() {
        _uiState.update { state ->
            if (state.splashPhase == SplashPhase.BRAND_REVEAL) {
                state.copy(splashPhase = SplashPhase.WELCOME_INTRO)
            } else {
                state
            }
        }
    }

    fun completeSplash() {
        _uiState.update { it.copy(splashPhase = SplashPhase.COMPLETED) }
    }

    /**
     * Automatically assigns the default Indian voice whenever user gender is known or unknown:
     * - First-time / unknown user details -> realistic Indian female voice
     * - Male user -> realistic Indian female voice
     * - Female user -> realistic Indian male voice
     */
    fun applyUserGenderVoiceDefault(userGender: UserGender) {
        val resolvedProfile = IndianVoiceProfile.resolveDefaultForUser(userGender)
        val lang = _uiState.value.language
        _uiState.update {
            it.copy(
                userGender = userGender,
                voiceProfile = resolvedProfile
            )
        }
        voiceEngine.warmUpVoiceProfile(lang, resolvedProfile)
    }

    fun previewIndianVoice() {
        val state = _uiState.value
        val sample = if (state.language == AppLanguage.HINDI) {
            "नमस्ते, मैं आपका सेहत साथी हूँ। बुखार की सही देखभाल और नज़दीकी सरकारी अस्पताल के लिए मुझसे अपनी भाषा में बात करें।"
        } else {
            "नमस्कार, मी तुमचा सेहत साथी आहे. तापाच्या योग्य काळजीसाठी आणि जवळच्या सरकारी रुग्णालयासाठी माझ्याशी तुमच्या भाषेत बोला."
        }
        speakText(sample)
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
    }

    fun updateMicPermissionStatus(micGranted: Boolean) {
        val recognizerAvailable = voiceEngine.isRecognitionAvailable
        _uiState.update { state ->
            state.copy(
                micPermissionGranted = micGranted,
                isSpeechRecognizerAvailable = recognizerAvailable,
                manualFallbackExpanded = if (!micGranted || !recognizerAvailable) true else state.manualFallbackExpanded
            )
        }
    }

    fun onMicPermissionResult(granted: Boolean) {
        _uiState.update { state ->
            state.copy(
                micPermissionGranted = granted,
                manualFallbackExpanded = if (!granted) true else state.manualFallbackExpanded,
                statusBannerMessage = if (!granted) SehatScriptCatalog.micDeniedNotice(state.language) else null
            )
        }
        if (granted && !_uiState.value.isVoiceBlocked) {
            startSpeechRecognition()
        }
    }

    fun updateLocationPermissionStatus(granted: Boolean) {
        _uiState.update { it.copy(locationPermissionGranted = granted) }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _uiState.update { state ->
            state.copy(
                locationPermissionGranted = granted,
                locationStatusMessage = if (!granted) {
                    SehatScriptCatalog.locationPermissionDeniedNotice(state.language)
                } else null
            )
        }
        if (granted) {
            detectNearestPublicHospital()
        }
    }

    fun requestDetectNearestHospital() {
        if (_uiState.value.isDetectingLocation) return
        if (locationProvider.hasLocationPermission() || _uiState.value.locationPermissionGranted) {
            detectNearestPublicHospital()
        } else {
            viewModelScope.launch { _locationPermissionRequestEvents.emit(Unit) }
        }
    }

    private fun detectNearestPublicHospital() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDetectingLocation = true,
                    locationStatusMessage = null
                )
            }
            when (val result = locationProvider.detectCurrentCityAndCoordinates()) {
                is DeviceLocationResult.Success -> {
                    val lang = _uiState.value.language
                    val match = TriageDecisionEngine.findNearestFacility(
                        latitude = result.latitude,
                        longitude = result.longitude,
                        detectedCity = result.city,
                        language = lang
                    )
                    val resolvedCity = result.city?.takeIf { it.isNotBlank() }
                        ?: match.facility.cityName.romanized
                    val resolvedState = result.state?.takeIf { it.isNotBlank() }
                        ?: match.facility.stateName.romanized

                    _uiState.update { state ->
                        state.copy(
                            isDetectingLocation = false,
                            locationPermissionGranted = true,
                            detectedCity = resolvedCity,
                            detectedState = resolvedState,
                            nearestSuggestedFacility = match.facility,
                            nearestDistanceKm = match.distanceKm,
                            mapCenterLat = result.latitude,
                            mapCenterLng = result.longitude,
                            locationStatusMessage = null
                        )
                    }
                    if (_uiState.value.stage is SessionStage.NearbyCareMap) {
                        refreshNearbyCarePlaces(result.latitude, result.longitude)
                    } else {
                        speakNearestHospitalDetails()
                    }
                }

                DeviceLocationResult.PermissionDenied -> {
                    _uiState.update { state ->
                        state.copy(
                            isDetectingLocation = false,
                            locationPermissionGranted = false,
                            locationStatusMessage = SehatScriptCatalog.locationPermissionDeniedNotice(state.language)
                        )
                    }
                }

                DeviceLocationResult.LocationUnavailable -> {
                    _uiState.update { state ->
                        state.copy(
                            isDetectingLocation = false,
                            locationStatusMessage = SehatScriptCatalog.locationUnavailableNotice(state.language)
                        )
                    }
                }
            }
        }
    }

    fun speakNearestHospitalDetails() {
        val state = _uiState.value
        val facility = state.nearestSuggestedFacility ?: return
        val city = state.detectedCity ?: facility.cityName.romanized
        val spoken = if (state.language == AppLanguage.HINDI) {
            "आपका शहर $city मिला। सबसे नज़दीकी सरकारी अस्पताल ${facility.name.devanagari}, पिन कोड ${facility.pinCode} है। ${facility.opdHours.devanagari}। ${facility.emergencyHours.devanagari}।"
        } else {
            "तुमचे शहर $city सापडले. सर्वात जवळचे सरकारी रुग्णालय ${facility.name.devanagari}, पिन कोड ${facility.pinCode} आहे. ${facility.opdHours.devanagari}. ${facility.emergencyHours.devanagari}."
        }
        speakText(spoken)
    }

    fun selectNearestFacilityForConsultation() {
        val state = _uiState.value
        val facility = state.nearestSuggestedFacility ?: return
        selectQuickLocation(facility.pinCode)
    }

    fun openNearbyCareMap(initialCategory: CarePlaceCategory = CarePlaceCategory.ALL) {
        autoListenJob?.cancel()
        val current = _uiState.value
        if (current.stage !is SessionStage.NearbyCareMap) {
            stageBeforeMap = current.stage
        }
        val anchorLat = current.matchedFacility?.latitude
            ?: current.nearestSuggestedFacility?.latitude
            ?: current.mapCenterLat
        val anchorLng = current.matchedFacility?.longitude
            ?: current.nearestSuggestedFacility?.longitude
            ?: current.mapCenterLng

        voiceEngine.stopListening()
        voiceEngine.stopSpeaking()
        _uiState.update { state ->
            state.copy(
                stage = SessionStage.NearbyCareMap,
                voiceStatus = VoiceStatus.IDLE,
                micInputLevel = 0f,
                mapCenterLat = anchorLat,
                mapCenterLng = anchorLng,
                selectedCategoryFilter = initialCategory,
                mapErrorMessage = null
            )
        }
        if (locationProvider.hasLocationPermission() || current.locationPermissionGranted) {
            detectNearestPublicHospital()
        } else {
            refreshNearbyCarePlaces(anchorLat, anchorLng)
        }
    }

    fun startInteractiveCompanion(initialUtterance: String? = null) {
        autoListenJob?.cancel()
        val state = _uiState.value
        val lang = state.language

        val defaultQuickReplies = if (lang == AppLanguage.HINDI) {
            listOf(
                "माँ को कल रात से बुखार है",
                "मुझे 2 दिन से बुखार है",
                "नज़दीकी अस्पताल दिखाओ",
                "खून की जाँच लैब बताओ"
            )
        } else {
            listOf(
                "आईला कालपासून ताप आहे",
                "मला २ दिवसांपासून ताप आहे",
                "जवळचे रुग्णालय दाखवा",
                "रक्त तपासणी लॅब सांगा"
            )
        }

        _uiState.update { current ->
            current.copy(
                splashPhase = SplashPhase.COMPLETED,
                stage = SessionStage.LiveCompanion,
                companionErrorMessage = null,
                privacyClearedNotice = false,
                statusBannerMessage = null,
                textInputDraft = "",
                companionQuickReplies = if (current.companionQuickReplies.isEmpty()) defaultQuickReplies else current.companionQuickReplies
            )
        }

        if (!initialUtterance.isNullOrBlank()) {
            sendCompanionMessage(initialUtterance, fromVoice = false)
            return
        }

        if (_uiState.value.conversationHistory.isEmpty()) {
            val greeting = if (lang == AppLanguage.HINDI) {
                BilingualText(
                    devanagari = "नमस्ते! मैं आपकी सेहत साथी हूँ। आराम से अपनी भाषा में बताइए, घर में किसे और क्या तकलीफ़ हो रही है?",
                    romanized = "Namaste! Main aapki Sehat Saathi hoon. Aaram se bataiye, ghar mein kise aur kya takleef ho rahi hai?"
                )
            } else {
                BilingualText(
                    devanagari = "नमस्कार! मी तुमची सेहत साथी आहे. निवांतपणे तुमच्या भाषेत सांगा, घरात कोणाला आणि काय त्रास होत आहे?",
                    romanized = "Namaskar! Mi tumchi Sehat Saathi aahe. Nivantpane sanga, gharat konala aani kay traas hot aahe?"
                )
            }
            appendHistory(
                speaker = ConversationSpeaker.ASSISTANT,
                text = greeting,
                stepLabel = "Sehat Saathi",
                mood = CompanionMood.WARM
            )
            speakText(greeting.spoken)
        } else if (state.micPermissionGranted && state.isHandsFreeVoiceMode) {
            startSpeechRecognition()
        }
    }

    fun toggleHandsFreeVoiceMode() {
        val next = !_uiState.value.isHandsFreeVoiceMode
        if (!next) {
            autoListenJob?.cancel()
        }
        _uiState.update { it.copy(isHandsFreeVoiceMode = next) }
    }

    fun sendCompanionMessage(utterance: String, fromVoice: Boolean) {
        val trimmed = utterance.trim()
        if (trimmed.isBlank()) return

        autoListenJob?.cancel()
        voiceEngine.stopSpeaking()
        voiceEngine.stopListening()

        val historySnapshot = _uiState.value.conversationHistory
        appendHistory(
            speaker = ConversationSpeaker.CAREGIVER,
            text = BilingualText(devanagari = trimmed, romanized = ""),
            stepLabel = if (fromVoice) "Voice" else "Text / Tap"
        )

        _uiState.update {
            it.copy(
                isCompanionThinking = true,
                companionErrorMessage = null,
                lastCompanionPromptForRetry = trimmed,
                lastHeardText = trimmed,
                partialTranscript = "",
                textInputDraft = "",
                voiceStatus = VoiceStatus.IDLE,
                micInputLevel = 0f
            )
        }

        viewModelScope.launch {
            val current = _uiState.value
            val result = companionAi.generateCompanionReply(
                userMessage = trimmed,
                language = current.language,
                history = historySnapshot,
                detectedCity = current.detectedCity,
                nearestFacility = current.nearestSuggestedFacility
            )

            result.onSuccess { reply ->
                val assistantText = BilingualText(
                    devanagari = reply.replyDevanagari,
                    romanized = reply.replyRomanized,
                    spoken = reply.replyDevanagari
                )
                appendHistory(
                    speaker = ConversationSpeaker.ASSISTANT,
                    text = assistantText,
                    stepLabel = "Sehat Saathi",
                    mood = reply.mood,
                    urgency = reply.urgency,
                    suggestCareMapCategory = if (reply.shouldSuggestCareMap) reply.suggestedCareCategory else null
                )
                _uiState.update { state ->
                    state.copy(
                        isCompanionThinking = false,
                        companionMood = reply.mood,
                        companionUrgency = reply.urgency,
                        companionQuickReplies = reply.quickReplies,
                        companionErrorMessage = null
                    )
                }
                speakText(assistantText.spoken)
            }.onFailure { error ->
                val lang = _uiState.value.language
                val fallbackNotice = error.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: if (lang == AppLanguage.HINDI) {
                        "इंटरनेट या AI सेवा से जुड़ने में समस्या हुई। कृपया दोबारा कोशिश करें।"
                    } else {
                        "इंटरनेट किंवा AI सेवेशी जोडण्यात अडचण आली. कृपया पुन्हा प्रयत्न करा."
                    }
                _uiState.update { state ->
                    state.copy(
                        isCompanionThinking = false,
                        companionErrorMessage = fallbackNotice
                    )
                }
            }
        }
    }

    fun retryLastCompanionMessage() {
        val lastPrompt = _uiState.value.lastCompanionPromptForRetry ?: return
        sendCompanionMessage(lastPrompt, fromVoice = false)
    }

    fun refreshNearbyCarePlaces(
        latitude: Double = _uiState.value.mapCenterLat,
        longitude: Double = _uiState.value.mapCenterLng
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingNearbyPlaces = true,
                    mapErrorMessage = null
                )
            }
            val lang = _uiState.value.language
            val places = nearbyCareLookup.fetchNearbyCarePlaces(
                latitude = latitude,
                longitude = longitude,
                language = lang
            )
            _uiState.update { state ->
                state.copy(
                    nearbyCarePlaces = places,
                    isLoadingNearbyPlaces = false,
                    selectedMapPlaceId = places.firstOrNull()?.id,
                    mapErrorMessage = if (places.isEmpty()) {
                        SehatScriptCatalog.t(
                            lang,
                            BilingualText(
                                "नज़दीकी केंद्र लोड नहीं हो सके। इंटरनेट जाँचकर फिर प्रयास करें।",
                                "Could not load nearby facilities. Check internet and retry."
                            ),
                            BilingualText(
                                "जवळची केंद्रे लोड झाली नाहीत. इंटरनेट तपासून पुन्हा प्रयत्न करा.",
                                "Could not load nearby facilities. Check internet and retry."
                            )
                        )
                    } else null
                )
            }
        }
    }

    fun selectCareCategoryFilter(category: CarePlaceCategory) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun selectCareSectorFilter(sector: CareSectorFilter) {
        _uiState.update { it.copy(selectedSectorFilter = sector) }
    }

    fun selectMapPlace(place: NearbyCarePlace) {
        _uiState.update { it.copy(selectedMapPlaceId = place.id) }
    }

    fun toggle3DMapMode() {
        _uiState.update { it.copy(is3DMapEnabled = !it.is3DMapEnabled) }
    }

    fun toggleSatelliteMapLayer() {
        _uiState.update { it.copy(isSatelliteMapLayer = !it.isSatelliteMapLayer) }
    }

    fun speakCarePlaceDetails(place: NearbyCarePlace) {
        val lang = _uiState.value.language
        val sectorWord = if (lang == AppLanguage.HINDI) place.sector.devanagariHindi else place.sector.devanagariMarathi
        val categoryWord = if (lang == AppLanguage.HINDI) place.category.devanagariHindi else place.category.devanagariMarathi
        val distText = if (place.distanceKm < 1.0) {
            "${(place.distanceKm * 1000).toInt()} मीटर"
        } else {
            String.format(java.util.Locale.US, "%.1f किलोमीटर", place.distanceKm)
        }
        val pinPart = place.pinCode?.let { pin ->
            if (lang == AppLanguage.HINDI) " पिन कोड $pin।" else " पिन कोड $pin."
        }.orEmpty()
        val spoken = if (lang == AppLanguage.HINDI) {
            "${place.name}। यह एक $sectorWord $categoryWord है, जो लगभग $distText दूर है। पता: ${place.address}।$pinPart"
        } else {
            "${place.name}. हे एक $sectorWord $categoryWord आहे, सुमारे $distText अंतरावर आहे. पत्ता: ${place.address}.$pinPart"
        }
        speakText(spoken)
    }

    fun selectLanguage(language: AppLanguage, speakGreeting: Boolean = true) {
        val activeProfile = _uiState.value.voiceProfile
        _uiState.update { state ->
            val allFacilities = SehatScriptCatalog.healthFacilities(language)
            val updatedFacility = state.matchedFacility?.let { existing ->
                allFacilities.firstOrNull { it.id == existing.id }
            }
            val updatedNearest = state.nearestSuggestedFacility?.let { existing ->
                allFacilities.firstOrNull { it.id == existing.id }
            }
            val updatedOutcome = rebuildOutcomeForLanguage(state.outcome, language, updatedFacility)
            state.copy(
                language = language,
                matchedFacility = updatedFacility,
                nearestSuggestedFacility = updatedNearest,
                outcome = updatedOutcome,
                statusBannerMessage = null,
                locationStatusMessage = null
            )
        }
        voiceEngine.warmUpVoiceProfile(language, activeProfile)
        if (speakGreeting) {
            speakCurrentStagePrompt()
        }
    }

    fun startSession(preferTapFallback: Boolean = false) {
        _uiState.update { state ->
            state.copy(
                splashPhase = SplashPhase.COMPLETED,
                stage = SessionStage.CaptureConcern,
                failedVoiceAttempts = 0,
                partialTranscript = "",
                lastHeardText = "",
                textInputDraft = "",
                statusBannerMessage = if (preferTapFallback || state.isVoiceBlocked) {
                    SehatScriptCatalog.micDeniedNotice(state.language)
                } else null,
                manualFallbackExpanded = preferTapFallback || state.isVoiceBlocked,
                privacyClearedNotice = false
            )
        }
        speakCurrentStagePrompt()
    }

    fun startSessionWithStarter(utterance: String) {
        _uiState.update { state ->
            state.copy(
                splashPhase = SplashPhase.COMPLETED,
                stage = SessionStage.CaptureConcern,
                failedVoiceAttempts = 0,
                partialTranscript = "",
                lastHeardText = utterance,
                textInputDraft = "",
                statusBannerMessage = null,
                privacyClearedNotice = false
            )
        }
        processUtterance(utterance, fromVoice = false)
    }

    override fun onVoiceStatusChanged(status: VoiceStatus) {
        _uiState.update { state ->
            state.copy(
                voiceStatus = status,
                micInputLevel = if (status == VoiceStatus.LISTENING) state.micInputLevel else 0f
            )
        }
    }

    override fun onTtsAvailabilityChanged(available: Boolean) {
        _uiState.update { it.copy(isTtsAvailable = available) }
    }

    override fun onActiveVoiceChanged(voiceLabel: String, isIndianLocaleMatched: Boolean) {
        _uiState.update {
            it.copy(
                activeVoiceModelLabel = voiceLabel,
                isIndianVoiceVerified = isIndianLocaleMatched
            )
        }
    }

    override fun onSpeechStarted() {
        _uiState.update {
            it.copy(
                voiceStatus = VoiceStatus.SPEAKING,
                isRecognitionPausedForSpeech = true,
                micInputLevel = 0f,
                partialTranscript = ""
            )
        }
    }

    override fun onSpeechFinished() {
        _uiState.update { state ->
            state.copy(
                isRecognitionPausedForSpeech = false,
                voiceStatus = if (state.voiceStatus == VoiceStatus.SPEAKING) VoiceStatus.IDLE else state.voiceStatus
            )
        }
        val current = _uiState.value
        if (current.stage is SessionStage.LiveCompanion &&
            current.isHandsFreeVoiceMode &&
            current.micPermissionGranted &&
            current.isSpeechRecognizerAvailable &&
            !current.isCompanionThinking &&
            current.companionErrorMessage == null
        ) {
            autoListenJob?.cancel()
            autoListenJob = viewModelScope.launch {
                delay(450L)
                val latest = _uiState.value
                if (latest.stage is SessionStage.LiveCompanion &&
                    latest.isHandsFreeVoiceMode &&
                    latest.voiceStatus == VoiceStatus.IDLE &&
                    !latest.isCompanionThinking
                ) {
                    startSpeechRecognition()
                }
            }
        }
    }

    override fun onAudioLevelChanged(normalizedLevel: Float) {
        val current = _uiState.value
        if (current.voiceStatus != VoiceStatus.LISTENING || current.isRecognitionPausedForSpeech) {
            if (current.micInputLevel != 0f) {
                _uiState.update { it.copy(micInputLevel = 0f) }
            }
            return
        }
        _uiState.update { it.copy(micInputLevel = normalizedLevel.coerceIn(0f, 1f)) }
    }

    override fun onPartialTranscript(partial: String) {
        // Feedback-loop protection: ignore any partial speech while TTS is speaking
        if (_uiState.value.voiceStatus == VoiceStatus.SPEAKING || _uiState.value.isRecognitionPausedForSpeech) return
        _uiState.update { it.copy(partialTranscript = partial) }
    }

    override fun onFinalTranscript(transcript: String) {
        // Feedback-loop protection: never process recognizer output if TTS is actively speaking
        if (_uiState.value.voiceStatus == VoiceStatus.SPEAKING || _uiState.value.isRecognitionPausedForSpeech) return
        _uiState.update { it.copy(partialTranscript = "", micInputLevel = 0f, lastHeardText = transcript) }
        if (_uiState.value.stage is SessionStage.LiveCompanion) {
            sendCompanionMessage(transcript, fromVoice = true)
        } else {
            processUtterance(transcript, fromVoice = true)
        }
    }

    override fun onSpeechError(reason: SpeechFailureReason) {
        if (_uiState.value.voiceStatus == VoiceStatus.SPEAKING || _uiState.value.isRecognitionPausedForSpeech) return
        _uiState.update { it.copy(micInputLevel = 0f) }
        if (reason == SpeechFailureReason.INSUFFICIENT_PERMISSIONS || reason == SpeechFailureReason.UNAVAILABLE) {
            _uiState.update {
                it.copy(
                    micPermissionGranted = if (reason == SpeechFailureReason.INSUFFICIENT_PERMISSIONS) false else it.micPermissionGranted,
                    isSpeechRecognizerAvailable = if (reason == SpeechFailureReason.UNAVAILABLE) false else it.isSpeechRecognizerAvailable,
                    manualFallbackExpanded = true,
                    statusBannerMessage = SehatScriptCatalog.micDeniedNotice(it.language)
                )
            }
            return
        }
        // In LiveCompanion mode, stay warm and calm on silence/timeout instead of showing robotic error banners
        if (_uiState.value.stage is SessionStage.LiveCompanion) {
            _uiState.update { it.copy(voiceStatus = VoiceStatus.IDLE, partialTranscript = "") }
            return
        }
        handleUnclearOrFailedVoice()
    }

    fun onMicButtonClicked() {
        autoListenJob?.cancel()
        val state = _uiState.value
        if (state.voiceStatus == VoiceStatus.LISTENING) {
            voiceEngine.stopListening()
            _uiState.update { it.copy(voiceStatus = VoiceStatus.IDLE, micInputLevel = 0f) }
            return
        }
        if (state.voiceStatus == VoiceStatus.SPEAKING) {
            voiceEngine.stopSpeaking()
            _uiState.update { it.copy(voiceStatus = VoiceStatus.IDLE, micInputLevel = 0f) }
        }
        if (!state.isSpeechRecognizerAvailable) {
            _uiState.update {
                it.copy(
                    manualFallbackExpanded = true,
                    statusBannerMessage = SehatScriptCatalog.micDeniedNotice(it.language)
                )
            }
            return
        }
        if (!state.micPermissionGranted) {
            viewModelScope.launch { _permissionRequestEvents.emit(Unit) }
            return
        }
        startSpeechRecognition()
    }

    private fun startSpeechRecognition() {
        val state = _uiState.value
        // Always stop TTS and lift speech pause before activating SpeechRecognizer
        voiceEngine.stopSpeaking()
        _uiState.update {
            it.copy(
                partialTranscript = "",
                micInputLevel = 0f,
                statusBannerMessage = null,
                isRecognitionPausedForSpeech = false,
                voiceStatus = VoiceStatus.LISTENING
            )
        }
        voiceEngine.startListening(state.language)
    }

    fun speakReply(text: String) {
        if (text.isNotBlank()) {
            speakText(text)
        }
    }

    fun stopAssistantSpeech() {
        voiceEngine.stopSpeaking()
        _uiState.update {
            it.copy(
                isRecognitionPausedForSpeech = false,
                voiceStatus = if (it.voiceStatus == VoiceStatus.SPEAKING) VoiceStatus.IDLE else it.voiceStatus
            )
        }
    }

    fun onRepeatClicked() {
        val textToSpeak = lastSpokenText.ifBlank { currentPromptForSpeech(_uiState.value) }
        if (textToSpeak.isNotBlank()) {
            speakText(textToSpeak)
        }
    }

    fun onToggleSlowPlayback() {
        val newSlow = !_uiState.value.isSlowPlayback
        _uiState.update { it.copy(isSlowPlayback = newSlow) }
        val textToSpeak = lastSpokenText.ifBlank { currentPromptForSpeech(_uiState.value) }
        if (textToSpeak.isNotBlank()) {
            speakText(textToSpeak)
        }
    }

    fun onToggleManualFallback() {
        _uiState.update { it.copy(manualFallbackExpanded = !it.manualFallbackExpanded) }
    }

    fun onTextInputChanged(draft: String) {
        _uiState.update { it.copy(textInputDraft = draft) }
    }

    fun onSubmitTextInput() {
        val text = _uiState.value.textInputDraft.trim()
        if (text.isBlank()) return
        _uiState.update { it.copy(textInputDraft = "") }
        if (_uiState.value.stage is SessionStage.LiveCompanion) {
            sendCompanionMessage(text, fromVoice = false)
        } else {
            processUtterance(text, fromVoice = false)
        }
    }

    fun submitQuickConcern(utterance: String) {
        _uiState.update { it.copy(lastHeardText = utterance) }
        processUtterance(utterance, fromVoice = false)
    }

    private fun processUtterance(utterance: String, fromVoice: Boolean) {
        val state = _uiState.value
        val lang = state.language
        appendHistory(
            speaker = ConversationSpeaker.CAREGIVER,
            text = BilingualText(devanagari = utterance, romanized = ""),
            stepLabel = if (fromVoice) "Voice" else "Text / Tap"
        )

        when (val stage = state.stage) {
            is SessionStage.Welcome -> {
                val detectedLang = BilingualNluParser.detectLanguageChoice(utterance)
                if (detectedLang != null) {
                    selectLanguage(detectedLang, speakGreeting = false)
                    startSession(preferTapFallback = state.isVoiceBlocked)
                } else if (fromVoice) {
                    handleUnclearOrFailedVoice()
                }
            }

            is SessionStage.CaptureConcern -> {
                val parsed = BilingualNluParser.parseConcern(utterance)
                if (!parsed.recognizedSomething && fromVoice) {
                    handleUnclearOrFailedVoice()
                    return
                }
                _uiState.update {
                    it.copy(
                        concernFacts = parsed.facts,
                        stage = SessionStage.ConfirmConcern,
                        isEditingConcern = false,
                        failedVoiceAttempts = 0,
                        statusBannerMessage = null,
                        lastHeardText = utterance
                    )
                }
                speakCurrentStagePrompt()
            }

            is SessionStage.ConfirmConcern -> {
                when (BilingualNluParser.parseConfirmation(utterance)) {
                    ConfirmationIntent.CONFIRMED -> confirmConcernAndProceed()
                    ConfirmationIntent.CORRECT -> {
                        val reparsed = BilingualNluParser.parseConcern(utterance)
                        if (reparsed.facts.relation != PatientRelation.ADULT_FAMILY ||
                            reparsed.facts.duration != FeverDuration.UNSPECIFIED
                        ) {
                            _uiState.update {
                                it.copy(
                                    concernFacts = reparsed.facts,
                                    isEditingConcern = false,
                                    failedVoiceAttempts = 0,
                                    lastHeardText = utterance,
                                    statusBannerMessage = null
                                )
                            }
                            speakCurrentStagePrompt()
                        } else {
                            openConcernCorrection()
                        }
                    }
                    ConfirmationIntent.UNCLEAR -> handleUnclearOrFailedVoice()
                }
            }

            is SessionStage.TriageQuestion -> {
                val questions = SehatScriptCatalog.triageQuestions(lang)
                val qSpec = questions.getOrNull(stage.questionIndex) ?: return
                val parsedAnswer = BilingualNluParser.parseTriageAnswer(utterance, qSpec.id)
                if (parsedAnswer == null) {
                    handleUnclearOrFailedVoice()
                } else {
                    submitTriageAnswer(parsedAnswer)
                }
            }

            is SessionStage.CaptureLocation -> {
                val location = BilingualNluParser.extractLocationQuery(utterance)
                if (location.length < 2) {
                    handleUnclearOrFailedVoice()
                } else {
                    _uiState.update {
                        it.copy(
                            pendingLocationInput = location,
                            locationNotFound = false,
                            stage = SessionStage.ConfirmLocation,
                            failedVoiceAttempts = 0,
                            lastHeardText = utterance,
                            statusBannerMessage = null
                        )
                    }
                    speakCurrentStagePrompt()
                }
            }

            is SessionStage.ConfirmLocation -> {
                when (BilingualNluParser.parseConfirmation(utterance)) {
                    ConfirmationIntent.CONFIRMED -> confirmLocationAndLookup()
                    ConfirmationIntent.CORRECT -> retryLocationInput()
                    ConfirmationIntent.UNCLEAR -> handleUnclearOrFailedVoice()
                }
            }

            is SessionStage.TeachBack -> {
                val outcome = state.outcome ?: return
                val evaluated = BilingualNluParser.evaluateTeachBack(utterance, outcome, lang)
                _uiState.update {
                    it.copy(
                        teachBackState = evaluated,
                        failedVoiceAttempts = 0,
                        lastHeardText = utterance,
                        statusBannerMessage = null
                    )
                }
                if (evaluated.allUnderstood) {
                    val praise = SehatScriptCatalog.t(
                        lang,
                        BilingualText(
                            "बहुत बढ़िया, आपने अगला कदम बिल्कुल सही समझा।",
                            "Bahut badhiya, aapne agla kadam bilkul sahi samjha."
                        ),
                        BilingualText(
                            "खूप छान, तुम्ही पुढचे पाऊल अगदी बरोबर समजून घेतले.",
                            "Khoop chhan, tumhi pudhche paul agdi barobar samjun ghetle."
                        )
                    )
                    speakText(praise.spoken)
                } else {
                    evaluated.missedReminder?.let { speakText(it.spoken) }
                }
            }

            is SessionStage.OutcomeSummary,
            is SessionStage.SessionComplete,
            is SessionStage.NearbyCareMap,
            is SessionStage.LiveCompanion -> Unit
        }
    }

    private fun handleUnclearOrFailedVoice() {
        val state = _uiState.value
        val nextFails = state.failedVoiceAttempts + 1
        val lang = state.language

        val retryMessage: BilingualText = if (nextFails >= 2) {
            SehatScriptCatalog.fallbackAutoShownNotice(lang)
        } else {
            when (val stage = state.stage) {
                is SessionStage.TriageQuestion -> {
                    val q = SehatScriptCatalog.triageQuestions(lang).getOrNull(stage.questionIndex)
                    q?.retryDetailPrompt ?: SehatScriptCatalog.retryGenericVoice(lang)
                }
                else -> SehatScriptCatalog.retryGenericVoice(lang)
            }
        }

        _uiState.update {
            it.copy(
                failedVoiceAttempts = nextFails,
                manualFallbackExpanded = if (nextFails >= 2) true else it.manualFallbackExpanded,
                statusBannerMessage = retryMessage
            )
        }
        speakText(retryMessage.spoken)
    }

    fun confirmConcernAndProceed() {
        _uiState.update { state ->
            state.copy(
                concernFacts = state.concernFacts.copy(isConfirmed = true),
                isEditingConcern = false,
                stage = SessionStage.TriageQuestion(0),
                failedVoiceAttempts = 0,
                statusBannerMessage = null,
                textInputDraft = ""
            )
        }
        speakCurrentStagePrompt()
    }

    fun openConcernCorrection() {
        _uiState.update { it.copy(isEditingConcern = true, statusBannerMessage = null) }
    }

    fun updateConcernRelation(relation: PatientRelation) {
        _uiState.update { state ->
            state.copy(concernFacts = state.concernFacts.copy(relation = relation))
        }
    }

    fun updateConcernDuration(duration: FeverDuration) {
        _uiState.update { state ->
            state.copy(concernFacts = state.concernFacts.copy(duration = duration))
        }
    }

    fun applyConcernCorrection() {
        _uiState.update { it.copy(isEditingConcern = false) }
        speakCurrentStagePrompt()
    }

    fun submitTriageAnswer(answer: TriageAnswer) {
        val state = _uiState.value
        val stage = state.stage as? SessionStage.TriageQuestion ?: return
        val questions = SehatScriptCatalog.triageQuestions(state.language)
        val qSpec = questions.getOrNull(stage.questionIndex) ?: return

        val updatedAnswers = state.triageAnswers + (qSpec.id to answer)
        val decision = TriageDecisionEngine.evaluateStep(
            questionIndex = stage.questionIndex,
            questionId = qSpec.id,
            answer = answer,
            language = state.language
        )

        when (decision) {
            is TriageStepDecision.AdvanceToQuestion -> {
                _uiState.update {
                    it.copy(
                        triageAnswers = updatedAnswers,
                        stage = SessionStage.TriageQuestion(decision.nextQuestionIndex),
                        failedVoiceAttempts = 0,
                        statusBannerMessage = null,
                        textInputDraft = ""
                    )
                }
            }
            is TriageStepDecision.ProceedToLocationLookup -> {
                _uiState.update {
                    it.copy(
                        triageAnswers = updatedAnswers,
                        stage = SessionStage.CaptureLocation,
                        failedVoiceAttempts = 0,
                        locationNotFound = false,
                        statusBannerMessage = null,
                        textInputDraft = ""
                    )
                }
            }
            is TriageStepDecision.EscalateImmediate -> {
                _uiState.update {
                    it.copy(
                        triageAnswers = updatedAnswers,
                        outcome = decision.outcome,
                        stage = SessionStage.OutcomeSummary,
                        failedVoiceAttempts = 0,
                        statusBannerMessage = null,
                        textInputDraft = ""
                    )
                }
            }
        }
        speakCurrentStagePrompt()
    }

    fun selectQuickLocation(locationQuery: String) {
        _uiState.update {
            it.copy(
                pendingLocationInput = locationQuery,
                locationNotFound = false,
                stage = SessionStage.ConfirmLocation,
                failedVoiceAttempts = 0,
                statusBannerMessage = null,
                textInputDraft = ""
            )
        }
        speakCurrentStagePrompt()
    }

    fun confirmLocationAndLookup() {
        val state = _uiState.value
        val facility = TriageDecisionEngine.findMatchingFacility(state.pendingLocationInput, state.language)
        if (facility == null) {
            val notFoundMsg = SehatScriptCatalog.locationNotFoundPrompt(state.language, state.pendingLocationInput)
            _uiState.update {
                it.copy(
                    stage = SessionStage.CaptureLocation,
                    locationNotFound = true,
                    statusBannerMessage = notFoundMsg,
                    failedVoiceAttempts = 0,
                    manualFallbackExpanded = true
                )
            }
            speakText(notFoundMsg.spoken)
        } else {
            val outcome = SehatScriptCatalog.buildRoutineOutcome(state.language, facility)
            _uiState.update {
                it.copy(
                    matchedFacility = facility,
                    outcome = outcome,
                    locationNotFound = false,
                    stage = SessionStage.OutcomeSummary,
                    failedVoiceAttempts = 0,
                    statusBannerMessage = null
                )
            }
            speakCurrentStagePrompt()
        }
    }

    fun retryLocationInput() {
        _uiState.update {
            it.copy(
                stage = SessionStage.CaptureLocation,
                pendingLocationInput = "",
                locationNotFound = false,
                failedVoiceAttempts = 0,
                statusBannerMessage = null
            )
        }
        speakCurrentStagePrompt()
    }

    fun proceedToTeachBack() {
        _uiState.update {
            it.copy(
                stage = SessionStage.TeachBack,
                teachBackState = TeachBackState(),
                failedVoiceAttempts = 0,
                statusBannerMessage = null,
                textInputDraft = ""
            )
        }
        speakCurrentStagePrompt()
    }

    fun submitTeachBackTapOption(isCompleteOption: Boolean) {
        val state = _uiState.value
        val outcome = state.outcome ?: return
        val selectedResponseText = if (isCompleteOption) {
            when (outcome) {
                is CareOutcome.RoutineFacility ->
                    "Aaj subah ${outcome.facility.name.romanized} ${outcome.facility.pinCode} OPD doctor jaanch paani aaram"
                is CareOutcome.UrgentEscalation ->
                    "Abhi turant emergency hospital 108 ambulance"
                is CareOutcome.UnclearSafetyEscalation ->
                    "Aaj doctor jaanch health centre aur bigadne par 108 emergency"
            }
        } else {
            "Ghar par paani dunga aur baad mein dekhunga"
        }
        processUtterance(selectedResponseText, fromVoice = false)
    }

    fun finishSession() {
        voiceEngine.stopListening()
        voiceEngine.stopSpeaking()
        _uiState.update {
            it.copy(
                stage = SessionStage.SessionComplete,
                voiceStatus = VoiceStatus.IDLE,
                micInputLevel = 0f
            )
        }
    }

    fun resetSessionAndClearPrivacy() {
        autoListenJob?.cancel()
        voiceEngine.stopListening()
        voiceEngine.stopSpeaking()
        val prev = _uiState.value
        lastSpokenText = ""
        _uiState.value = SehatSaathiUiState(
            splashPhase = SplashPhase.COMPLETED,
            language = prev.language,
            userGender = prev.userGender,
            voiceProfile = IndianVoiceProfile.resolveDefaultForUser(prev.userGender),
            activeVoiceModelLabel = prev.activeVoiceModelLabel,
            isIndianVoiceVerified = prev.isIndianVoiceVerified,
            micPermissionGranted = prev.micPermissionGranted,
            isSpeechRecognizerAvailable = prev.isSpeechRecognizerAvailable,
            isSlowPlayback = prev.isSlowPlayback,
            isHandsFreeVoiceMode = prev.isHandsFreeVoiceMode,
            manualFallbackExpanded = !prev.isSpeechRecognizerAvailable,
            privacyClearedNotice = true,
            locationPermissionGranted = prev.locationPermissionGranted,
            detectedCity = prev.detectedCity,
            detectedState = prev.detectedState,
            nearestSuggestedFacility = prev.nearestSuggestedFacility,
            nearestDistanceKm = prev.nearestDistanceKm,
            mapCenterLat = prev.mapCenterLat,
            mapCenterLng = prev.mapCenterLng
        )
    }

    fun navigateBack(): Boolean {
        autoListenJob?.cancel()
        val state = _uiState.value
        val previousStage: SessionStage? = when (val stage = state.stage) {
            is SessionStage.Welcome -> null
            is SessionStage.LiveCompanion -> SessionStage.Welcome
            is SessionStage.CaptureConcern -> SessionStage.Welcome
            is SessionStage.ConfirmConcern -> SessionStage.CaptureConcern
            is SessionStage.TriageQuestion -> {
                if (stage.questionIndex > 0) SessionStage.TriageQuestion(stage.questionIndex - 1)
                else SessionStage.ConfirmConcern
            }
            is SessionStage.CaptureLocation -> SessionStage.TriageQuestion(2)
            is SessionStage.ConfirmLocation -> SessionStage.CaptureLocation
            is SessionStage.OutcomeSummary -> {
                when (state.outcome) {
                    is CareOutcome.RoutineFacility -> SessionStage.CaptureLocation
                    is CareOutcome.UrgentEscalation -> SessionStage.TriageQuestion(
                        questionIndexForId(state.outcome.triggerQuestion)
                    )
                    is CareOutcome.UnclearSafetyEscalation -> SessionStage.TriageQuestion(
                        questionIndexForId(state.outcome.unresolvedQuestion)
                    )
                    null -> SessionStage.Welcome
                }
            }
            is SessionStage.TeachBack -> SessionStage.OutcomeSummary
            is SessionStage.SessionComplete -> SessionStage.OutcomeSummary
            is SessionStage.NearbyCareMap -> stageBeforeMap
        }

        if (previousStage == null) return false

        voiceEngine.stopListening()
        voiceEngine.stopSpeaking()
        _uiState.update {
            it.copy(
                stage = previousStage,
                voiceStatus = VoiceStatus.IDLE,
                micInputLevel = 0f,
                failedVoiceAttempts = 0,
                statusBannerMessage = null,
                isEditingConcern = false
            )
        }
        return true
    }

    fun confirmedFactsList(state: SehatSaathiUiState): List<ConfirmedFactChip> {
        val lang = state.language
        val chips = mutableListOf<ConfirmedFactChip>()
        if (state.concernFacts.isConfirmed) {
            val rel = SehatScriptCatalog.relationLabel(lang, state.concernFacts.relation)
            val dur = SehatScriptCatalog.durationLabel(lang, state.concernFacts.duration)
            chips.add(
                ConfirmedFactChip(
                    key = "concern",
                    label = BilingualText(
                        devanagari = "${rel.devanagari} • ${dur.devanagari}",
                        romanized = "${rel.romanized} • ${dur.romanized}"
                    )
                )
            )
        }
        state.triageAnswers.forEach { (qId, ans) ->
            val qTag = when (qId) {
                TriageQuestionId.RED_FLAGS -> SehatScriptCatalog.t(lang, BilingualText("खतरे के लक्षण", "Danger signs"), BilingualText("धोक्याची लक्षणे", "Danger signs"))
                TriageQuestionId.DURATION_FLUIDS -> SehatScriptCatalog.t(lang, BilingualText("3+ दिन / उल्टी", "3+ days / fluids"), BilingualText("३+ दिवस / उलट्या", "3+ days / fluids"))
                TriageQuestionId.HIGH_RISK_ADULT -> SehatScriptCatalog.t(lang, BilingualText("उच्च जोखिम", "High risk"), BilingualText("विशेष जोखीम", "High risk"))
            }
            val aTag = when (ans) {
                TriageAnswer.YES -> SehatScriptCatalog.t(lang, BilingualText("हाँ", "Yes"), BilingualText("हो", "Yes"))
                TriageAnswer.NO -> SehatScriptCatalog.t(lang, BilingualText("नहीं", "No"), BilingualText("नाही", "No"))
                TriageAnswer.UNKNOWN -> SehatScriptCatalog.t(lang, BilingualText("अस्पष्ट (UNKNOWN)", "Unknown"), BilingualText("अस्पष्ट (UNKNOWN)", "Unknown"))
            }
            chips.add(
                ConfirmedFactChip(
                    key = qId.name,
                    label = BilingualText(
                        devanagari = "${qTag.devanagari}: ${aTag.devanagari}",
                        romanized = "${qTag.romanized}: ${aTag.romanized}"
                    ),
                    isWarning = ans != TriageAnswer.NO
                )
            )
        }
        state.matchedFacility?.let { facility ->
            chips.add(
                ConfirmedFactChip(
                    key = "location",
                    label = BilingualText(
                        devanagari = "पिन ${facility.pinCode}",
                        romanized = "PIN ${facility.pinCode}"
                    )
                )
            )
        }
        return chips
    }

    private fun speakCurrentStagePrompt() {
        val state = _uiState.value
        val bilingualPrompt = currentBilingualPrompt(state)
        if (bilingualPrompt != null && state.stage !is SessionStage.Welcome) {
            appendHistory(
                speaker = ConversationSpeaker.ASSISTANT,
                text = bilingualPrompt,
                stepLabel = "Sehat Saathi"
            )
        }
        val text = currentPromptForSpeech(state)
        if (text.isNotBlank()) {
            speakText(text)
        }
    }

    private fun currentBilingualPrompt(state: SehatSaathiUiState): BilingualText? {
        val lang = state.language
        return when (val stage = state.stage) {
            is SessionStage.Welcome -> null
            is SessionStage.CaptureConcern -> SehatScriptCatalog.captureConcernPrompt(lang)
            is SessionStage.ConfirmConcern -> SehatScriptCatalog.concernReadback(lang, state.concernFacts)
            is SessionStage.TriageQuestion -> SehatScriptCatalog.triageQuestions(lang).getOrNull(stage.questionIndex)?.prompt
            is SessionStage.CaptureLocation -> SehatScriptCatalog.captureLocationPrompt(lang)
            is SessionStage.ConfirmLocation -> SehatScriptCatalog.locationReadback(lang, state.pendingLocationInput)
            is SessionStage.OutcomeSummary -> state.outcome?.title
            is SessionStage.TeachBack -> state.outcome?.simpleTeachBackQuestion
            is SessionStage.SessionComplete -> null
            is SessionStage.NearbyCareMap -> null
            is SessionStage.LiveCompanion -> null
        }
    }

    private fun currentPromptForSpeech(state: SehatSaathiUiState): String {
        val lang = state.language
        return when (val stage = state.stage) {
            is SessionStage.Welcome -> SehatScriptCatalog.welcomeGreeting(lang).spoken
            is SessionStage.CaptureConcern -> SehatScriptCatalog.captureConcernPrompt(lang).spoken
            is SessionStage.ConfirmConcern -> SehatScriptCatalog.concernReadback(lang, state.concernFacts).spoken
            is SessionStage.TriageQuestion -> {
                SehatScriptCatalog.triageQuestions(lang).getOrNull(stage.questionIndex)?.prompt?.spoken.orEmpty()
            }
            is SessionStage.CaptureLocation -> SehatScriptCatalog.captureLocationPrompt(lang).spoken
            is SessionStage.ConfirmLocation -> SehatScriptCatalog.locationReadback(lang, state.pendingLocationInput).spoken
            is SessionStage.OutcomeSummary -> state.outcome?.spokenFullSummary.orEmpty()
            is SessionStage.TeachBack -> state.outcome?.simpleTeachBackQuestion?.spoken.orEmpty()
            is SessionStage.SessionComplete -> ""
            is SessionStage.NearbyCareMap -> ""
            is SessionStage.LiveCompanion -> state.conversationHistory
                .lastOrNull { it.speaker == ConversationSpeaker.ASSISTANT }
                ?.text?.spoken.orEmpty()
        }
    }

    /**
     * Feedback-loop prevention barrier:
     * Pauses/stops active SpeechRecognizer before speaking via TextToSpeech in Hindi or Marathi,
     * and marks isRecognitionPausedForSpeech = true so any stray recognition callbacks cannot
     * loop back into the conversation until onSpeechFinished() fires.
     */
    private fun speakText(text: String) {
        lastSpokenText = text
        val state = _uiState.value
        if (state.voiceStatus == VoiceStatus.LISTENING) {
            voiceEngine.stopListening()
        }
        if (!voiceEngine.isTtsAvailable) {
            _uiState.update {
                it.copy(
                    isRecognitionPausedForSpeech = false,
                    voiceStatus = VoiceStatus.IDLE,
                    micInputLevel = 0f
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                voiceStatus = VoiceStatus.SPEAKING,
                isRecognitionPausedForSpeech = true,
                micInputLevel = 0f,
                partialTranscript = ""
            )
        }
        voiceEngine.speak(
            text = text,
            language = state.language,
            isSlow = state.isSlowPlayback,
            voiceProfile = state.voiceProfile
        )
    }

    private fun appendHistory(
        speaker: ConversationSpeaker,
        text: BilingualText,
        stepLabel: String? = null,
        mood: CompanionMood = CompanionMood.WARM,
        urgency: CompanionUrgency = CompanionUrgency.ROUTINE,
        suggestCareMapCategory: CarePlaceCategory? = null
    ) {
        _uiState.update { state ->
            val last = state.conversationHistory.lastOrNull()
            if (last != null && last.speaker == speaker && last.text.devanagari == text.devanagari) {
                state
            } else {
                state.copy(
                    conversationHistory = state.conversationHistory + ConversationMessage(
                        id = "msg_${state.conversationHistory.size + 1}_${System.nanoTime()}",
                        speaker = speaker,
                        text = text,
                        stepLabel = stepLabel,
                        mood = mood,
                        urgency = urgency,
                        suggestCareMapCategory = suggestCareMapCategory
                    )
                )
            }
        }
    }

    private fun rebuildOutcomeForLanguage(
        existing: CareOutcome?,
        language: AppLanguage,
        updatedFacility: com.ameetpandey.sehatsaathi.model.HealthFacility?
    ): CareOutcome? = when (existing) {
        is CareOutcome.RoutineFacility -> {
            val fac = updatedFacility ?: SehatScriptCatalog.healthFacilities(language).first()
            SehatScriptCatalog.buildRoutineOutcome(language, fac)
        }
        is CareOutcome.UrgentEscalation ->
            SehatScriptCatalog.buildUrgentOutcome(language, existing.triggerQuestion)
        is CareOutcome.UnclearSafetyEscalation ->
            SehatScriptCatalog.buildUnclearOutcome(language, existing.unresolvedQuestion)
        null -> null
    }

    private fun questionIndexForId(id: TriageQuestionId): Int = when (id) {
        TriageQuestionId.RED_FLAGS -> 0
        TriageQuestionId.DURATION_FLUIDS -> 1
        TriageQuestionId.HIGH_RISK_ADULT -> 2
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = context.applicationContext
                return SehatSaathiViewModel(
                    voiceEngine = AndroidVoiceController(appContext),
                    locationProvider = PlayServicesLocationProvider(appContext),
                    nearbyCareLookup = RealNearbyCareLookupService(),
                    companionAi = FirebaseSehatCompanionAiService()
                ) as T
            }
        }
    }
}
