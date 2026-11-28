package com.ameetpandey.sehatsaathi.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.IndianVoiceProfile
import com.ameetpandey.sehatsaathi.model.VoiceStatus
import java.util.Locale
import java.util.UUID

enum class SpeechFailureReason {
    NO_SPEECH,
    NO_MATCH,
    INSUFFICIENT_PERMISSIONS,
    UNAVAILABLE,
    OTHER_ERROR
}

interface VoiceControllerCallbacks {
    fun onVoiceStatusChanged(status: VoiceStatus)
    fun onTtsAvailabilityChanged(available: Boolean)
    fun onActiveVoiceChanged(voiceLabel: String, isIndianLocaleMatched: Boolean)
    fun onSpeechStarted()
    fun onSpeechFinished()
    fun onAudioLevelChanged(normalizedLevel: Float)
    fun onPartialTranscript(partial: String)
    fun onFinalTranscript(transcript: String)
    fun onSpeechError(reason: SpeechFailureReason)
}

interface VoiceEngine {
    val isRecognitionAvailable: Boolean
    val isTtsAvailable: Boolean
    fun setCallbacks(callbacks: VoiceControllerCallbacks?)
    fun warmUpVoiceProfile(language: AppLanguage, voiceProfile: IndianVoiceProfile)
    fun speak(
        text: String,
        language: AppLanguage,
        isSlow: Boolean,
        voiceProfile: IndianVoiceProfile = IndianVoiceProfile.INDIAN_FEMALE
    )
    fun stopSpeaking()
    fun startListening(language: AppLanguage)
    fun stopListening()
    fun release()
}

/**
 * Coordinates Android TextToSpeech (Hindi hi-IN / Marathi mr-IN) and SpeechRecognizer
 * inside the ViewModel in strict half-duplex mode:
 * - Calling speak() immediately pauses/cancels any active SpeechRecognizer session so the
 *   assistant never transcribes its own spoken reply.
 * - UtteranceProgressListener callbacks notify the ViewModel on speech start/finish so
 *   recognition pause state stays accurately synchronized, including when TTS is unavailable.
 * - Calling startListening() immediately stops any ongoing TTS playback before opening the mic.
 */
class AndroidVoiceController(
    context: Context
) : VoiceEngine {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var callbacks: VoiceControllerCallbacks? = null

    private data class PendingSpeechRequest(
        val text: String,
        val language: AppLanguage,
        val isSlow: Boolean,
        val voiceProfile: IndianVoiceProfile
    )

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var ttsInitFailed = false
    private var isCurrentlySpeaking = false
    private var activeFinalUtteranceId: String? = null
    private var pendingSpeak: PendingSpeechRequest? = null
    private var activeLanguage: AppLanguage = AppLanguage.HINDI
    private var activeVoiceProfile: IndianVoiceProfile = IndianVoiceProfile.INDIAN_FEMALE

    private var speechRecognizer: SpeechRecognizer? = null
    private var isCurrentlyListening = false

    override val isRecognitionAvailable: Boolean
        get() = try {
            SpeechRecognizer.isRecognitionAvailable(appContext)
        } catch (_: Exception) {
            false
        }

    override val isTtsAvailable: Boolean
        get() = !ttsInitFailed

    init {
        initTextToSpeech(preferGoogleIndianEngine = true)
    }

    override fun setCallbacks(callbacks: VoiceControllerCallbacks?) {
        this.callbacks = callbacks
        if (isTtsReady) {
            tts?.let { configureTtsLocaleAndVoice(it, activeLanguage, activeVoiceProfile) }
        }
    }

    override fun warmUpVoiceProfile(language: AppLanguage, voiceProfile: IndianVoiceProfile) {
        activeLanguage = language
        activeVoiceProfile = voiceProfile
        mainHandler.post {
            val engine = tts
            if (isTtsReady && engine != null) {
                configureTtsLocaleAndVoice(engine, language, voiceProfile)
            }
        }
    }

    private fun initTextToSpeech(preferGoogleIndianEngine: Boolean) {
        val listener = TextToSpeech.OnInitListener { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    isTtsReady = true
                    ttsInitFailed = false
                    callbacks?.onTtsAvailabilityChanged(true)
                    tts?.let { engine ->
                        attachUtteranceListener(engine)
                        configureTtsLocaleAndVoice(engine, activeLanguage, activeVoiceProfile)
                    }
                    pendingSpeak?.let { request ->
                        pendingSpeak = null
                        speak(request.text, request.language, request.isSlow, request.voiceProfile)
                    }
                } else if (preferGoogleIndianEngine) {
                    // Gracefully fall back to the default system TTS engine if Google Speech Services isn't installed
                    try {
                        tts?.shutdown()
                    } catch (_: Exception) {
                        // Ignore cleanup error
                    }
                    tts = null
                    initTextToSpeech(preferGoogleIndianEngine = false)
                } else {
                    isTtsReady = false
                    ttsInitFailed = true
                    isCurrentlySpeaking = false
                    pendingSpeak = null
                    callbacks?.onTtsAvailabilityChanged(false)
                    callbacks?.onSpeechFinished()
                    if (!isCurrentlyListening) {
                        callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
                    }
                }
            }
        }

        try {
            tts = if (preferGoogleIndianEngine) {
                TextToSpeech(appContext, listener, GOOGLE_TTS_PACKAGE)
            } else {
                TextToSpeech(appContext, listener)
            }
        } catch (_: Exception) {
            if (preferGoogleIndianEngine) {
                initTextToSpeech(preferGoogleIndianEngine = false)
            } else {
                isTtsReady = false
                ttsInitFailed = true
                isCurrentlySpeaking = false
                callbacks?.onTtsAvailabilityChanged(false)
                callbacks?.onSpeechFinished()
            }
        }
    }

    private fun attachUtteranceListener(engine: TextToSpeech) {
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post {
                    if (!isCurrentlySpeaking) {
                        isCurrentlySpeaking = true
                        stopListeningInternal(resetStatus = false)
                        callbacks?.onSpeechStarted()
                        callbacks?.onVoiceStatusChanged(VoiceStatus.SPEAKING)
                    }
                }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    val finalId = activeFinalUtteranceId
                    if (finalId != null && utteranceId != null && utteranceId != finalId) {
                        // Intermediate sentence chunk finished; wait for final chunk before signaling completion
                        return@post
                    }
                    activeFinalUtteranceId = null
                    isCurrentlySpeaking = false
                    callbacks?.onSpeechFinished()
                    if (!isCurrentlyListening) {
                        callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    activeFinalUtteranceId = null
                    isCurrentlySpeaking = false
                    callbacks?.onSpeechFinished()
                    if (!isCurrentlyListening) {
                        callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
                    }
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                mainHandler.post {
                    activeFinalUtteranceId = null
                    isCurrentlySpeaking = false
                    callbacks?.onSpeechFinished()
                    if (!isCurrentlyListening) {
                        callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
                    }
                }
            }
        })
    }

    /**
     * Ranks installed Android TTS voices to pick the most realistic, high-quality Indian voice
     * (preferring Google's hi-IN / mr-IN neural & enhanced voices matched to the chosen persona).
     */
    private fun configureTtsLocaleAndVoice(
        engine: TextToSpeech,
        language: AppLanguage,
        voiceProfile: IndianVoiceProfile
    ) {
        val targetLocale = Locale.forLanguageTag(language.localeTag)
        var resolvedLabel = "Indian Voice • ${language.localeTag}"
        var matchedIndianLocale = false

        try {
            val availableVoices = engine.voices
                ?.filter { voice ->
                    val features = voice.features ?: emptySet()
                    !features.contains("notInstalled")
                }
                .orEmpty()

            val bestVoice = availableVoices
                .mapNotNull { voice ->
                    val score = scoreIndianVoice(voice, targetLocale, voiceProfile)
                    if (score > 0) voice to score else null
                }
                .maxByOrNull { it.second }
                ?.first

            if (bestVoice != null) {
                engine.voice = bestVoice
                val localeCode = bestVoice.locale.toLanguageTag().ifBlank { language.localeTag }
                val qualityTag = when {
                    bestVoice.quality >= Voice.QUALITY_VERY_HIGH -> "HD Neural"
                    bestVoice.quality >= Voice.QUALITY_HIGH -> "Natural HD"
                    else -> "Indian"
                }
                matchedIndianLocale = bestVoice.locale.country.equals("IN", ignoreCase = true) ||
                    bestVoice.locale.language.equals("hi", ignoreCase = true) ||
                    bestVoice.locale.language.equals("mr", ignoreCase = true)
                resolvedLabel = "$qualityTag • $localeCode"
                callbacks?.onActiveVoiceChanged(resolvedLabel, matchedIndianLocale)
                return
            }
        } catch (_: Exception) {
            // Fall through to standard locale assignment
        }

        val result = engine.setLanguage(targetLocale)
        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
            matchedIndianLocale = true
            resolvedLabel = "Indian Voice • ${language.localeTag}"
        } else {
            val hindiFallback = engine.setLanguage(Locale.forLanguageTag("hi-IN"))
            if (hindiFallback != TextToSpeech.LANG_MISSING_DATA && hindiFallback != TextToSpeech.LANG_NOT_SUPPORTED) {
                matchedIndianLocale = true
                resolvedLabel = "Indian Voice • hi-IN"
            } else {
                val indianEnglish = engine.setLanguage(Locale.forLanguageTag("en-IN"))
                if (indianEnglish != TextToSpeech.LANG_MISSING_DATA && indianEnglish != TextToSpeech.LANG_NOT_SUPPORTED) {
                    matchedIndianLocale = true
                    resolvedLabel = "Indian Voice • en-IN"
                } else {
                    engine.setLanguage(Locale.getDefault())
                    matchedIndianLocale = false
                    resolvedLabel = "System Voice"
                }
            }
        }
        callbacks?.onActiveVoiceChanged(resolvedLabel, matchedIndianLocale)
    }

    private fun scoreIndianVoice(
        voice: Voice,
        targetLocale: Locale,
        profile: IndianVoiceProfile
    ): Int {
        val lang = voice.locale.language.lowercase(Locale.US)
        val country = voice.locale.country.uppercase(Locale.US)
        val targetLang = targetLocale.language.lowercase(Locale.US)
        val nameLower = voice.name.lowercase(Locale.US)

        // Base locale match score
        var score = when {
            lang == targetLang && country == "IN" -> 1000
            lang == targetLang -> 720
            lang == "hi" && country == "IN" -> 460
            lang == "en" && country == "IN" -> 260
            else -> return 0
        }

        // Strongly reward realistic neural / high-quality Indian voices over robotic legacy voices
        score += when {
            voice.quality >= Voice.QUALITY_VERY_HIGH -> 260
            voice.quality >= Voice.QUALITY_HIGH -> 190
            voice.quality >= Voice.QUALITY_NORMAL -> 80
            else -> 10
        }

        // Prefer low-latency local HD voices when equal, while still allowing high-quality network neural voices
        if (!voice.isNetworkConnectionRequired) {
            score += 65
        } else if (voice.quality >= Voice.QUALITY_HIGH) {
            score += 45
        }

        // Match persona timbre against known Google Indian TTS voice identifiers
        val femaleHints = listOf("hia", "hid", "hie", "mrf", "mra", "ena", "enc", "female", "woman", "-f-")
        val maleHints = listOf("hib", "hic", "cfn", "mrm", "mrb", "end", "ene", "male", "man", "-m-")
        val matchesFemale = femaleHints.any { nameLower.contains(it) }
        val matchesMale = maleHints.any { nameLower.contains(it) }

        if (profile.prefersFemale && matchesFemale) {
            score += 95
        } else if (!profile.prefersFemale && matchesMale) {
            score += 95
        } else if (profile.prefersFemale && matchesMale) {
            score -= 30
        } else if (!profile.prefersFemale && matchesFemale) {
            score -= 30
        }

        return score
    }

    /**
     * Shapes clinical text for natural Indian Hindi/Marathi TTS phrasing so numbers, acronyms,
     * and 6-digit PIN codes sound warm, clear, and culturally authentic.
     * Any 6-digit PIN code (e.g. 444444 or 411 001) is spelled strictly digit-by-digit
     * ("चार, चार, चार, चार, चार, चार") rather than total-count numbering.
     */
    private fun formatNaturalIndianSpeech(rawText: String, language: AppLanguage): String {
        val emergencyWord = if (language == AppLanguage.HINDI) "एक सौ आठ" else "एकशे आठ"
        val hoursWord = if (language == AppLanguage.HINDI) "चौबीस घंटे" else "चोवीस तास"
        val withSpelledPins = PIN_CODE_REGEX.replace(rawText) { match ->
            spellDigitsOneByOne(match.value, language)
        }
        return withSpelledPins
            .replace("24x7", hoursWord, ignoreCase = true)
            .replace("24×7", hoursWord, ignoreCase = true)
            .replace("108", emergencyWord)
            .replace("१०८", emergencyWord)
            .replace("OPD", "ओ पी डी", ignoreCase = true)
            .replace("PHC", "पी एच सी", ignoreCase = true)
            .replace("CHC", "सी एच सी", ignoreCase = true)
            .replace("•", "। ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun spellDigitsOneByOne(rawDigits: String, language: AppLanguage): String {
        val digitWords = if (language == AppLanguage.HINDI) {
            arrayOf("शून्य", "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ")
        } else {
            arrayOf("शून्य", "एक", "दोन", "तीन", "चार", "पाच", "सहा", "सात", "आठ", "नऊ")
        }
        return rawDigits
            .mapNotNull { ch ->
                when (ch) {
                    in '0'..'9' -> digitWords[ch - '0']
                    in '०'..'९' -> digitWords[ch - '०']
                    else -> null
                }
            }
            .joinToString(", ")
    }

    override fun speak(
        text: String,
        language: AppLanguage,
        isSlow: Boolean,
        voiceProfile: IndianVoiceProfile
    ) {
        if (text.isBlank()) return
        activeLanguage = language
        activeVoiceProfile = voiceProfile
        mainHandler.post {
            // Always pause/stop active SpeechRecognizer before speaking to prevent feedback loops
            stopListeningInternal(resetStatus = false)

            if (ttsInitFailed) {
                isCurrentlySpeaking = false
                callbacks?.onSpeechFinished()
                callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
                return@post
            }

            val engine = tts
            if (!isTtsReady || engine == null) {
                pendingSpeak = PendingSpeechRequest(text, language, isSlow, voiceProfile)
                return@post
            }

            configureTtsLocaleAndVoice(engine, language, voiceProfile)
            engine.setSpeechRate(if (isSlow) voiceProfile.slowRate else voiceProfile.normalRate)
            engine.setPitch(voiceProfile.pitch)

            val spokenPhrase = formatNaturalIndianSpeech(text, language)
            val sentences = spokenPhrase
                .split(Regex("(?<=[।.?!])\\s+"))
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .ifEmpty { listOf(spokenPhrase) }

            val batchId = UUID.randomUUID().toString()
            val finalUtteranceId = "sehat_${batchId}_end"
            activeFinalUtteranceId = finalUtteranceId
            isCurrentlySpeaking = true
            callbacks?.onSpeechStarted()
            callbacks?.onVoiceStatusChanged(VoiceStatus.SPEAKING)

            var speakResult = TextToSpeech.SUCCESS
            sentences.forEachIndexed { index, sentence ->
                val isFirst = index == 0
                val isLast = index == sentences.lastIndex
                val queueMode = if (isFirst) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val uttId = if (isLast) finalUtteranceId else "sehat_${batchId}_$index"
                val result = engine.speak(sentence, queueMode, null, uttId)
                if (result == TextToSpeech.ERROR) {
                    speakResult = TextToSpeech.ERROR
                }
                if (!isLast && result != TextToSpeech.ERROR) {
                    // Brief natural conversational breath between sentences
                    engine.playSilentUtterance(165L, TextToSpeech.QUEUE_ADD, "sehat_${batchId}_pause_$index")
                }
            }

            if (speakResult == TextToSpeech.ERROR) {
                activeFinalUtteranceId = null
                isCurrentlySpeaking = false
                callbacks?.onSpeechFinished()
                callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
            }
        }
    }

    override fun stopSpeaking() {
        mainHandler.post {
            pendingSpeak = null
            activeFinalUtteranceId = null
            val wasSpeaking = isCurrentlySpeaking
            isCurrentlySpeaking = false
            try {
                tts?.stop()
            } catch (_: Exception) {
                // Ignore TTS stop error
            }
            if (wasSpeaking) {
                callbacks?.onSpeechFinished()
            }
            if (!isCurrentlyListening) {
                callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
            }
        }
    }

    override fun startListening(language: AppLanguage) {
        mainHandler.post {
            // Stop ongoing assistant TTS before opening microphone
            pendingSpeak = null
            val wasSpeaking = isCurrentlySpeaking
            isCurrentlySpeaking = false
            try {
                tts?.stop()
            } catch (_: Exception) {
                // Ignore
            }
            if (wasSpeaking) {
                callbacks?.onSpeechFinished()
            }

            if (!isRecognitionAvailable) {
                callbacks?.onVoiceStatusChanged(VoiceStatus.ERROR)
                callbacks?.onSpeechError(SpeechFailureReason.UNAVAILABLE)
                return@post
            }

            try {
                if (speechRecognizer == null) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                        setRecognitionListener(createListener())
                    }
                }

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.localeTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.localeTag)
                    putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
                }

                isCurrentlyListening = true
                callbacks?.onVoiceStatusChanged(VoiceStatus.LISTENING)
                speechRecognizer?.startListening(intent)
            } catch (_: SecurityException) {
                isCurrentlyListening = false
                callbacks?.onVoiceStatusChanged(VoiceStatus.ERROR)
                callbacks?.onSpeechError(SpeechFailureReason.INSUFFICIENT_PERMISSIONS)
            } catch (_: Exception) {
                isCurrentlyListening = false
                callbacks?.onVoiceStatusChanged(VoiceStatus.ERROR)
                callbacks?.onSpeechError(SpeechFailureReason.UNAVAILABLE)
            }
        }
    }

    override fun stopListening() {
        mainHandler.post {
            stopListeningInternal(resetStatus = true)
        }
    }

    private fun stopListeningInternal(resetStatus: Boolean) {
        if (isCurrentlyListening) {
            isCurrentlyListening = false
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
            } catch (_: Exception) {
                // Ignore recognizer cancel race
            }
        }
        callbacks?.onAudioLevelChanged(0f)
        if (resetStatus && !isCurrentlySpeaking) {
            callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
        }
    }

    private fun createListener(): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            if (!isCurrentlySpeaking) {
                callbacks?.onVoiceStatusChanged(VoiceStatus.LISTENING)
            }
        }

        override fun onBeginningOfSpeech() = Unit

        override fun onRmsChanged(rmsdB: Float) {
            if (isCurrentlySpeaking || !isCurrentlyListening) return
            // Android SpeechRecognizer typically reports roughly -2 dB (quiet) to +10 dB (loud speech)
            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            callbacks?.onAudioLevelChanged(normalized)
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            isCurrentlyListening = false
            callbacks?.onAudioLevelChanged(0f)
        }

        override fun onError(error: Int) {
            isCurrentlyListening = false
            callbacks?.onAudioLevelChanged(0f)
            if (isCurrentlySpeaking) return

            val reason = when (error) {
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> SpeechFailureReason.NO_SPEECH
                SpeechRecognizer.ERROR_NO_MATCH -> SpeechFailureReason.NO_MATCH
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> SpeechFailureReason.INSUFFICIENT_PERMISSIONS
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                SpeechRecognizer.ERROR_CLIENT -> SpeechFailureReason.OTHER_ERROR
                else -> SpeechFailureReason.OTHER_ERROR
            }
            callbacks?.onVoiceStatusChanged(VoiceStatus.ERROR)
            callbacks?.onSpeechError(reason)
        }

        override fun onResults(results: Bundle?) {
            isCurrentlyListening = false
            callbacks?.onAudioLevelChanged(0f)
            if (isCurrentlySpeaking) return

            callbacks?.onVoiceStatusChanged(VoiceStatus.IDLE)
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val best = matches?.firstOrNull()?.trim().orEmpty()
            if (best.isBlank()) {
                callbacks?.onSpeechError(SpeechFailureReason.NO_MATCH)
            } else {
                callbacks?.onFinalTranscript(best)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            if (isCurrentlySpeaking) return
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                .orEmpty()
            if (partial.isNotBlank()) {
                callbacks?.onPartialTranscript(partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    override fun release() {
        callbacks = null
        mainHandler.post {
            stopListeningInternal(resetStatus = false)
            try {
                speechRecognizer?.destroy()
            } catch (_: Exception) {
                // Ignore
            }
            speechRecognizer = null
            try {
                tts?.stop()
                tts?.shutdown()
            } catch (_: Exception) {
                // Ignore
            }
            tts = null
            isTtsReady = false
            isCurrentlySpeaking = false
        }
    }
    companion object {
        private const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"
        private val PIN_CODE_REGEX = Regex("(?<![0-9०-९])[0-9०-९]{3}\\s?[0-9०-९]{3}(?![0-9०-९])")
    }
}

class NoOpVoiceEngine : VoiceEngine {
    override val isRecognitionAvailable: Boolean = true
    override val isTtsAvailable: Boolean = true
    override fun setCallbacks(callbacks: VoiceControllerCallbacks?) = Unit
    override fun warmUpVoiceProfile(language: AppLanguage, voiceProfile: IndianVoiceProfile) = Unit
    override fun speak(
        text: String,
        language: AppLanguage,
        isSlow: Boolean,
        voiceProfile: IndianVoiceProfile
    ) = Unit
    override fun stopSpeaking() = Unit
    override fun startListening(language: AppLanguage) = Unit
    override fun stopListening() = Unit
    override fun release() = Unit
}
