package com.ameetpandey.sehatsaathi.domain

import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.BilingualText
import com.ameetpandey.sehatsaathi.model.CareOutcome
import com.ameetpandey.sehatsaathi.model.ConcernFacts
import com.ameetpandey.sehatsaathi.model.FeverDuration
import com.ameetpandey.sehatsaathi.model.PatientRelation
import com.ameetpandey.sehatsaathi.model.TeachBackCheckItem
import com.ameetpandey.sehatsaathi.model.TeachBackState
import com.ameetpandey.sehatsaathi.model.TriageAnswer
import com.ameetpandey.sehatsaathi.model.TriageQuestionId

enum class ConfirmationIntent {
    CONFIRMED,
    CORRECT,
    UNCLEAR
}

data class ParsedConcernResult(
    val facts: ConcernFacts,
    val recognizedSomething: Boolean
)

object BilingualNluParser {

    fun normalize(raw: String): String {
        val convertedDigits = buildString {
            for (ch in raw) {
                when (ch) {
                    in '०'..'९' -> append(('0'.code + (ch.code - '०'.code)).toChar())
                    else -> append(ch)
                }
            }
        }
        return convertedDigits
            .lowercase()
            .replace(Regex("[,।.?!;:]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun detectLanguageChoice(raw: String): AppLanguage? {
        val text = normalize(raw)
        if (text.isBlank()) return null
        val marathiTokens = listOf("marathi", "मराठी", "marati", "aai", "आई", "taap", "ताप", "aahe", "आहे")
        val hindiTokens = listOf("hindi", "हिन्दी", "हिंदी", "hindustani", "bukhar", "बुखार")
        return when {
            marathiTokens.any { text.contains(it) } -> AppLanguage.MARATHI
            hindiTokens.any { text.contains(it) } -> AppLanguage.HINDI
            else -> null
        }
    }

    fun parseConcern(raw: String): ParsedConcernResult {
        val text = normalize(raw)
        if (text.length < 3) {
            return ParsedConcernResult(
                facts = ConcernFacts(rawTranscript = raw.trim()),
                recognizedSomething = false
            )
        }

        val relation = when {
            containsAny(text, listOf("maa", "ma ", "mummy", "mother", "mom", "माँ", "मां", "मम्मी", "aai", "आई", "mata", "माता")) ->
                PatientRelation.MOTHER
            containsAny(text, listOf("papa", "pitaji", "pita", "father", "dad", "baba", "vadil", "पिता", "पापा", "बाबा", "वडील", "वडिलांना", "अब्बा")) ->
                PatientRelation.FATHER
            containsAny(text, listOf("mujhe", "mujhko", "mera", "meri", "mala", "majha", "myself", "self", "मुझे", "मेरा", "मला", "स्वतः", "खुद", "main ")) ->
                PatientRelation.SELF
            containsAny(text, listOf("pati", "patni", "husband", "wife", "navra", "bayko", "पति", "पत्नी", "नवरा", "बायको", "जोडीदार")) ->
                PatientRelation.SPOUSE
            else -> PatientRelation.ADULT_FAMILY
        }

        val hasFever = containsAny(
            text,
            listOf(
                "fever", "bukhar", "bukhaar", "taap", "tap", "temp", "temperature", "garam", "badan garam",
                "बुखार", "बुख़ार", "ताप", "ज्वर", "अंग गरम", "शरीर गरम", "ठंड लग", "थंडी"
            )
        )

        val duration = when {
            containsAny(
                text,
                listOf(
                    "3 din", "teen din", "char din", "4 din", "5 din", "paanch din", "hafte", "hafta",
                    "3 days", "three days", "four days", "3 divas", "teen divas", "तीन दिन", "चार दिन",
                    "तीन दिवसां", "३ दिवस", "३+ दिवस", "char divas", "kai din", "bahut din"
                )
            ) -> FeverDuration.THREE_OR_MORE_DAYS
            containsAny(
                text,
                listOf("2 din", "do din", "two days", "2 days", "don divas", "दो दिन", "दोन दिवस", "दोन दिवसां", "२ दिवस", "parso", "परसों")
            ) -> FeverDuration.TWO_DAYS
            containsAny(
                text,
                listOf(
                    "kal raat", "kal rat", "kalpasun", "kal pasun", "kal ratri", "last night", "yesterday",
                    "कल रात", "काल रात्री", "कालपासून", "काल पासून", "kal se", "कल से", "raat se", "रात्रीपासून"
                )
            ) -> FeverDuration.SINCE_LAST_NIGHT
            containsAny(
                text,
                listOf("aaj", "today", "subah", "sakali", "morning", "abhi", "आज", "सुबह", "सकाळी", "आत्ता")
            ) -> FeverDuration.TODAY
            else -> FeverDuration.UNSPECIFIED
        }

        val hasAnySymptomOrContext = hasFever ||
            relation != PatientRelation.ADULT_FAMILY ||
            duration != FeverDuration.UNSPECIFIED ||
            containsAny(text, listOf("bimar", "beemar", "tabiyat", "tabiyet", "tras", "takleef", "बीमार", "तबीयत", "त्रास", "आजारी"))

        return ParsedConcernResult(
            facts = ConcernFacts(
                relation = relation,
                hasFeverMention = true,
                duration = duration,
                rawTranscript = raw.trim(),
                isConfirmed = false
            ),
            recognizedSomething = hasAnySymptomOrContext
        )
    }

    fun parseConfirmation(raw: String): ConfirmationIntent {
        val text = normalize(raw)
        if (text.isBlank()) return ConfirmationIntent.UNCLEAR

        val rejectPhrases = listOf(
            "nahi", "nahin", "no", "galat", "wrong", "badlo", "change", "correct", "chuk", "chukich",
            "नहीं", "नाही", "गलत", "चुकीचे", "बदल"
        )
        val confirmPhrases = listOf(
            "haan", "han", "ha", "ji", "yes", "sahi", "theek", "thik", "right", "ok", "okay",
            "ho", "hoy", "barobar", "barober", "correct", "हाँ", "हां", "जी", "सही", "ठीक", "हो", "होय", "बरोबर"
        )

        // Check reject first if explicitly negating (e.g., "nahi galat hai")
        return when {
            rejectPhrases.any { containsTokenOrPhrase(text, it) } -> ConfirmationIntent.CORRECT
            confirmPhrases.any { containsTokenOrPhrase(text, it) } -> ConfirmationIntent.CONFIRMED
            else -> ConfirmationIntent.UNCLEAR
        }
    }

    /**
     * Safety-critical tri-state parser.
     * IMPORTANT: Checks UNKNOWN / uncertainty phrases BEFORE generic NO phrases so
     * "pata nahi" / "mahit nahi" / "samajh nahi" NEVER silently parse as NO.
     */
    fun parseTriageAnswer(raw: String, questionId: TriageQuestionId): TriageAnswer? {
        val text = normalize(raw)
        if (text.isBlank()) return null

        val unknownPhrases = listOf(
            "pata nahi", "pata nahin", "malum nahi", "maalum nahi", "mahit nahi", "maahit nahi",
            "not sure", "unsure", "don't know", "dont know", "unknown", "samajh nahi", "samjat nahi",
            "nakki nahi", "pakka nahi", "shayad", "kadachit", "maybe", "confused",
            "पता नहीं", "मालूम नहीं", "माहीत नाही", "माहित नाही", "समझ नहीं", "नक्की नाही", "कदाचित", "शायद"
        )
        if (unknownPhrases.any { text.contains(it) }) {
            return TriageAnswer.UNKNOWN
        }

        // Check explicit symptom mentions that imply YES for safety-critical questions
        val explicitUrgentSymptom = when (questionId) {
            TriageQuestionId.RED_FLAGS -> containsAny(
                text,
                listOf(
                    "saans", "sans", "breathing", "shwas", "dam lag", "behosh", "faint", "chakkar",
                    "chest pain", "seene mein dard", "chhatit", "jhatke", "seizure", "fit", "gondhal",
                    "साँस", "सांस", "श्वास", "बेहोश", "बेशुद्ध", "छातीत", "सीने", "झटके", "दम"
                )
            )
            TriageQuestionId.DURATION_FLUIDS -> containsAny(
                text,
                listOf(
                    "ulti", "vomit", "paani nahi", "pani nahi", "peena mushkil", "pita yet nahi",
                    "3 din", "teen din", "4 din", "char din", "3 divas", "teen divas",
                    "उल्टी", "उलट्या", "पाणी पिता येत नाही", "पानी नहीं पी", "तीन दिन", "३ दिवस"
                )
            )
            TriageQuestionId.HIGH_RISK_ADULT -> containsAny(
                text,
                listOf(
                    "65", "70", "75", "80", "buzurg", "pregnant", "garbh", "garodar", "sugar",
                    "diabetes", "madhumeh", "heart", "dil ki", "kidney", "bp", "blood pressure",
                    "बुज़ुर्ग", "गर्भवती", "गरोदर", "शुगर", "मधुमेह", "किडनी", "हृदय"
                )
            )
        }

        val negativePhrases = listOf(
            "nahi", "nahin", "na", "no", "nope", "bilkul nahi", "aisa kuch nahi", "aasa kahi nahi",
            "koi dikkat nahi", "tras nahi", "nahi aahe", "नहीं", "नाही", "अजिबात नाही", "काही नाही"
        )
        val positivePhrases = listOf(
            "haan", "han", "ha", "ji haan", "yes", "yeah", "ho", "hoy", "aahe", "hai", "dikkat hai", "tras aahe",
            "हाँ", "हां", "हो", "होय", "आहे", "जी हाँ"
        )

        val hasNegative = negativePhrases.any { containsTokenOrPhrase(text, it) }
        val hasPositive = positivePhrases.any { containsTokenOrPhrase(text, it) }

        // Fail-safe: if negative phrase explicitly negates a symptom ("saans ki dikkat nahi hai"), return NO.
        // If explicit symptom is present WITHOUT negation, return YES.
        return when {
            hasNegative && !containsAny(text, listOf("haan", "हाँ", "हां", "yes", "होय")) &&
                !containsAny(text, listOf("paani nahi", "pani nahi", "पाणी पिता येत नाही", "पानी नहीं पी")) ->
                TriageAnswer.NO
            explicitUrgentSymptom -> TriageAnswer.YES
            hasPositive && !hasNegative -> TriageAnswer.YES
            hasNegative -> TriageAnswer.NO
            else -> null
        }
    }

    fun extractLocationQuery(raw: String): String {
        val normalized = normalize(raw)
        if (normalized.isBlank()) return ""

        // Try extracting 6 consecutive digits (even if spoken with spaces like "4 1 3 1 0 2")
        val digitsOnly = normalized.filter { it.isDigit() }
        if (digitsOnly.length == 6) {
            return digitsOnly
        }
        val sixDigitMatch = Regex("\\b\\d{6}\\b").find(normalized)
        if (sixDigitMatch != null) {
            return sixDigitMatch.value
        }

        // Remove common filler words so village name stays clean
        val fillers = listOf(
            "mera gaon", "hamara gaon", "majha gaav", "amcha gaav", "pin code", "pincode", "pin",
            "village", "city", "gaon", "gaav", "hai", "aahe", "मेरा गाँव", "माझे गाव", "पिन कोड", "आहे", "है"
        )
        var cleaned = normalized
        for (filler in fillers) {
            cleaned = cleaned.replace(filler, " ")
        }
        return cleaned.replace(Regex("\\s+"), " ").trim().ifBlank { raw.trim() }
    }

    fun evaluateTeachBack(
        raw: String,
        outcome: CareOutcome,
        lang: AppLanguage
    ): TeachBackState {
        val text = normalize(raw)
        val items = when (outcome) {
            is CareOutcome.RoutineFacility -> {
                val actionMatched = containsAny(
                    text,
                    listOf(
                        "doctor", "jaanch", "check", "dikha", "tapasni", "opd", "parchi", "pavati", "clinic", "hospital",
                        "डॉक्टर", "जाँच", "दिखा", "तपासणी", "ओपीडी", "दवाखाना", "पाणी", "paani", "aaram", "विश्रांती"
                    )
                )
                val timingMatched = containsAny(
                    text,
                    listOf(
                        "aaj", "kal", "subah", "sakali", "opd", "samay", "vel", "24", "8", "9", "morning", "today", "tomorrow",
                        "आज", "कल", "उद्या", "सुबह", "सकाळी", "वेळेत", "समय", "दुपारी"
                    )
                )
                val placeMatched = outcome.facility.searchableVillages.any { text.contains(it.lowercase()) } ||
                    containsAny(
                        text,
                        listOf(
                            "phc", "chc", "kendra", "centre", "center", "hospital", "clinic", "swasthya", "arogya",
                            "केंद्र", "अस्पताल", "रुग्णालय", "दवाखाना", outcome.facility.pinCode
                        )
                    )

                listOf(
                    TeachBackCheckItem(
                        id = "action",
                        label = SehatScriptCatalog.t(
                            lang,
                            BilingualText("क्या करना है (डॉक्टर से जाँच + पानी/आराम)", "What to do (Doctor check + fluids/rest)"),
                            BilingualText("काय करायचे (डॉक्टरांची तपासणी + पाणी/विश्रांती)", "What to do (Doctor check + fluids/rest)")
                        ),
                        matched = actionMatched,
                        simpleReminder = SehatScriptCatalog.t(
                            lang,
                            BilingualText("सरल बात: घर पर पानी और आराम दें, और डॉक्टर से बुखार की जाँच करवाएँ।", "Simple reminder: Give fluids and rest at home, and have a doctor check the fever."),
                            BilingualText("सोपी आठवण: घरी पाणी व विश्रांती द्या, आणि डॉक्टरांकडून तापाची तपासणी करून घ्या.", "Simple reminder: Give fluids and rest at home, and have a doctor check the fever.")
                        )
                    ),
                    TeachBackCheckItem(
                        id = "timing",
                        label = SehatScriptCatalog.t(
                            lang,
                            BilingualText("कब जाना है (अगले OPD समय / 24 घंटे में)", "When to go (Next OPD hours / within 24h)"),
                            BilingualText("कधी जायचे (पुढच्या ओपीडी वेळेत / २४ तासांत)", "When to go (Next OPD hours / within 24h)")
                        ),
                        matched = timingMatched,
                        simpleReminder = SehatScriptCatalog.t(
                            lang,
                            BilingualText("समय याद रखें: अगले खुले OPD समय में जाएँ — ${outcome.facility.opdHours.devanagari}।", "Timing reminder: Go during the next open OPD hours — ${outcome.facility.opdHours.romanized}."),
                            BilingualText("वेळ लक्षात ठेवा: पुढच्या सुरू असलेल्या ओपीडी वेळेत जा — ${outcome.facility.opdHours.devanagari}.", "Timing reminder: Go during the next open OPD hours — ${outcome.facility.opdHours.romanized}.")
                        )
                    ),
                    TeachBackCheckItem(
                        id = "place",
                        label = SehatScriptCatalog.t(
                            lang,
                            BilingualText("कहाँ जाना है (${outcome.facility.name.devanagari})", "Where to go (${outcome.facility.name.romanized})"),
                            BilingualText("कुठे जायचे (${outcome.facility.name.devanagari})", "Where to go (${outcome.facility.name.romanized})")
                        ),
                        matched = placeMatched,
                        simpleReminder = SehatScriptCatalog.t(
                            lang,
                            BilingualText("जगह याद रखें: ${outcome.facility.name.devanagari} (${outcome.facility.landmark.devanagari}) पर जाएँ और काउंटर से OPD पर्ची लें।", "Place reminder: Go to ${outcome.facility.name.romanized} (${outcome.facility.landmark.romanized}) and get an OPD slip."),
                            BilingualText("ठिकाण लक्षात ठेवा: ${outcome.facility.name.devanagari} (${outcome.facility.landmark.devanagari}) येथे जा आणि काउंटरवरून ओपीडी पावती घ्या.", "Place reminder: Go to ${outcome.facility.name.romanized} (${outcome.facility.landmark.romanized}) and get an OPD slip.")
                        )
                    )
                )
            }

            is CareOutcome.UrgentEscalation -> {
                val urgencyMatched = containsAny(
                    text,
                    listOf(
                        "turant", "abhi", "jaldi", "lagech", "aattach", "now", "immediately", "urgent", "deri nahi", "ushir nahi",
                        "तुरंत", "अभी", "जल्दी", "लगेच", "आत्ताच", "त्वरित"
                    )
                )
                val emergencyPlaceMatched = containsAny(
                    text,
                    listOf(
                        "108", "ambulance", "emergency", "hospital", "aspatal", "rugnalay", "chc", "district", "doctor", "tatadi",
                        "१०८", "एम्बुलेंस", "रुग्णवाहिका", "आपातकालीन", "तातडी", "अस्पताल", "रुग्णालय", "डॉक्टर"
                    )
                )
                listOf(
                    TeachBackCheckItem(
                        id = "urgency",
                        label = SehatScriptCatalog.t(
                            lang,
                            BilingualText("कब: अभी तुरंत (इंतज़ार नहीं करना)", "When: Right now (do not wait)"),
                            BilingualText("कधी: आत्ताच लगेच (वाट पाहायची नाही)", "When: Right now (do not wait)")
                        ),
                        matched = urgencyMatched,
                        simpleReminder = SehatScriptCatalog.t(
                            lang,
                            BilingualText("सबसे ज़रूरी: देरी न करें और सुबह या OPD का इंतज़ार न करें — अभी तुरंत कदम उठाएँ।", "Most important: Do not wait for morning or regular OPD — act right now."),
                            BilingualText("सर्वात महत्त्वाचे: उशीर करू नका व ओपीडी उघडण्याची वाट पाहू नका — आत्ताच लगेच जा.", "Most important: Do not wait for morning or regular OPD — act right now.")
                        )
                    ),
                    TeachBackCheckItem(
                        id = "emergency_place",
                        label = SehatScriptCatalog.t(
                            lang,
                            BilingualText("कहाँ: 24x7 आपातकालीन अस्पताल या 108 एम्बुलेंस", "Where: 24x7 Emergency Hospital or 108 Ambulance"),
                            BilingualText("कुठे: २४x७ तातडीचे रुग्णालय किंवा १०८ रुग्णवाहिका", "Where: 24x7 Emergency Hospital or 108 Ambulance")
                        ),
                        matched = emergencyPlaceMatched,
                        simpleReminder = SehatScriptCatalog.t(
                            lang,
                            BilingualText("कहाँ जाएँ: नज़दीकी 24x7 आपातकालीन अस्पताल ले जाएँ, या मदद के लिए तुरंत 108 पर कॉल करें।", "Where to go: Take the patient to the nearest 24x7 emergency hospital, or call 108 right away."),
                            BilingualText("कुठे जावे: जवळच्या २४x७ तातडीच्या रुग्णालयात न्या, किंवा मदतीसाठी लगेच १०८ वर कॉल करा.", "Where to go: Take the patient to the nearest 24x7 emergency hospital, or call 108 right away.")
                        )
                    )
                )
            }

            is CareOutcome.UnclearSafetyEscalation -> {
                val promptCheckMatched = containsAny(
                    text,
                    listOf(
                        "aaj", "jaldi", "turant", "lavkar", "today", "soon", "doctor", "dikha", "jaanch", "tapasni", "kendra", "hospital",
                        "आज", "आजच", "जल्द", "लवकर", "डॉक्टर", "तपासणी", "जाँच", "केंद्र", "अस्पताल"
                    )
                )
                val backup108Matched = containsAny(
                    text,
                    listOf(
                        "108", "emergency", "bigde", "bighad", "ambulance", "hospital", "24", "call",
                        "१०८", "आपातकालीन", "बिगड़", "बिघड", "तातडी", "रुग्णवाहिका", "कॉल"
                    )
                )
                listOf(
                    TeachBackCheckItem(
                        id = "prompt_review",
                        label = SehatScriptCatalog.t(
                            lang,
                            BilingualText("आज ही डॉक्टर / स्वास्थ्य केंद्र में सीधी जाँच", "Direct doctor / health centre check today"),
                            BilingualText("आजच डॉक्टर / आरोग्य केंद्रात थेट तपासणी", "Direct doctor / health centre check today")
                        ),
                        matched = promptCheckMatched,
                        simpleReminder = SehatScriptCatalog.t(
                            lang,
                            BilingualText("सरल बात: एक ज़रूरी सवाल साफ नहीं हो सका, इसलिए आज ही किसी डॉक्टर या स्वास्थ्य केंद्र से जाँच करवाएँ।", "Simple reminder: One critical check remained unclear, so see a doctor or health centre today."),
                            BilingualText("सोपी आठवण: एक महत्त्वाचा प्रश्न स्पष्ट झाला नाही, म्हणून आजच डॉक्टर किंवा आरोग्य केंद्रात तपासणी करून घ्या.", "Simple reminder: One critical check remained unclear, so see a doctor or health centre today.")
                        )
                    ),
                    TeachBackCheckItem(
                        id = "backup_108",
                        label = SehatScriptCatalog.t(
                            lang,
                            BilingualText("हालत बिगड़ने पर तुरंत 108 या 24x7 आपातकालीन मदद", "Call 108 / 24x7 emergency if symptoms worsen"),
                            BilingualText("त्रास वाढल्यास लगेच १०८ किंवा २४x७ तातडीची मदत", "Call 108 / 24x7 emergency if symptoms worsen")
                        ),
                        matched = backup108Matched,
                        simpleReminder = SehatScriptCatalog.t(
                            lang,
                            BilingualText("आपातकालीन सुरक्षा: यदि हालत थोड़ी भी बिगड़े, तो तुरंत 108 पर कॉल करें या 24x7 अस्पताल जाएँ।", "Emergency backup: If symptoms worsen at all, call 108 or go to a 24x7 hospital immediately."),
                            BilingualText("तातडीची सुरक्षा: प्रकृती थोडीही बिघडल्यास लगेच १०८ वर कॉल करा किंवा २४x७ रुग्णालयात जा.", "Emergency backup: If symptoms worsen at all, call 108 or go to a 24x7 hospital immediately.")
                        )
                    )
                )
            }
        }

        val missed = items.filterNot { it.matched }
        val combinedReminder = if (missed.isNotEmpty()) {
            BilingualText(
                devanagari = missed.joinToString(" ") { it.simpleReminder.devanagari },
                romanized = missed.joinToString(" ") { it.simpleReminder.romanized }
            )
        } else null

        return TeachBackState(
            capturedUtterance = raw.trim(),
            items = items,
            isEvaluated = true,
            allUnderstood = missed.isEmpty(),
            missedReminder = combinedReminder
        )
    }

    private fun containsAny(text: String, keywords: List<String>): Boolean =
        keywords.any { text.contains(it) }

    private fun containsTokenOrPhrase(text: String, phrase: String): Boolean {
        if (phrase.contains(" ")) return text.contains(phrase)
        val tokens = text.split(" ")
        return tokens.any { it == phrase } || (phrase.length >= 4 && text.contains(phrase))
    }
}
