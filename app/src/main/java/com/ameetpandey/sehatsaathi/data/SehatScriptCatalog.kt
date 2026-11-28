package com.ameetpandey.sehatsaathi.data

import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.BilingualText
import com.ameetpandey.sehatsaathi.model.CareOutcome
import com.ameetpandey.sehatsaathi.model.ConcernFacts
import com.ameetpandey.sehatsaathi.model.FeverDuration
import com.ameetpandey.sehatsaathi.model.PatientRelation
import com.ameetpandey.sehatsaathi.model.HealthFacility
import com.ameetpandey.sehatsaathi.model.TriageQuestionId
import com.ameetpandey.sehatsaathi.model.TriageQuestionSpec

object SehatScriptCatalog {

    fun t(lang: AppLanguage, hi: BilingualText, mr: BilingualText): BilingualText =
        if (lang == AppLanguage.HINDI) hi else mr

    fun welcomeGreeting(lang: AppLanguage): BilingualText = t(
        lang,
        hi = BilingualText(
            devanagari = "नमस्ते, मैं सेहत साथी हूँ। आप बोलकर बताइए, मैं अगला सही कदम समझने में मदद करूँगा।",
            romanized = "Namaste, main Sehat Saathi hoon. Aap bolkar batayiye, main agla sahi kadam samajhne mein madad karoonga."
        ),
        mr = BilingualText(
            devanagari = "नमस्कार, मी सेहत साथी आहे. तुम्ही बोलून सांगा, पुढचे योग्य पाऊल समजून घ्यायला मी मदत करेन.",
            romanized = "Namaskar, mi Sehat Saathi aahe. Tumhi bolun sanga, pudhche yogya paul samjun ghyayla mi madad karen."
        )
    )

    fun clinicalGuidanceDisclaimer(lang: AppLanguage): BilingualText = t(
        lang,
        hi = BilingualText(
            devanagari = "स्वास्थ्य मार्गदर्शन सूचना — यह ऐप अगले कदम की जानकारी के लिए है, डॉक्टर की जाँच का विकल्प नहीं है। आपात स्थिति में 108 पर कॉल करें।",
            romanized = "Health navigation guidance only — not a medical diagnosis. Always consult a doctor, and call 108 in an emergency."
        ),
        mr = BilingualText(
            devanagari = "आरोग्य मार्गदर्शन सूचना — हे अ‍ॅप पुढच्या पावलाच्या मार्गदर्शनासाठी आहे, डॉक्टरांच्या तपासणीला पर्याय नाही. आपत्कालीन परिस्थितीत १०८ वर कॉल करा.",
            romanized = "Health navigation guidance only — not a medical diagnosis. Always consult a doctor, and call 108 in an emergency."
        )
    )

    fun captureConcernPrompt(lang: AppLanguage): BilingualText = t(
        lang,
        hi = BilingualText(
            devanagari = "घर में किसे तकलीफ़ है और कब से बुखार है? अपनी भाषा में आराम से बताइए।",
            romanized = "Ghar mein kise takleef hai aur kab se bukhar hai? Apni bhasha mein aaram se batayiye."
        ),
        mr = BilingualText(
            devanagari = "घरात कोणाला त्रास होत आहे आणि ताप कधीपासून आहे? तुमच्या भाषेत आरामात सांगा.",
            romanized = "Gharat konala tras hot aahe aani taap kadhipasun aahe? Tumchya bhashet aaramat sanga."
        )
    )

    fun concernReadback(lang: AppLanguage, facts: ConcernFacts): BilingualText {
        return if (lang == AppLanguage.HINDI) {
            val whoDev = when (facts.relation) {
                PatientRelation.MOTHER -> "आपकी माँ को"
                PatientRelation.FATHER -> "आपके पिताजी को"
                PatientRelation.SELF -> "आपको"
                PatientRelation.SPOUSE -> "आपके जीवनसाथी को"
                PatientRelation.ADULT_FAMILY -> "आपके परिवार के वयस्क सदस्य को"
            }
            val whoRom = when (facts.relation) {
                PatientRelation.MOTHER -> "Aapki maa ko"
                PatientRelation.FATHER -> "Aapke pitaji ko"
                PatientRelation.SELF -> "Aapko"
                PatientRelation.SPOUSE -> "Aapke jeevansathi ko"
                PatientRelation.ADULT_FAMILY -> "Aapke parivar ke vayasak sadasya ko"
            }
            val durDev = when (facts.duration) {
                FeverDuration.SINCE_LAST_NIGHT -> "कल रात से"
                FeverDuration.TODAY -> "आज से"
                FeverDuration.TWO_DAYS -> "दो दिन से"
                FeverDuration.THREE_OR_MORE_DAYS -> "तीन या अधिक दिन से"
                FeverDuration.UNSPECIFIED -> "हाल ही से"
            }
            val durRom = when (facts.duration) {
                FeverDuration.SINCE_LAST_NIGHT -> "kal raat se"
                FeverDuration.TODAY -> "aaj se"
                FeverDuration.TWO_DAYS -> "do din se"
                FeverDuration.THREE_OR_MORE_DAYS -> "teen ya adhik din se"
                FeverDuration.UNSPECIFIED -> "haal hi se"
            }
            BilingualText(
                devanagari = "$whoDev $durDev बुखार है, सही समझा?",
                romanized = "$whoRom $durRom bukhar hai, sahi samjha?"
            )
        } else {
            val whoDev = when (facts.relation) {
                PatientRelation.MOTHER -> "तुमच्या आईला"
                PatientRelation.FATHER -> "तुमच्या वडिलांना"
                PatientRelation.SELF -> "तुम्हाला"
                PatientRelation.SPOUSE -> "तुमच्या जोडीदाराला"
                PatientRelation.ADULT_FAMILY -> "तुमच्या घरातील प्रौढ व्यक्तीला"
            }
            val whoRom = when (facts.relation) {
                PatientRelation.MOTHER -> "Tumchya aai la"
                PatientRelation.FATHER -> "Tumchya vadilanna"
                PatientRelation.SELF -> "Tumhala"
                PatientRelation.SPOUSE -> "Tumchya jodidarala"
                PatientRelation.ADULT_FAMILY -> "Tumchya gharatil praudh vyaktila"
            }
            val durDev = when (facts.duration) {
                FeverDuration.SINCE_LAST_NIGHT -> "काल रात्रीपासून"
                FeverDuration.TODAY -> "आजपासून"
                FeverDuration.TWO_DAYS -> "दोन दिवसांपासून"
                FeverDuration.THREE_OR_MORE_DAYS -> "तीन किंवा जास्त दिवसांपासून"
                FeverDuration.UNSPECIFIED -> "नुकताच"
            }
            val durRom = when (facts.duration) {
                FeverDuration.SINCE_LAST_NIGHT -> "kal ratripasun"
                FeverDuration.TODAY -> "aajpasun"
                FeverDuration.TWO_DAYS -> "don divsanpasun"
                FeverDuration.THREE_OR_MORE_DAYS -> "teen kinva jast divsanpasun"
                FeverDuration.UNSPECIFIED -> "nuktach"
            }
            BilingualText(
                devanagari = "$whoDev $durDev ताप आहे, बरोबर समजले का?",
                romanized = "$whoRom $durRom taap aahe, barobar samajle ka?"
            )
        }
    }

    fun relationLabel(lang: AppLanguage, relation: PatientRelation): BilingualText = when (relation) {
        PatientRelation.MOTHER -> t(lang, BilingualText("माँ", "Mother / Maa"), BilingualText("आई", "Mother / Aai"))
        PatientRelation.FATHER -> t(lang, BilingualText("पिताजी", "Father / Pitaji"), BilingualText("वडील / बाबा", "Father / Baba"))
        PatientRelation.SELF -> t(lang, BilingualText("स्वयं", "Self / Khud"), BilingualText("स्वतः", "Self / Swatah"))
        PatientRelation.SPOUSE -> t(lang, BilingualText("जीवनसाथी", "Spouse"), BilingualText("जोडीदार", "Spouse"))
        PatientRelation.ADULT_FAMILY -> t(lang, BilingualText("परिवार के सदस्य", "Adult family member"), BilingualText("कुटुंबातील व्यक्ती", "Adult family member"))
    }

    fun durationLabel(lang: AppLanguage, duration: FeverDuration): BilingualText = when (duration) {
        FeverDuration.SINCE_LAST_NIGHT -> t(lang, BilingualText("कल रात से", "Since last night"), BilingualText("काल रात्रीपासून", "Since last night"))
        FeverDuration.TODAY -> t(lang, BilingualText("आज से", "Since today"), BilingualText("आजपासून", "Since today"))
        FeverDuration.TWO_DAYS -> t(lang, BilingualText("2 दिन से", "2 days"), BilingualText("२ दिवसांपासून", "2 days"))
        FeverDuration.THREE_OR_MORE_DAYS -> t(lang, BilingualText("3+ दिन से", "3+ days"), BilingualText("३+ दिवसांपासून", "3+ days"))
        FeverDuration.UNSPECIFIED -> t(lang, BilingualText("बुखार (अवधि अस्पष्ट)", "Fever (onset unclear)"), BilingualText("ताप (कालावधी अस्पष्ट)", "Fever (onset unclear)"))
    }

    fun triageQuestions(lang: AppLanguage): List<TriageQuestionSpec> = listOf(
        TriageQuestionSpec(
            id = TriageQuestionId.RED_FLAGS,
            stepNumber = 1,
            totalSteps = 3,
            title = t(
                lang,
                BilingualText("जाँच 1: गंभीर चेतावनी लक्षण", "Check 1: Urgent danger signs"),
                BilingualText("तपासणी १: गंभीर धोक्याची लक्षणे", "Check 1: Urgent danger signs")
            ),
            prompt = t(
                lang,
                BilingualText(
                    "क्या उन्हें साँस लेने में दिक्कत, बहुत ज़्यादा घबराहट या बेहोशी, सीने में दर्द, या झटके आ रहे हैं?",
                    "Kya unhe saans lene mein dikkat, bahut zyada ghabrahat ya behoshi, seene mein dard, ya jhatke aa rahe hain?"
                ),
                BilingualText(
                    "त्यांना श्वास घ्यायला त्रास, खूप गोंधळ किंवा बेशुद्धी, छातीत दुखणे, किंवा झटके येत आहेत का?",
                    "Tyanna shwas ghyayla tras, khoop gondhal kinva beshuddhi, chhatit dukhne, kinva jhatke yet aahet ka?"
                )
            ),
            retryDetailPrompt = t(
                lang,
                BilingualText(
                    "ठीक से सुनाई नहीं दिया। बस इतना बताइए — क्या साँस की दिक्कत या बेहोशी है? हाँ, नहीं, या पता नहीं कहें।",
                    "Theek se sunai nahi diya. Bas itna batayiye — kya saans ki dikkat ya behoshi hai? Haan, nahi, ya pata nahi kahen."
                ),
                BilingualText(
                    "नीट ऐकू आले नाही. फक्त एवढे सांगा — श्वासाला त्रास किंवा बेशुद्धी आहे का? हो, नाही, किंवा माहीत नाही म्हणा.",
                    "Neet aiku aale nahi. Fakta evdhe sanga — shwasala tras kinva beshuddhi aahe ka? Ho, nahi, kinva mahit nahi mhana."
                )
            ),
            examples = t(
                lang,
                BilingualText("उदाहरण: साँस फूलना, बोलने में उलझन, चक्कर आकर गिरना, गर्दन अकड़ना", "E.g., Trouble breathing, confusion, fainting, stiff neck"),
                BilingualText("उदा.: दम लागणे, बोलताना गोंधळणे, चक्कर येऊन पडणे, मान आखडणे", "E.g., Trouble breathing, confusion, fainting, stiff neck")
            )
        ),
        TriageQuestionSpec(
            id = TriageQuestionId.DURATION_FLUIDS,
            stepNumber = 2,
            totalSteps = 3,
            title = t(
                lang,
                BilingualText("जाँच 2: बुखार के दिन और पानी पीना", "Check 2: Fever days & fluids"),
                BilingualText("तपासणी २: तापाचे दिवस आणि पाणी पिणे", "Check 2: Fever days & fluids")
            ),
            prompt = t(
                lang,
                BilingualText(
                    "क्या बुखार 3 दिन या उससे ज़्यादा से है, या बार-बार उल्टी होने से पानी पीना मुश्किल है?",
                    "Kya bukhar 3 din ya usse zyada se hai, ya baar-baar ulti hone se paani peena mushkil hai?"
                ),
                BilingualText(
                    "ताप ३ दिवस किंवा त्यापेक्षा जास्त काळ आहे का, किंवा वारंवार उलट्यांमुळे पाणी पिणे कठीण होत आहे का?",
                    "Taap 3 divas kinva tyapeksha jast kaal aahe ka, kinva varamvar ultyanmule paani pine kathin hot aahe ka?"
                )
            ),
            retryDetailPrompt = t(
                lang,
                BilingualText(
                    "कृपया केवल इतना दोहराएँ — क्या 3 दिन से बुखार है या पानी नहीं पी पा रहे? हाँ, नहीं, या पता नहीं।",
                    "Kripya kewal itna doharayen — kya 3 din se bukhar hai ya paani nahi pee paa rahe? Haan, nahi, ya pata nahi."
                ),
                BilingualText(
                    "कृपया फक्त एवढे सांगा — ३ दिवसांपासून ताप आहे का किंवा पाणी पिता येत नाही का? हो, नाही, किंवा माहीत नाही.",
                    "Kripya fakta evdhe sanga — 3 divsanpasun taap aahe ka kinva paani pita yet nahi ka? Ho, nahi, kinva mahit nahi."
                )
            ),
            examples = t(
                lang,
                BilingualText("उदाहरण: लगातार 3+ दिन तेज बुखार, बार-बार उल्टी, बिल्कुल पानी न पी पाना", "E.g., Fever 3+ days, repeated vomiting, unable to drink"),
                BilingualText("उदा.: सलग ३+ दिवस ताप, सतत उलट्या, अजिबात पाणी न पिता येणे", "E.g., Fever 3+ days, repeated vomiting, unable to drink")
            )
        ),
        TriageQuestionSpec(
            id = TriageQuestionId.HIGH_RISK_ADULT,
            stepNumber = 3,
            totalSteps = 3,
            title = t(
                lang,
                BilingualText("जाँच 3: विशेष स्वास्थ्य जोखिम", "Check 3: Higher-risk adult factors"),
                BilingualText("तपासणी ३: विशेष आरोग्य जोखीम", "Check 3: Higher-risk adult factors")
            ),
            prompt = t(
                lang,
                BilingualText(
                    "क्या उनकी उम्र 65 वर्ष से अधिक है, वे गर्भवती हैं, या उन्हें शुगर, दिल, या किडनी की पुरानी बीमारी है?",
                    "Kya unki umr 65 varsh se adhik hai, ve garbhvati hain, ya unhe sugar, dil, ya kidney ki purani bimari hai?"
                ),
                BilingualText(
                    "त्यांचे वय ६५ वर्षांपेक्षा जास्त आहे का, त्या गरोदर आहेत का, किंवा त्यांना मधुमेह, हृदय, किंवा किडनीचा जुना आजार आहे का?",
                    "Tyanche vay 65 varshanpeksha jast aahe ka, tya garodar aahet ka, kinva tyanna madhumeh, hriday, kinva kidney cha juna aajar aahe ka?"
                )
            ),
            retryDetailPrompt = t(
                lang,
                BilingualText(
                    "बस यह बताइए — क्या उम्र 65 से ज़्यादा, गर्भावस्था, या शुगर/दिल की बीमारी है? हाँ, नहीं, या पता नहीं।",
                    "Bas yeh batayiye — kya umr 65 se zyada, garbhavastha, ya sugar/dil ki bimari hai? Haan, nahi, ya pata nahi."
                ),
                BilingualText(
                    "फक्त हे सांगा — वय ६५ पेक्षा जास्त, गरोदरपण, किंवा शुगर/हृदयाचा आजार आहे का? हो, नाही, किंवा माहीत नाही.",
                    "Fakta he sanga — vay 65 peksha jast, garodarpan, kinva sugar/hridayacha aajar aahe ka? Ho, nahi, kinva mahit nahi."
                )
            ),
            examples = t(
                lang,
                BilingualText("उदाहरण: बुज़ुर्ग (65+), गर्भावस्था, डायबिटीज़, हृदय या किडनी रोग", "E.g., Age 65+, pregnancy, diabetes, heart/kidney illness"),
                BilingualText("उदा.: ज्येष्ठ नागरिक (६५+), गरोदरपण, मधुमेह, हृदय किंवा किडनी विकार", "E.g., Age 65+, pregnancy, diabetes, heart/kidney illness")
            )
        )
    )

    fun captureLocationPrompt(lang: AppLanguage): BilingualText = t(
        lang,
        BilingualText(
            devanagari = "अच्छा, अभी कोई गंभीर खतरे का लक्षण नहीं दिख रहा। नज़दीकी स्वास्थ्य केंद्र खोजने के लिए अपना गाँव, शहर, या 6 अंकों का पिन कोड बताइए।",
            romanized = "Accha, abhi koi gambhir khatre ka lakshan nahi dikh raha. Nazdeeki swasthya kendra khojne ke liye apna gaon, shahar, ya 6 ankon ka PIN code batayiye."
        ),
        mr = BilingualText(
            devanagari = "छान, सध्या कोणतेही गंभीर धोक्याचे लक्षण दिसत नाही. जवळचे आरोग्य केंद्र शोधण्यासाठी तुमचे गाव, शहर किंवा ६ अंकी पिन कोड सांगा.",
            romanized = "Chhan, sadhya kontehi gambhir dhokyache lakshan disat nahi. Javalche arogya kendra shodhnyasathi tumche gaav, shahar kinva 6 anki PIN code sanga."
        )
    )

    fun spellPinCodesOneByOne(text: String, lang: AppLanguage): String {
        val digitWords = if (lang == AppLanguage.HINDI) {
            arrayOf("शून्य", "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ")
        } else {
            arrayOf("शून्य", "एक", "दोन", "तीन", "चार", "पाच", "सहा", "सात", "आठ", "नऊ")
        }
        val pinRegex = Regex("(?<![0-9०-९])[0-9०-९]{3}\\s?[0-9०-९]{3}(?![0-9०-९])")
        return pinRegex.replace(text) { match ->
            match.value.mapNotNull { ch ->
                when (ch) {
                    in '0'..'9' -> digitWords[ch - '0']
                    in '०'..'९' -> digitWords[ch - '०']
                    else -> null
                }
            }.joinToString(", ")
        }
    }

    fun locationReadback(lang: AppLanguage, locationText: String): BilingualText {
        val spokenLocation = spellPinCodesOneByOne(locationText, lang)
        return t(
            lang,
            hi = BilingualText(
                devanagari = "आपने स्थान \"$locationText\" बताया है, क्या यह सही है?",
                romanized = "Aapne sthan \"$locationText\" bataya hai, kya yeh sahi hai?",
                spoken = "आपने स्थान $spokenLocation बताया है, क्या यह सही है?"
            ),
            mr = BilingualText(
                devanagari = "तुम्ही ठिकाण \"$locationText\" सांगितले आहे, हे बरोबर आहे का?",
                romanized = "Tumhi thikan \"$locationText\" sangitle aahe, he barobar aahe ka?",
                spoken = "तुम्ही ठिकाण $spokenLocation सांगितले आहे, हे बरोबर आहे का?"
            )
        )
    }

    fun locationNotFoundPrompt(lang: AppLanguage, locationText: String): BilingualText {
        val spokenLocation = spellPinCodesOneByOne(locationText, lang)
        return t(
            lang,
            hi = BilingualText(
                devanagari = "\"$locationText\" के लिए सूची में कोई केंद्र नहीं मिला। कृपया दोबारा गाँव या पिन कोड बताइए, या नीचे दिया क्षेत्र चुनें।",
                romanized = "\"$locationText\" ke liye soochi mein koi kendra nahi mila. Kripya dobara gaon ya PIN code batayiye, ya neeche diya kshetra chunen.",
                spoken = "$spokenLocation के लिए सूची में कोई केंद्र नहीं मिला। कृपया दोबारा गाँव या पिन कोड बताइए, या नीचे दिया क्षेत्र चुनें।"
            ),
            mr = BilingualText(
                devanagari = "\"$locationText\" साठी यादीत कोणतेही केंद्र सापडले नाही. कृपया पुन्हा गाव किंवा पिन कोड सांगा, किंवा खालील क्षेत्र निवडा.",
                romanized = "\"$locationText\" sathi yadit kontehi kendra sapadle nahi. Kripya punha gaav kinva PIN code sanga, kinva khalil kshetra nivda.",
                spoken = "$spokenLocation साठी यादीत कोणतेही केंद्र सापडले नाही. कृपया पुन्हा गाव किंवा पिन कोड सांगा, किंवा खालील क्षेत्र निवडा."
            )
        )
    }

    fun retryGenericVoice(lang: AppLanguage): BilingualText = t(
        lang,
        hi = BilingualText(
            devanagari = "आवाज़ साफ नहीं आई। कृपया शांत जगह पर फिर से केवल मुख्य बात बोलिए।",
            romanized = "Aawaz saaf nahi aayi. Kripya shant jagah par phir se kewal mukhya baat boliye."
        ),
        mr = BilingualText(
            devanagari = "आवाज स्पष्ट आला नाही. कृपया शांत ठिकाणी पुन्हा फक्त मुख्य गोष्ट बोला.",
            romanized = "Aawaz spashta aala nahi. Kripya shant thikani punha fakta mukhya goshta bola."
        )
    )

    fun fallbackAutoShownNotice(lang: AppLanguage): BilingualText = t(
        lang,
        hi = BilingualText(
            devanagari = "आवाज़ पहचानने में दो बार दिक्कत हुई — नीचे बटन या टाइप करके आसानी से जवाब दें। आपके पहले के जवाब सुरक्षित हैं।",
            romanized = "Aawaz pehchanne mein do baar dikkat hui — neeche button ya type karke aasani se jawab dein. Aapke pehle ke jawab surakshit hain."
        ),
        mr = BilingualText(
            devanagari = "आवाज ओळखण्यात दोन वेळा अडचण आली — खालील बटण किंवा टाइप करून सहज उत्तर द्या. तुमची आधीची उत्तरे जतन आहेत.",
            romanized = "Aawaz olakhnyat don vela adchan aali — khalil button kinva type karun sahaj uttar dya. Tumchi aadhichi uttare jatan aahet."
        )
    )

    fun micDeniedNotice(lang: AppLanguage): BilingualText = t(
        lang,
        hi = BilingualText(
            devanagari = "माइक्रोफ़ोन उपलब्ध नहीं है। आप बिना आवाज़ के टैप और टाइप करके पूरी जानकारी प्राप्त कर सकते हैं।",
            romanized = "Microphone uplabdh nahi hai. Aap bina aawaz ke tap aur type karke poori jankari prapt kar sakte hain."
        ),
        mr = BilingualText(
            devanagari = "मायक्रोफोन उपलब्ध नाही. तुम्ही आवाजाशिवाय टॅप आणि टाइप करून संपूर्ण मार्गदर्शन मिळवू शकता.",
            romanized = "Microphone uplabdh nahi. Tumhi aawajashivay tap aani type karun sampurna margadarshan milvu shakta."
        )
    )

    fun locationPermissionDeniedNotice(lang: AppLanguage): BilingualText = t(
        lang,
        hi = BilingualText(
            devanagari = "लोकेशन अनुमति नहीं मिली। आप नीचे अपना शहर, गाँव या 6 अंकों का पिन कोड बोलकर या टाइप करके अस्पताल खोज सकते हैं।",
            romanized = "Location permission denied. You can still speak, type, or tap your city, village, or 6-digit PIN code below."
        ),
        mr = BilingualText(
            devanagari = "लोकेशन परवानगी मिळाली नाही. तुम्ही खाली तुमचे शहर, गाव किंवा ६ अंकी पिन कोड बोलून किंवा टाइप करून रुग्णालय शोधू शकता.",
            romanized = "Location permission denied. You can still speak, type, or tap your city, village, or 6-digit PIN code below."
        )
    )

    fun locationUnavailableNotice(lang: AppLanguage): BilingualText = t(
        lang,
        hi = BilingualText(
            devanagari = "अभी लोकेशन प्राप्त नहीं हो सकी। कृपया GPS चालू करें, या अपना शहर / पिन कोड नीचे बोलें या चुनें।",
            romanized = "Could not detect current location right now. Please enable Location/GPS, or speak or tap your city or PIN below."
        ),
        mr = BilingualText(
            devanagari = "सध्या लोकेशन मिळू शकले नाही. कृपया GPS सुरू करा, किंवा तुमचे शहर / पिन कोड खाली बोला किंवा निवडा.",
            romanized = "Could not detect current location right now. Please enable Location/GPS, or speak or tap your city or PIN below."
        )
    )

    fun healthFacilities(lang: AppLanguage): List<HealthFacility> =
        RegionalHospitalDirectory.majorRegionalHospitals(lang) + ruralCommunityFacilities(lang)

    fun ruralCommunityFacilities(lang: AppLanguage): List<HealthFacility> = listOf(
        HealthFacility(
            id = "phc_baramati",
            name = t(
                lang,
                BilingualText("बारामती प्राथमिक स्वास्थ्य केंद्र", "Baramati Primary Health Centre"),
                BilingualText("बारामती प्राथमिक आरोग्य केंद्र", "Baramati Primary Health Centre")
            ),
            facilityType = t(
                lang,
                BilingualText("सार्वजनिक प्राथमिक स्वास्थ्य केंद्र (PHC)", "Public Primary Health Centre (PHC)"),
                BilingualText("सार्वजनिक प्राथमिक आरोग्य केंद्र (PHC)", "Public Primary Health Centre (PHC)")
            ),
            cityName = t(lang, BilingualText("बारामती", "Baramati"), BilingualText("बारामती", "Baramati")),
            stateName = t(lang, BilingualText("महाराष्ट्र", "Maharashtra"), BilingualText("महाराष्ट्र", "Maharashtra")),
            district = t(lang, BilingualText("पुणे जिला", "Pune District"), BilingualText("पुणे जिल्हा", "Pune District")),
            pinCode = "413102",
            latitude = 18.1517,
            longitude = 74.5777,
            searchableVillages = listOf("baramati", "बारामती", "malegaon", "मालेगाव", "kasba", "413102"),
            landmark = t(
                lang,
                BilingualText("पुराने बस स्टैंड के पास, मुख्य बाज़ार रोड", "Near Old Bus Stand, Main Bazar Road"),
                BilingualText("जुन्या बस स्थानकाजवळ, मुख्य बाजार रस्ता", "Near Old Bus Stand, Main Bazar Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 1:30 और शाम 4:00 से 6:00 (सोम–शनि)", "9:00 AM – 1:30 PM & 4:00 PM – 6:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी १:३० आणि सायं. ४:०० ते ६:०० (सोम–शनि)", "9:00 AM – 1:30 PM & 4:00 PM – 6:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("आपातकालीन कक्ष 24 घंटे खुला", "24-hour Emergency Bay"),
                BilingualText("तातडीचा विभाग २४ तास सुरू", "24-hour Emergency Bay")
            ),
            registrationSteps = listOf(
                t(
                    lang,
                    BilingualText("1. प्रवेश द्वार के पास काउंटर 1 पर OPD पर्ची बनवाएँ (शुल्क ₹10)।", "1. Get an OPD slip at Counter 1 near the main gate (₹10 fee)."),
                    BilingualText("१. मुख्य प्रवेशद्वाराजवळ काउंटर १ वर ओपीडी पावती घ्या (शुल्क ₹१०).", "1. Get an OPD slip at Counter 1 near the main gate (₹10 fee).")
                ),
                t(
                    lang,
                    BilingualText("2. आधार या मोबाइल नंबर साथ रखें (न होने पर भी जाँच होगी)।", "2. Carry Aadhaar or mobile number (care is given even without ID)."),
                    BilingualText("२. आधार कार्ड किंवा मोबाईल नंबर सोबत ठेवा (कागदपत्रे नसली तरी तपासणी होते).", "2. Carry Aadhaar or mobile number (care is given even without ID).")
                ),
                t(
                    lang,
                    BilingualText("3. बुखार और पुरानी दवाइयों का पर्चा कमरा नं. 3 में डॉक्टर को दिखाएँ।", "3. Show your slip and any current medicines at Room 3."),
                    BilingualText("३. ओपीडी पावती व जुन्या औषधांची माहिती खोली क्र. ३ मध्ये डॉक्टरांना दाखवा.", "3. Show your slip and any current medicines at Room 3.")
                )
            ),
            careLevelBadge = t(lang, BilingualText("PHC • सरकारी", "Public PHC"), BilingualText("PHC • शासकीय", "Public PHC"))
        ),
        HealthFacility(
            id = "chc_wardha",
            name = t(
                lang,
                BilingualText("वर्धा ग्रामीण सामुदायिक स्वास्थ्य केंद्र", "Wardha Rural Community Health Centre"),
                BilingualText("वर्धा ग्रामीण समुदाय आरोग्य केंद्र", "Wardha Rural Community Health Centre")
            ),
            facilityType = t(
                lang,
                BilingualText("सामुदायिक स्वास्थ्य केंद्र (CHC)", "Community Health Centre (CHC)"),
                BilingualText("समुदाय आरोग्य केंद्र (CHC)", "Community Health Centre (CHC)")
            ),
            cityName = t(lang, BilingualText("वर्धा", "Wardha"), BilingualText("वर्धा", "Wardha")),
            stateName = t(lang, BilingualText("महाराष्ट्र", "Maharashtra"), BilingualText("महाराष्ट्र", "Maharashtra")),
            district = t(lang, BilingualText("वर्धा जिला", "Wardha District"), BilingualText("वर्धा जिल्हा", "Wardha District")),
            pinCode = "442001",
            latitude = 20.7453,
            longitude = 78.6022,
            searchableVillages = listOf("wardha", "वर्धा", "sevagram", "सेवाग्राम", "sawangi", "442001"),
            landmark = t(
                lang,
                BilingualText("सिविल लाइन चौराहा, ग्राम पंचायत भवन के सामने", "Civil Lines Square, opposite Gram Panchayat"),
                BilingualText("सिव्हिल लाईन चौक, ग्रामपंचायत भवनासमोर", "Civil Lines Square, opposite Gram Panchayat")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:30 से दोपहर 2:00 (सोम–शनि)", "8:30 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:३० ते दुपारी २:०० (सोम–शनि)", "8:30 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन एवं बुखार जाँच कक्ष", "24x7 Emergency & Fever Desk"),
                BilingualText("२४x७ तातडीची सेवा व ताप तपासणी कक्ष", "24x7 Emergency & Fever Desk")
            ),
            registrationSteps = listOf(
                t(
                    lang,
                    BilingualText("1. मुख्य हॉल में पंजीकरण डेस्क से सामान्य OPD टोकन लें।", "1. Collect a General OPD token at the Main Hall registration desk."),
                    BilingualText("१. मुख्य हॉलमधील नोंदणी डेस्कवरून सामान्य ओपीडी टोकन घ्या.", "1. Collect a General OPD token at the Main Hall registration desk.")
                ),
                t(
                    lang,
                    BilingualText("2. नर्सिंग डेस्क पर तापमान और बीपी की जाँच करवाएँ।", "2. Get temperature and blood pressure checked at the Nursing Desk."),
                    BilingualText("२. नर्सिंग डेस्कवर तापमान आणि रक्तदाब तपासून घ्या.", "2. Get temperature and blood pressure checked at the Nursing Desk.")
                ),
                t(
                    lang,
                    BilingualText("3. टोकन नंबर पुकारे जाने पर कमरा नं. 2 में डॉक्टर से मिलें।", "3. Meet the doctor in Room 2 when your token number is called."),
                    BilingualText("३. तुमचा टोकन क्रमांक पुकारल्यावर खोली क्र. २ मध्ये डॉक्टरांना भेटा.", "3. Meet the doctor in Room 2 when your token number is called.")
                )
            ),
            careLevelBadge = t(lang, BilingualText("CHC • सरकारी", "Public CHC"), BilingualText("CHC • शासकीय", "Public CHC"))
        ),
        HealthFacility(
            id = "phc_satara",
            name = t(
                lang,
                BilingualText("सातारा उप-जिला स्वास्थ्य केंद्र", "Satara Sub-District Health Centre"),
                BilingualText("सातारा उपजिल्हा आरोग्य केंद्र", "Satara Sub-District Health Centre")
            ),
            facilityType = t(
                lang,
                BilingualText("उप-जिला सरकारी क्लिनिक", "Sub-District Public Clinic"),
                BilingualText("उपजिल्हा शासकीय दवाखाना", "Sub-District Public Clinic")
            ),
            cityName = t(lang, BilingualText("सातारा", "Satara"), BilingualText("सातारा", "Satara")),
            stateName = t(lang, BilingualText("महाराष्ट्र", "Maharashtra"), BilingualText("महाराष्ट्र", "Maharashtra")),
            district = t(lang, BilingualText("सातारा जिला", "Satara District"), BilingualText("सातारा जिल्हा", "Satara District")),
            pinCode = "415001",
            latitude = 17.6805,
            longitude = 74.0183,
            searchableVillages = listOf("satara", "सातारा", "wai", "वाई", "koregaon", "कोरेगाव", "415001"),
            landmark = t(
                lang,
                BilingualText("पोवई नाका के पास, सरकारी स्कूल रोड", "Near Powai Naka, Government School Road"),
                BilingualText("पोवई नाक्याजवळ, शासकीय शाळा रस्ता", "Near Powai Naka, Government School Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 1:30 (सोम–शनि)", "9:00 AM – 1:30 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी १:३० (सोम–शनि)", "9:00 AM – 1:30 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24 घंटे आकस्मिक सेवा उपलब्ध", "24-hour Casualty Available"),
                BilingualText("२४ तास आकस्मिक सेवा उपलब्ध", "24-hour Casualty Available")
            ),
            registrationSteps = listOf(
                t(
                    lang,
                    BilingualText("1. खिड़की नं. 1 से बुखार OPD केस पेपर बनवाएँ।", "1. Request a Fever OPD case paper at Window 1."),
                    BilingualText("१. खिडकी क्र. १ वरून ताप ओपीडी केस पेपर काढा.", "1. Request a Fever OPD case paper at Window 1.")
                ),
                t(
                    lang,
                    BilingualText("2. यदि पहले से कोई दवा ली है तो उसका पैकेट साथ दिखाएँ।", "2. Bring any medicine strips already taken at home."),
                    BilingualText("२. घरी आधी कोणती औषधे घेतली असतील तर त्याची पाकिटे सोबत आणा.", "2. Bring any medicine strips already taken at home.")
                ),
                t(
                    lang,
                    BilingualText("3. सामान्य चिकित्सा कमरा नं. 4 के बाहर प्रतीक्षा करें।", "3. Wait outside General Medicine Room 4."),
                    BilingualText("३. सामान्य उपचार खोली क्र. ४ बाहेर थांबा.", "3. Wait outside General Medicine Room 4.")
                )
            ),
            careLevelBadge = t(lang, BilingualText("उप-जिला क्लिनिक", "Sub-District Clinic"), BilingualText("उपजिल्हा दवाखाना", "Sub-District Clinic"))
        ),
        HealthFacility(
            id = "phc_rampur",
            name = t(
                lang,
                BilingualText("रामपुर प्राथमिक स्वास्थ्य केंद्र", "Rampur Primary Health Centre"),
                BilingualText("रामपूर प्राथमिक आरोग्य केंद्र", "Rampur Primary Health Centre")
            ),
            facilityType = t(
                lang,
                BilingualText("सार्वजनिक प्राथमिक स्वास्थ्य केंद्र (PHC)", "Public Primary Health Centre (PHC)"),
                BilingualText("सार्वजनिक प्राथमिक आरोग्य केंद्र (PHC)", "Public Primary Health Centre (PHC)")
            ),
            cityName = t(lang, BilingualText("रामपुर", "Rampur"), BilingualText("रामपूर", "Rampur")),
            stateName = t(lang, BilingualText("उत्तर प्रदेश", "Uttar Pradesh"), BilingualText("उत्तर प्रदेश", "Uttar Pradesh")),
            district = t(lang, BilingualText("रामपुर जिला", "Rampur District"), BilingualText("रामपूर जिल्हा", "Rampur District")),
            pinCode = "244901",
            latitude = 28.8090,
            longitude = 79.0250,
            searchableVillages = listOf("rampur", "रामपुर", "रामपूर", "bilaspur", "shahabad", "244901"),
            landmark = t(
                lang,
                BilingualText("ब्लॉक कार्यालय के पास, स्टेशन रोड", "Near Block Office, Station Road"),
                BilingualText("गट कार्यालयाजवळ, स्टेशन रोड", "Near Block Office, Station Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:00 से दोपहर 2:00 (सोम–शनि)", "8:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:०० ते दुपारी २:०० (सोम–शनि)", "8:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24 घंटे ड्यूटी नर्स एवं आपातकालीन कक्ष", "24-hour Duty Nurse & Emergency Room"),
                BilingualText("२४ तास ड्युटी नर्स व तातडीचा कक्ष", "24-hour Duty Nurse & Emergency Room")
            ),
            registrationSteps = listOf(
                t(
                    lang,
                    BilingualText("1. पर्ची काउंटर पर नाम, उम्र और गाँव बताकर ₹1 की सरकारी पर्ची लें।", "1. Give name, age, and village at the slip counter for a ₹1 public OPD slip."),
                    BilingualText("१. पावती काउंटरवर नाव, वय व गाव सांगून ₹१ ची शासकीय पावती घ्या.", "1. Give name, age, and village at the slip counter for a ₹1 public OPD slip.")
                ),
                t(
                    lang,
                    BilingualText("2. बुखार क्लीनिक (कमरा नं. 1) में डॉक्टर से जाँच करवाएँ।", "2. Visit Fever Clinic (Room 1) for doctor evaluation."),
                    BilingualText("२. ताप क्लिनिक (खोली क्र. १) मध्ये डॉक्टरांकडून तपासणी करून घ्या.", "2. Visit Fever Clinic (Room 1) for doctor evaluation.")
                ),
                t(
                    lang,
                    BilingualText("3. जाँच के बाद निशुल्क दवा खिड़की से दवा और सलाह लें।", "3. Collect prescribed medicines and advice at the Free Pharmacy window."),
                    BilingualText("३. तपासणीनंतर मोफत औषध खिडकीतून औषधे व सल्ला घ्या.", "3. Collect prescribed medicines and advice at the Free Pharmacy window.")
                )
            ),
            careLevelBadge = t(lang, BilingualText("PHC • सरकारी", "Public PHC"), BilingualText("PHC • शासकीय", "Public PHC"))
        ),
        HealthFacility(
            id = "chc_sitapur",
            name = t(
                lang,
                BilingualText("सीतापुर जन आरोग्य सामुदायिक केंद्र", "Sitapur Jan Arogya CHC"),
                BilingualText("सीतापूर जन आरोग्य समुदाय केंद्र", "Sitapur Jan Arogya CHC")
            ),
            facilityType = t(
                lang,
                BilingualText("सामुदायिक स्वास्थ्य केंद्र (CHC)", "Community Health Centre (CHC)"),
                BilingualText("समुदाय आरोग्य केंद्र (CHC)", "Community Health Centre (CHC)")
            ),
            cityName = t(lang, BilingualText("सीतापुर", "Sitapur"), BilingualText("सीतापूर", "Sitapur")),
            stateName = t(lang, BilingualText("उत्तर प्रदेश", "Uttar Pradesh"), BilingualText("उत्तर प्रदेश", "Uttar Pradesh")),
            district = t(lang, BilingualText("सीतापुर जिला", "Sitapur District"), BilingualText("सीतापूर जिल्हा", "Sitapur District")),
            pinCode = "261001",
            latitude = 27.5680,
            longitude = 80.6790,
            searchableVillages = listOf("sitapur", "सीतापुर", "सीतापूर", "laharpur", "biswan", "261001"),
            landmark = t(
                lang,
                BilingualText("तहसील चौक के पास, मुख्य अस्पताल मार्ग", "Near Tehsil Chowk, Main Hospital Road"),
                BilingualText("तहसील चौकाजवळ, मुख्य रुग्णालय मार्ग", "Near Tehsil Chowk, Main Hospital Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:00 से दोपहर 2:00 (सोम–शनि)", "8:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:०० ते दुपारी २:०० (सोम–शनि)", "8:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24 घंटे आपातकालीन सेवा", "24-hour Emergency Care"),
                BilingualText("२४ तास तातडीची सेवा", "24-hour Emergency Care")
            ),
            registrationSteps = listOf(
                t(
                    lang,
                    BilingualText("1. गेट के दाईं ओर हेल्प-डेस्क से OPD पंजीकरण पर्ची लें।", "1. Collect an OPD registration slip from the Help Desk right of the gate."),
                    BilingualText("१. गेटच्या उजवीकडील मदत डेस्कवरून ओपीडी नोंदणी पावती घ्या.", "1. Collect an OPD registration slip from the Help Desk right of the gate.")
                ),
                t(
                    lang,
                    BilingualText("2. यदि पहले की कोई जाँच रिपोर्ट हो तो साथ लाएँ।", "2. Bring any previous lab reports if available."),
                    BilingualText("२. आधीचे कोणतेही तपासणी अहवाल असल्यास सोबत आणा.", "2. Bring any previous lab reports if available.")
                ),
                t(
                    lang,
                    BilingualText("3. सामान्य OPD कमरा नं. 5 में बारी आने पर दिखाएँ।", "3. See the doctor in General OPD Room 5."),
                    BilingualText("३. सामान्य ओपीडी खोली क्र. ५ मध्ये तुमचा क्रमांक आल्यावर भेटा.", "3. See the doctor in General OPD Room 5.")
                )
            ),
            careLevelBadge = t(lang, BilingualText("CHC • सरकारी", "Public CHC"), BilingualText("CHC • शासकीय", "Public CHC"))
        ),
        HealthFacility(
            id = "phc_vidisha",
            name = t(
                lang,
                BilingualText("विदिशा ब्लॉक स्वास्थ्य केंद्र", "Vidisha Block Health Centre"),
                BilingualText("विदिशा ब्लॉक आरोग्य केंद्र", "Vidisha Block Health Centre")
            ),
            facilityType = t(
                lang,
                BilingualText("सार्वजनिक स्वास्थ्य केंद्र (PHC)", "Public Health Centre (PHC)"),
                BilingualText("सार्वजनिक आरोग्य केंद्र (PHC)", "Public Health Centre (PHC)")
            ),
            cityName = t(lang, BilingualText("विदिशा", "Vidisha"), BilingualText("विदिशा", "Vidisha")),
            stateName = t(lang, BilingualText("मध्य प्रदेश", "Madhya Pradesh"), BilingualText("मध्य प्रदेश", "Madhya Pradesh")),
            district = t(lang, BilingualText("विदिशा जिला", "Vidisha District"), BilingualText("विदिशा जिल्हा", "Vidisha District")),
            pinCode = "464001",
            latitude = 23.5251,
            longitude = 77.8081,
            searchableVillages = listOf("vidisha", "विदिशा", "sanchi", "सांची", "raisen", "464001"),
            landmark = t(
                lang,
                BilingualText("अनाज मंडी के सामने, लिंक रोड", "Opposite Grain Market, Link Road"),
                BilingualText("धान्य मंडईसमोर, लिंक रोड", "Opposite Grain Market, Link Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से शाम 4:00 (सोम–शनि)", "9:00 AM – 4:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते सायं. ४:०० (सोम–शनि)", "9:00 AM – 4:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन सहायता", "24x7 Emergency Support"),
                BilingualText("२४x७ तातडीची मदत", "24x7 Emergency Support")
            ),
            registrationSteps = listOf(
                t(
                    lang,
                    BilingualText("1. स्वागत कक्ष से बुखार जाँच पर्ची लें।", "1. Collect a fever check slip from the Reception Counter."),
                    BilingualText("१. स्वागत कक्षातून ताप तपासणी पावती घ्या.", "1. Collect a fever check slip from the Reception Counter.")
                ),
                t(
                    lang,
                    BilingualText("2. कमरा नं. 2 में डॉक्टर को बुखार शुरू होने का समय बताएँ।", "2. Tell the doctor in Room 2 when the fever started."),
                    BilingualText("२. खोली क्र. २ मध्ये डॉक्टरांना ताप कधी सुरू झाला ते सांगा.", "2. Tell the doctor in Room 2 when the fever started.")
                ),
                t(
                    lang,
                    BilingualText("3. बाहर निकलते समय दवा वितरण खिड़की से निर्देश समझ लें।", "3. Confirm medicine instructions at the Pharmacy Window before leaving."),
                    BilingualText("३. बाहेर पडताना औषध वाटप खिडकीवर सूचना नीट समजून घ्या.", "3. Confirm medicine instructions at the Pharmacy Window before leaving.")
                )
            ),
            careLevelBadge = t(lang, BilingualText("PHC • सरकारी", "Public PHC"), BilingualText("PHC • शासकीय", "Public PHC"))
        )
    )

    fun buildRoutineOutcome(lang: AppLanguage, facility: HealthFacility): CareOutcome.RoutineFacility {
        val title = t(
            lang,
            BilingualText("नियमित स्वास्थ्य केंद्र मार्गदर्शन", "Routine Health Centre Guidance"),
            BilingualText("नियमित आरोग्य केंद्र मार्गदर्शन", "Routine Health Centre Guidance")
        )
        val badge = t(
            lang,
            BilingualText("सामान्य जाँच — आज या कल OPD जाएँ", "Routine Care — Visit OPD Today/Tomorrow"),
            BilingualText("सामान्य तपासणी — आज किंवा उद्या ओपीडीला जा", "Routine Care — Visit OPD Today/Tomorrow")
        )
        val whatToDo = t(
            lang,
            BilingualText(
                "घर पर पर्याप्त पानी और आराम दें, और स्वास्थ्य केंद्र जाकर डॉक्टर से बुखार की जाँच करवाएँ। यदि साँस की दिक्कत या बेहोशी दिखे तो तुरंत आपातकालीन कक्ष जाएँ।",
                "Ghar par paryapt paani aur aaram dein, aur health centre jakar doctor se bukhar ki jaanch karwayein. Yadi saans ki dikkat ya behoshi dikhe to turant emergency jayein."
            ),
            BilingualText(
                "घरी पुरेसे पाणी व विश्रांती द्या, आणि आरोग्य केंद्रात जाऊन डॉक्टरांकडून तापाची तपासणी करून घ्या. श्वासाला त्रास किंवा बेशुद्धी दिसल्यास लगेच तातडीच्या कक्षात जा.",
                "Ghari purese paani va vishranti dya, aani arogya kendrat jaun doctorankadun tapachi tapasni karun ghya. Shwasala tras kinva beshuddhi dislyas lagech tatadichya kakshat ja."
            )
        )
        val whenToAct = t(
            lang,
            BilingualText(
                "अगले खुले OPD समय में (24 घंटे के भीतर): ${facility.opdHours.devanagari}",
                "Agle khule OPD samay mein (within 24 hours): ${facility.opdHours.romanized}"
            ),
            BilingualText(
                "पुढच्या सुरू असलेल्या ओपीडी वेळेत (२४ तासांत): ${facility.opdHours.devanagari}",
                "Pudhchya suru aslelya OPD velet (within 24 hours): ${facility.opdHours.romanized}"
            )
        )
        val spokenPin = spellPinCodesOneByOne(facility.pinCode, lang)
        val whereToGo = BilingualText(
            devanagari = "${facility.name.devanagari} — ${facility.landmark.devanagari} (पिन: ${facility.pinCode})",
            romanized = "${facility.name.romanized} — ${facility.landmark.romanized} (PIN: ${facility.pinCode})",
            spoken = "${facility.name.devanagari}, ${facility.landmark.devanagari}, पिन कोड $spokenPin"
        )
        val spoken = "${title.spoken}। ${whatToDo.spoken} ${whenToAct.spoken}। ${whereToGo.spoken}।"
        val teachBackQ = t(
            lang,
            BilingualText(
                "क्या आप अपने शब्दों में बता सकते हैं कि अब आप क्या करेंगे, कब जाएंगे, और किस केंद्र पर जाएंगे?",
                "Kya aap apne shabdon mein bata sakte hain ki ab aap kya karenge, kab jayenge, aur kis kendra par jayenge?"
            ),
            BilingualText(
                "आता तुम्ही काय करणार, कधी जाणार, आणि कोणत्या आरोग्य केंद्रात जाणार हे तुमच्या शब्दांत सांगाल का?",
                "Aata tumhi kay karnar, kadhi janar, aani kontya arogya kendrat janar he tumchya shabdat sangal ka?"
            )
        )
        return CareOutcome.RoutineFacility(
            facility = facility,
            title = title,
            badge = badge,
            whatToDo = whatToDo,
            whenToAct = whenToAct,
            whereToGo = whereToGo,
            spokenFullSummary = spoken,
            simpleTeachBackQuestion = teachBackQ
        )
    }

    fun buildUrgentOutcome(lang: AppLanguage, trigger: TriageQuestionId): CareOutcome.UrgentEscalation {
        val title = t(
            lang,
            BilingualText("तुरंत डॉक्टर या आपातकालीन सेवा लें", "Seek Urgent Medical Care Now"),
            BilingualText("लगेच डॉक्टर किंवा तातडीची सेवा घ्या", "Seek Urgent Medical Care Now")
        )
        val badge = t(
            lang,
            BilingualText("तुरंत ध्यान आवश्यक — इंतज़ार न करें", "Urgent Escalation — Do Not Delay"),
            BilingualText("तातडीची काळजी आवश्यक — वाट पाहू नका", "Urgent Escalation — Do Not Delay")
        )
        val reasonNote = when (trigger) {
            TriageQuestionId.RED_FLAGS -> t(
                lang,
                BilingualText("आपने गंभीर चेतावनी लक्षण (साँस की दिक्कत, बेहोशी, सीने का दर्द या झटके) की पुष्टि की है।", "Urgent danger sign reported (breathing trouble, confusion, fainting, chest pain, or seizure)."),
                BilingualText("तुम्ही गंभीर धोक्याचे लक्षण (श्वासाला त्रास, बेशुद्धी, छातीत दुखणे किंवा झटके) सांगितले आहे.", "Urgent danger sign reported (breathing trouble, confusion, fainting, chest pain, or seizure).")
            )
            TriageQuestionId.DURATION_FLUIDS -> t(
                lang,
                BilingualText("3+ दिन का बुखार या पानी न पी पाना / लगातार उल्टी तुरंत चिकित्सकीय जाँच की माँग करता है।", "Fever lasting 3+ days or inability to drink fluids / repeated vomiting needs urgent medical review."),
                BilingualText("३+ दिवसांचा ताप किंवा पाणी न पिता येणे / सतत उलट्या यासाठी तातडीची वैद्यकीय तपासणी गरजेची आहे.", "Fever lasting 3+ days or inability to drink fluids / repeated vomiting needs urgent medical review.")
            )
            TriageQuestionId.HIGH_RISK_ADULT -> t(
                lang,
                BilingualText("उम्र 65+, गर्भावस्था, या पुरानी बीमारी के साथ बुखार में शीघ्र डॉक्टर की जाँच ज़रूरी है।", "Fever with age 65+, pregnancy, or chronic illness requires prompt same-day doctor evaluation."),
                BilingualText("वय ६५+, गरोदरपण किंवा जुन्या आजारासोबत ताप आल्यास त्वरित डॉक्टरांची तपासणी आवश्यक आहे.", "Fever with age 65+, pregnancy, or chronic illness requires prompt same-day doctor evaluation.")
            )
        }
        val whatToDo = t(
            lang,
            BilingualText(
                "देरी न करें। मरीज़ को तुरंत नज़दीकी 24x7 आपातकालीन अस्पताल ले जाएँ, या एम्बुलेंस के लिए 108 पर कॉल करें।",
                "Deri na karein. Mareez ko turant nazdeeki 24x7 emergency hospital le jayein, ya ambulance ke liye 108 par call karein."
            ),
            BilingualText(
                "उशीर करू नका. रुग्णाला लगेच जवळच्या २४x७ तातडीच्या रुग्णालयात न्या, किंवा रुग्णवाहिकेसाठी १०८ वर कॉल करा.",
                "Ushir karu naka. Rugnala lagech javalchya 24x7 tatadichya rugnalayat nya, kinva ambulance sathi 108 var call kara."
            )
        )
        val whenToAct = t(
            lang,
            BilingualText("अभी तुरंत — नियमित OPD खुलने का इंतज़ार न करें।", "Abhi turant — regular OPD khulne ka intezar na karein."),
            BilingualText("आत्ताच लगेच — नियमित ओपीडी उघडण्याची वाट पाहू नका.", "Aattach lagech — regular OPD ughadnyachi vaat pahu naka.")
        )
        val whereToGo = t(
            lang,
            BilingualText("नज़दीकी 24x7 सरकारी जिला अस्पताल / CHC आपातकालीन कक्ष, या 108 एम्बुलेंस बुलाएँ।", "Nearest 24x7 District Hospital / CHC Emergency Bay, or call 108 Ambulance."),
            BilingualText("जवळचे २४x७ शासकीय जिल्हा रुग्णालय / CHC तातडीचा कक्ष, किंवा १०८ रुग्णवाहिका बोलवा.", "Nearest 24x7 District Hospital / CHC Emergency Bay, or call 108 Ambulance.")
        )
        val spoken = "${title.spoken}। ${whatToDo.spoken} ${whenToAct.spoken}। ${whereToGo.spoken}।"
        val teachBackQ = t(
            lang,
            BilingualText(
                "अपनी बात में बताइए — अब आप तुरंत क्या कदम उठाएंगे और कहाँ जाएंगे या किस नंबर पर कॉल करेंगे?",
                "Apni baat mein batayiye — ab aap turant kya kadam uthayenge aur kahan jayenge ya kis number par call karenge?"
            ),
            BilingualText(
                "तुमच्या शब्दांत सांगा — आता तुम्ही लगेच काय करणार आहात आणि कुठे जाणार किंवा कोणत्या नंबरवर कॉल करणार?",
                "Tumchya shabdat sanga — aata tumhi lagech kay karnar aahat aani kuthe janar kinva kontya number var call karnar?"
            )
        )
        return CareOutcome.UrgentEscalation(
            triggerQuestion = trigger,
            emergencyNote = reasonNote,
            title = title,
            badge = badge,
            whatToDo = whatToDo,
            whenToAct = whenToAct,
            whereToGo = whereToGo,
            spokenFullSummary = spoken,
            simpleTeachBackQuestion = teachBackQ
        )
    }

    fun buildUnclearOutcome(lang: AppLanguage, unresolved: TriageQuestionId): CareOutcome.UnclearSafetyEscalation {
        val questionTopic = when (unresolved) {
            TriageQuestionId.RED_FLAGS -> t(
                lang,
                BilingualText("गंभीर चेतावनी लक्षण (साँस की दिक्कत / बेहोशी)", "urgent danger signs (breathing / fainting)"),
                BilingualText("गंभीर धोक्याची लक्षणे (श्वासाला त्रास / बेशुद्धी)", "urgent danger signs (breathing / fainting)")
            )
            TriageQuestionId.DURATION_FLUIDS -> t(
                lang,
                BilingualText("बुखार के दिन और पानी पीने की स्थिति", "fever duration & ability to drink fluids"),
                BilingualText("तापाचे दिवस आणि पाणी पिण्याची स्थिती", "fever duration & ability to drink fluids")
            )
            TriageQuestionId.HIGH_RISK_ADULT -> t(
                lang,
                BilingualText("उम्र 65+, गर्भावस्था, या पुरानी बीमारी", "age 65+, pregnancy, or chronic illness"),
                BilingualText("वय ६५+, गरोदरपण किंवा जुना आजार", "age 65+, pregnancy, or chronic illness")
            )
        }
        val title = t(
            lang,
            BilingualText("सुरक्षा कारणों से आज ही डॉक्टर से जाँच करवाएँ", "Safety Escalation — Get Checked Promptly"),
            BilingualText("सुरक्षेसाठी आजच डॉक्टरांकडून तपासणी करून घ्या", "Safety Escalation — Get Checked Promptly")
        )
        val badge = t(
            lang,
            BilingualText("महत्वपूर्ण जानकारी अस्पष्ट (UNKNOWN) — सुरक्षित कदम", "Safety Detail Unknown — Escalated Safely"),
            BilingualText("महत्त्वाची माहिती अस्पष्ट (UNKNOWN) — सुरक्षित पाऊल", "Safety Detail Unknown — Escalated Safely")
        )
        val unresolvedReason = t(
            lang,
            BilingualText(
                "क्योंकि \"${questionTopic.devanagari}\" की स्थिति स्पष्ट नहीं हो पाई, हम इसे 'नहीं' नहीं मान सकते। सुरक्षा के लिए किसी स्वास्थ्यकर्मी या डॉक्टर से सीधी जाँच ज़रूरी है।",
                "Kyonki \"${questionTopic.romanized}\" ki sthiti spasht nahi ho paayi, hum ise 'nahi' nahi maan sakte. Suraksha ke liye doctor ya swasthyakarmi se seedhi jaanch zaroori hai."
            ),
            BilingualText(
                "कारण \"${questionTopic.devanagari}\" बद्दल खात्रीशीर माहिती मिळाली नाही, म्हणून आम्ही ते 'नाही' मानू शकत नाही. सुरक्षेसाठी डॉक्टर किंवा आरोग्य कर्मचाऱ्यांकडून थेट तपासणी गरजेची आहे.",
                "Karan \"${questionTopic.romanized}\" baddal khatrishir mahiti milali nahi, mhanun aamhi te 'nahi' manu shakat nahi. Surakshesathi doctor kinva arogya karmacharyankadun thet tapasni garjechi aahe."
            )
        )
        val whatToDo = t(
            lang,
            BilingualText(
                "मरीज़ को जल्द से जल्द नज़दीकी स्वास्थ्य केंद्र या डॉक्टर को दिखाएँ, और अगर हालत बिगड़े तो 108 पर कॉल करें।",
                "Mareez ko jald se jald nazdeeki health centre ya doctor ko dikhayein, aur agar haalat bigde to 108 par call karein."
            ),
            BilingualText(
                "रुग्णाला लवकरात लवकर जवळच्या आरोग्य केंद्रात किंवा डॉक्टरांना दाखवा, आणि प्रकृती बिघडल्यास १०८ वर कॉल करा.",
                "Rugnala lavkarat lavkar javalchya arogya kendrat kinva doctoranna dakhva, aani prakruti bighadlyas 108 var call kara."
            )
        )
        val whenToAct = t(
            lang,
            BilingualText("आज ही, बिना देर किए।", "Aaj hi, bina der kiye (Today without delay)."),
            BilingualText("आजच, उशीर न करता.", "Aajach, ushir na karta (Today without delay).")
        )
        val whereToGo = t(
            lang,
            BilingualText("नज़दीकी 24x7 स्वास्थ्य केंद्र / CHC या 108 हेल्पलाइन पर संपर्क करें।", "Nearest 24x7 Health Centre / CHC, or call 108 helpline."),
            BilingualText("जवळचे २४x७ आरोग्य केंद्र / CHC किंवा १०८ हेल्पलाईनवर संपर्क साधा.", "Nearest 24x7 Health Centre / CHC, or call 108 helpline.")
        )
        val spoken = "${title.spoken}। ${unresolvedReason.spoken} ${whatToDo.spoken} ${whenToAct.spoken}।"
        val teachBackQ = t(
            lang,
            BilingualText(
                "अब अपने शब्दों में बताइए — आप कब और किसे दिखाएंगे, और हालत बिगड़ने पर क्या करेंगे?",
                "Ab apne shabdon mein batayiye — aap kab aur kise dikhayenge, aur haalat bigadne par kya karenge?"
            ),
            BilingualText(
                "आता तुमच्या शब्दांत सांगा — तुम्ही कधी व कोणाला दाखवणार आणि त्रास वाढल्यास काय करणार?",
                "Aata tumchya shabdat sanga — tumhi kadhi va konala dakhavnar aani tras vadhlyas kay karnar?"
            )
        )
        return CareOutcome.UnclearSafetyEscalation(
            unresolvedQuestion = unresolved,
            unresolvedReason = unresolvedReason,
            title = title,
            badge = badge,
            whatToDo = whatToDo,
            whenToAct = whenToAct,
            whereToGo = whereToGo,
            spokenFullSummary = spoken,
            simpleTeachBackQuestion = teachBackQ
        )
    }
}
