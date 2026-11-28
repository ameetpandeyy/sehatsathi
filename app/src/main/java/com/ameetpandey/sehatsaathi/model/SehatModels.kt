package com.ameetpandey.sehatsaathi.model

enum class AppLanguage(
    val localeTag: String,
    val devanagariName: String,
    val romanName: String,
    val shortBadge: String
) {
    HINDI(
        localeTag = "hi-IN",
        devanagariName = "हिन्दी",
        romanName = "Hindi",
        shortBadge = "हिन्दी"
    ),
    MARATHI(
        localeTag = "mr-IN",
        devanagariName = "मराठी",
        romanName = "Marathi",
        shortBadge = "मराठी"
    )
}

enum class UserGender {
    UNKNOWN,
    MALE,
    FEMALE
}

enum class IndianVoiceProfile(
    val devanagariName: String,
    val romanName: String,
    val prefersFemale: Boolean,
    val normalRate: Float,
    val slowRate: Float,
    val pitch: Float
) {
    INDIAN_FEMALE(
        devanagariName = "अनन्या",
        romanName = "Ananya",
        prefersFemale = true,
        normalRate = 0.94f,
        slowRate = 0.74f,
        pitch = 1.02f
    ),
    INDIAN_MALE(
        devanagariName = "कबीर",
        romanName = "Kabir",
        prefersFemale = false,
        normalRate = 0.93f,
        slowRate = 0.74f,
        pitch = 0.92f
    );

    companion object {
        /**
         * Automatic voice selection rule:
         * - First-time users / unknown details -> realistic Indian female voice
         * - Male users -> realistic Indian female voice
         * - Female users -> realistic Indian male voice
         */
        fun resolveDefaultForUser(userGender: UserGender = UserGender.UNKNOWN): IndianVoiceProfile =
            when (userGender) {
                UserGender.UNKNOWN, UserGender.MALE -> INDIAN_FEMALE
                UserGender.FEMALE -> INDIAN_MALE
            }
    }
}

enum class SplashPhase {
    BRAND_REVEAL,
    WELCOME_INTRO,
    COMPLETED
}

data class BilingualText(
    val devanagari: String,
    val romanized: String,
    val spoken: String = devanagari
)

enum class PatientRelation {
    MOTHER,
    FATHER,
    SELF,
    SPOUSE,
    ADULT_FAMILY
}

enum class FeverDuration {
    SINCE_LAST_NIGHT,
    TODAY,
    TWO_DAYS,
    THREE_OR_MORE_DAYS,
    UNSPECIFIED
}

data class ConcernFacts(
    val relation: PatientRelation = PatientRelation.ADULT_FAMILY,
    val hasFeverMention: Boolean = true,
    val duration: FeverDuration = FeverDuration.UNSPECIFIED,
    val rawTranscript: String = "",
    val isConfirmed: Boolean = false
)

enum class TriageQuestionId {
    RED_FLAGS,
    DURATION_FLUIDS,
    HIGH_RISK_ADULT
}

enum class TriageAnswer {
    YES,
    NO,
    UNKNOWN
}

data class TriageQuestionSpec(
    val id: TriageQuestionId,
    val stepNumber: Int,
    val totalSteps: Int,
    val title: BilingualText,
    val prompt: BilingualText,
    val retryDetailPrompt: BilingualText,
    val examples: BilingualText
)

data class HealthFacility(
    val id: String,
    val name: BilingualText,
    val facilityType: BilingualText,
    val cityName: BilingualText,
    val stateName: BilingualText,
    val district: BilingualText,
    val pinCode: String,
    val latitude: Double,
    val longitude: Double,
    val searchableVillages: List<String>,
    val landmark: BilingualText,
    val opdHours: BilingualText,
    val emergencyHours: BilingualText,
    val registrationSteps: List<BilingualText>,
    val careLevelBadge: BilingualText
)

enum class CarePlaceCategory(
    val devanagariHindi: String,
    val devanagariMarathi: String,
    val romanLabel: String
) {
    ALL("सभी", "सर्व", "All"),
    HOSPITAL("अस्पताल", "रुग्णालय", "Hospitals"),
    CLINIC("क्लिनिक", "क्लिनिक", "Clinics"),
    LAB("लैब / जाँच", "लॅब / चाचणी", "Labs")
}

enum class CareSectorFilter(
    val devanagariHindi: String,
    val devanagariMarathi: String,
    val romanLabel: String
) {
    ALL("सभी", "सर्व", "All"),
    GOVERNMENT("सरकारी", "सरकारी", "Govt"),
    PRIVATE("प्राइवेट", "खाजगी", "Private")
}

data class NearbyCarePlace(
    val id: String,
    val name: String,
    val category: CarePlaceCategory,
    val sector: CareSectorFilter,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val isOpenNow: Boolean? = null,
    val rating: Double? = null,
    val sourceLabel: String = "OpenStreetMap",
    val pinCode: String? = null
)

sealed class CareOutcome {
    abstract val title: BilingualText
    abstract val badge: BilingualText
    abstract val whatToDo: BilingualText
    abstract val whenToAct: BilingualText
    abstract val whereToGo: BilingualText
    abstract val spokenFullSummary: String
    abstract val simpleTeachBackQuestion: BilingualText

    data class RoutineFacility(
        val facility: HealthFacility,
        override val title: BilingualText,
        override val badge: BilingualText,
        override val whatToDo: BilingualText,
        override val whenToAct: BilingualText,
        override val whereToGo: BilingualText,
        override val spokenFullSummary: String,
        override val simpleTeachBackQuestion: BilingualText
    ) : CareOutcome()

    data class UrgentEscalation(
        val triggerQuestion: TriageQuestionId,
        val emergencyNote: BilingualText,
        override val title: BilingualText,
        override val badge: BilingualText,
        override val whatToDo: BilingualText,
        override val whenToAct: BilingualText,
        override val whereToGo: BilingualText,
        override val spokenFullSummary: String,
        override val simpleTeachBackQuestion: BilingualText
    ) : CareOutcome()

    data class UnclearSafetyEscalation(
        val unresolvedQuestion: TriageQuestionId,
        val unresolvedReason: BilingualText,
        override val title: BilingualText,
        override val badge: BilingualText,
        override val whatToDo: BilingualText,
        override val whenToAct: BilingualText,
        override val whereToGo: BilingualText,
        override val spokenFullSummary: String,
        override val simpleTeachBackQuestion: BilingualText
    ) : CareOutcome()
}

sealed class SessionStage {
    data object Welcome : SessionStage()
    data object CaptureConcern : SessionStage()
    data object ConfirmConcern : SessionStage()
    data class TriageQuestion(val questionIndex: Int) : SessionStage()
    data object CaptureLocation : SessionStage()
    data object ConfirmLocation : SessionStage()
    data object OutcomeSummary : SessionStage()
    data object TeachBack : SessionStage()
    data object SessionComplete : SessionStage()
    data object NearbyCareMap : SessionStage()
    data object LiveCompanion : SessionStage()
}

enum class CompanionMood {
    WARM,
    CARING,
    URGENT,
    REASSURING
}

enum class CompanionUrgency {
    ROUTINE,
    SEE_DOCTOR_TODAY,
    EMERGENCY_108
}

enum class VoiceStatus {
    IDLE,
    SPEAKING,
    LISTENING,
    ERROR
}

data class TeachBackCheckItem(
    val id: String,
    val label: BilingualText,
    val matched: Boolean,
    val simpleReminder: BilingualText
)

data class TeachBackState(
    val capturedUtterance: String = "",
    val items: List<TeachBackCheckItem> = emptyList(),
    val isEvaluated: Boolean = false,
    val allUnderstood: Boolean = false,
    val missedReminder: BilingualText? = null
)

data class ConfirmedFactChip(
    val key: String,
    val label: BilingualText,
    val isWarning: Boolean = false
)

enum class ConversationSpeaker {
    ASSISTANT,
    CAREGIVER
}

data class ConversationMessage(
    val id: String,
    val speaker: ConversationSpeaker,
    val text: BilingualText,
    val stepLabel: String? = null,
    val mood: CompanionMood = CompanionMood.WARM,
    val urgency: CompanionUrgency = CompanionUrgency.ROUTINE,
    val suggestCareMapCategory: CarePlaceCategory? = null
)

data class SehatSaathiUiState(
    val splashPhase: SplashPhase = SplashPhase.BRAND_REVEAL,
    val language: AppLanguage = AppLanguage.HINDI,
    val userGender: UserGender = UserGender.UNKNOWN,
    val voiceProfile: IndianVoiceProfile = IndianVoiceProfile.resolveDefaultForUser(UserGender.UNKNOWN),
    val activeVoiceModelLabel: String = "Indian Voice • hi-IN",
    val isIndianVoiceVerified: Boolean = false,
    val stage: SessionStage = SessionStage.Welcome,
    val concernFacts: ConcernFacts = ConcernFacts(),
    val isEditingConcern: Boolean = false,
    val triageAnswers: Map<TriageQuestionId, TriageAnswer> = emptyMap(),
    val pendingLocationInput: String = "",
    val locationNotFound: Boolean = false,
    val matchedFacility: HealthFacility? = null,
    val outcome: CareOutcome? = null,
    val teachBackState: TeachBackState = TeachBackState(),
    val voiceStatus: VoiceStatus = VoiceStatus.IDLE,
    val micInputLevel: Float = 0f,
    val partialTranscript: String = "",
    val lastHeardText: String = "",
    val statusBannerMessage: BilingualText? = null,
    val isSlowPlayback: Boolean = false,
    val isTtsAvailable: Boolean = true,
    val isRecognitionPausedForSpeech: Boolean = false,
    val micPermissionGranted: Boolean = false,
    val isSpeechRecognizerAvailable: Boolean = true,
    val failedVoiceAttempts: Int = 0,
    val manualFallbackExpanded: Boolean = false,
    val textInputDraft: String = "",
    val privacyClearedNotice: Boolean = false,
    val conversationHistory: List<ConversationMessage> = emptyList(),
    val locationPermissionGranted: Boolean = false,
    val isDetectingLocation: Boolean = false,
    val detectedCity: String? = null,
    val detectedState: String? = null,
    val nearestSuggestedFacility: HealthFacility? = null,
    val nearestDistanceKm: Double? = null,
    val locationStatusMessage: BilingualText? = null,
    val mapCenterLat: Double = 18.5204,
    val mapCenterLng: Double = 73.8567,
    val nearbyCarePlaces: List<NearbyCarePlace> = emptyList(),
    val isLoadingNearbyPlaces: Boolean = false,
    val selectedCategoryFilter: CarePlaceCategory = CarePlaceCategory.ALL,
    val selectedSectorFilter: CareSectorFilter = CareSectorFilter.ALL,
    val selectedMapPlaceId: String? = null,
    val is3DMapEnabled: Boolean = true,
    val isSatelliteMapLayer: Boolean = false,
    val mapErrorMessage: BilingualText? = null,
    val isCompanionThinking: Boolean = false,
    val companionMood: CompanionMood = CompanionMood.WARM,
    val companionUrgency: CompanionUrgency = CompanionUrgency.ROUTINE,
    val companionQuickReplies: List<String> = emptyList(),
    val isHandsFreeVoiceMode: Boolean = true,
    val companionErrorMessage: String? = null,
    val lastCompanionPromptForRetry: String? = null
) {
    val isVoiceBlocked: Boolean
        get() = !isSpeechRecognizerAvailable

    val shouldShowFallbackControls: Boolean
        get() = isVoiceBlocked || failedVoiceAttempts >= 2 || manualFallbackExpanded
}
