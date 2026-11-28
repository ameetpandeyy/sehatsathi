package com.ameetpandey.sehatsaathi.data

import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.BilingualText
import com.ameetpandey.sehatsaathi.model.HealthFacility
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Curated directory of major regional public hospitals across India with real geographic
 * coordinates for coarse-location nearest-facility matching.
 */
object RegionalHospitalDirectory {

    private fun t(lang: AppLanguage, hi: BilingualText, mr: BilingualText): BilingualText =
        if (lang == AppLanguage.HINDI) hi else mr

    private fun standardPublicSteps(lang: AppLanguage, counterHintHi: String, counterHintMr: String, counterHintEn: String): List<BilingualText> = listOf(
        t(
            lang,
            BilingualText("1. मुख्य OPD पंजीकरण काउंटर पर पर्ची बनवाएँ ($counterHintHi)।", "1. Get an OPD registration slip at the main counter ($counterHintEn)."),
            BilingualText("१. मुख्य ओपीडी नोंदणी काउंटरवर केस पेपर काढा ($counterHintMr).", "1. Get an OPD registration slip at the main counter ($counterHintEn).")
        ),
        t(
            lang,
            BilingualText("2. आधार या मोबाइल नंबर साथ रखें (आपात स्थिति में तुरंत उपचार मिलता है)।", "2. Carry Aadhaar or mobile number (emergency care is provided immediately even without ID)."),
            BilingualText("२. आधार कार्ड किंवा मोबाईल नंबर सोबत ठेवा (तातडीच्या वेळी कागदपत्रांशिवाय त्वरित उपचार मिळतात).", "2. Carry Aadhaar or mobile number (emergency care is provided immediately even without ID).")
        ),
        t(
            lang,
            BilingualText("3. सामान्य चिकित्सा / बुखार OPD में डॉक्टर को दिखाएँ और निशुल्क दवा लें।", "3. Consult the General Medicine / Fever OPD doctor and collect prescribed medicines at the hospital pharmacy."),
            BilingualText("३. सामान्य उपचार / ताप ओपीडीमध्ये डॉक्टरांना दाखवा आणि रुग्णालयाच्या औषधालयातून औषधे घ्या.", "3. Consult the General Medicine / Fever OPD doctor and collect prescribed medicines at the hospital pharmacy.")
        )
    )

    fun majorRegionalHospitals(lang: AppLanguage): List<HealthFacility> = listOf(
        HealthFacility(
            id = "hosp_sassoon_pune",
            name = t(
                lang,
                BilingualText("ससून जनरल अस्पताल, पुणे", "Sassoon General Hospital, Pune"),
                BilingualText("ससून सर्वोपचार रुग्णालय, पुणे", "Sassoon General Hospital, Pune")
            ),
            facilityType = t(
                lang,
                BilingualText("सरकारी मेडिकल कॉलेज एवं जिला अस्पताल", "Govt. Medical College & General Hospital"),
                BilingualText("शासकीय वैद्यकीय महाविद्यालय व सर्वोपचार रुग्णालय", "Govt. Medical College & General Hospital")
            ),
            cityName = t(lang, BilingualText("पुणे", "Pune"), BilingualText("पुणे", "Pune")),
            stateName = t(lang, BilingualText("महाराष्ट्र", "Maharashtra"), BilingualText("महाराष्ट्र", "Maharashtra")),
            district = t(lang, BilingualText("पुणे जिला", "Pune District"), BilingualText("पुणे जिल्हा", "Pune District")),
            pinCode = "411001",
            latitude = 18.5289,
            longitude = 73.8712,
            searchableVillages = listOf("pune", "पुणे", "pimpri", "chinchwad", "shivajinagar", "hadapsar", "kothrud", "411001"),
            landmark = t(
                lang,
                BilingualText("पुणे रेलवे स्टेशन के पास, जयप्रकाश नारायण रोड", "Near Pune Railway Station, JP Narayan Road"),
                BilingualText("पुणे रेल्वे स्थानकाजवळ, जयप्रकाश नारायण रस्ता", "Near Pune Railway Station, JP Narayan Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:30 से दोपहर 1:30 (सोम–शनि)", "8:30 AM – 1:30 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:३० ते दुपारी १:३० (सोम–शनि)", "8:30 AM – 1:30 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन एवं ट्रॉमा विभाग", "24x7 Casualty & Trauma Wing"),
                BilingualText("२४x७ तातडीचा व अपघात विभाग", "24x7 Casualty & Trauma Wing")
            ),
            registrationSteps = standardPublicSteps(lang, "पंजीकरण शुल्क ₹10", "नोंदणी शुल्क ₹१०", "₹10 OPD slip"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_kem_mumbai",
            name = t(
                lang,
                BilingualText("के.ई.एम. (KEM) अस्पताल, मुंबई", "KEM Hospital (King Edward Memorial), Mumbai"),
                BilingualText("के.ई.एम. (KEM) रुग्णालय, मुंबई", "KEM Hospital (King Edward Memorial), Mumbai")
            ),
            facilityType = t(
                lang,
                BilingualText("प्रमुख सरकारी एवं महानगरपालिका अस्पताल", "Major Municipal & Teaching Public Hospital"),
                BilingualText("प्रमुख महापालिका व शासकीय रुग्णालय", "Major Municipal & Teaching Public Hospital")
            ),
            cityName = t(lang, BilingualText("मुंबई", "Mumbai"), BilingualText("मुंबई", "Mumbai")),
            stateName = t(lang, BilingualText("महाराष्ट्र", "Maharashtra"), BilingualText("महाराष्ट्र", "Maharashtra")),
            district = t(lang, BilingualText("मुंबई शहर", "Mumbai City"), BilingualText("मुंबई शहर", "Mumbai City")),
            pinCode = "400012",
            latitude = 19.0024,
            longitude = 72.8414,
            searchableVillages = listOf("mumbai", "मुंबई", "parel", "dadar", "thane", "navi mumbai", "andheri", "bandra", "400012"),
            landmark = t(
                lang,
                BilingualText("आचार्य दोंदे मार्ग, परेल", "Acharya Donde Marg, Parel"),
                BilingualText("आचार्य दोंदे मार्ग, परळ", "Acharya Donde Marg, Parel")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:30 से दोपहर 12:30 (सोम–शनि)", "8:30 AM – 12:30 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:३० ते दुपारी १२:३० (सोम–शनि)", "8:30 AM – 12:30 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन मेडिकल सेवा", "24x7 Emergency Medical Services"),
                BilingualText("२४x७ तातडीची वैद्यकीय सेवा", "24x7 Emergency Medical Services")
            ),
            registrationSteps = standardPublicSteps(lang, "OPD केस पेपर काउंटर 1–4", "ओपीडी केस पेपर काउंटर १–४", "OPD case paper counters 1–4"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_gmch_nagpur",
            name = t(
                lang,
                BilingualText("शासकीय मेडिकल कॉलेज एवं अस्पताल (GMCH), नागपुर", "Govt. Medical College & Hospital (GMCH), Nagpur"),
                BilingualText("शासकीय वैद्यकीय महाविद्यालय व रुग्णालय (GMCH), नागपूर", "Govt. Medical College & Hospital (GMCH), Nagpur")
            ),
            facilityType = t(
                lang,
                BilingualText("क्षेत्रीय सरकारी मेडिकल अस्पताल", "Regional Tertiary Public Hospital"),
                BilingualText("प्रादेशिक शासकीय वैद्यकीय रुग्णालय", "Regional Tertiary Public Hospital")
            ),
            cityName = t(lang, BilingualText("नागपुर", "Nagpur"), BilingualText("नागपूर", "Nagpur")),
            stateName = t(lang, BilingualText("महाराष्ट्र", "Maharashtra"), BilingualText("महाराष्ट्र", "Maharashtra")),
            district = t(lang, BilingualText("नागपुर जिला", "Nagpur District"), BilingualText("नागपूर जिल्हा", "Nagpur District")),
            pinCode = "440003",
            latitude = 21.1325,
            longitude = 79.0938,
            searchableVillages = listOf("nagpur", "नागपुर", "नागपूर", "medical square", "ajni", "sitabuldi", "440003"),
            landmark = t(
                lang,
                BilingualText("मेडिकल चौक, हनुमान नगर", "Medical Square, Hanuman Nagar"),
                BilingualText("मेडिकल चौक, हनुमान नगर", "Medical Square, Hanuman Nagar")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:30 से दोपहर 1:00 (सोम–शनि)", "8:30 AM – 1:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:३० ते दुपारी १:०० (सोम–शनि)", "8:30 AM – 1:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 कैजुअल्टी एवं ट्रॉमा सेंटर", "24x7 Casualty & Trauma Centre"),
                BilingualText("२४x७ आकस्मिक व ट्रॉमा केंद्र", "24x7 Casualty & Trauma Centre")
            ),
            registrationSteps = standardPublicSteps(lang, "मेन OPD बिल्डिंग ग्राउंड फ्लोर", "मुख्य ओपीडी इमारत तळमजला", "Main OPD Building Ground Floor"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_civil_nashik",
            name = t(
                lang,
                BilingualText("जिला सामान्य (सिविल) अस्पताल, नाशिक", "District Civil Hospital, Nashik"),
                BilingualText("जिल्हा शासकीय (सिव्हिल) रुग्णालय, नाशिक", "District Civil Hospital, Nashik")
            ),
            facilityType = t(
                lang,
                BilingualText("जिला सरकारी अस्पताल", "District General Public Hospital"),
                BilingualText("जिल्हा सामान्य शासकीय रुग्णालय", "District General Public Hospital")
            ),
            cityName = t(lang, BilingualText("नाशिक", "Nashik"), BilingualText("नाशिक", "Nashik")),
            stateName = t(lang, BilingualText("महाराष्ट्र", "Maharashtra"), BilingualText("महाराष्ट्र", "Maharashtra")),
            district = t(lang, BilingualText("नाशिक जिला", "Nashik District"), BilingualText("नाशिक जिल्हा", "Nashik District")),
            pinCode = "422002",
            latitude = 20.0018,
            longitude = 73.7798,
            searchableVillages = listOf("nashik", "nasik", "नाशिक", "trimbak", "panchavati", "422002"),
            landmark = t(
                lang,
                BilingualText("त्र्यंबक रोड, CBS बस स्टैंड के पास", "Trimbak Road, near CBS Bus Stand"),
                BilingualText("त्र्यंबक रोड, सीबीएस बस स्थानकाजवळ", "Trimbak Road, near CBS Bus Stand")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 1:30 (सोम–शनि)", "9:00 AM – 1:30 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी १:३० (सोम–शनि)", "9:00 AM – 1:30 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन चिकित्सा कक्ष", "24x7 Emergency Room"),
                BilingualText("२४x७ तातडीचा वैद्यकीय कक्ष", "24x7 Emergency Room")
            ),
            registrationSteps = standardPublicSteps(lang, "पंजीकरण खिड़की नं. 1–2", "नोंदणी खिडकी क्र. १–२", "Registration windows 1–2"),
            careLevelBadge = t(lang, BilingualText("जिला अस्पताल", "District Hospital"), BilingualText("जिल्हा रुग्णालय", "District Hospital"))
        ),
        HealthFacility(
            id = "hosp_ghati_aurangabad",
            name = t(
                lang,
                BilingualText("शासकीय मेडिकल कॉलेज एवं अस्पताल (घाटी), छत्रपति संभाजीनगर", "GMCH (Ghati Hospital), Chhatrapati Sambhajinagar"),
                BilingualText("शासकीय वैद्यकीय महाविद्यालय व रुग्णालय (घाटी), छत्रपती संभाजीनगर", "GMCH (Ghati Hospital), Chhatrapati Sambhajinagar")
            ),
            facilityType = t(
                lang,
                BilingualText("क्षेत्रीय सरकारी मेडिकल अस्पताल", "Regional Tertiary Public Hospital"),
                BilingualText("प्रादेशिक शासकीय वैद्यकीय रुग्णालय", "Regional Tertiary Public Hospital")
            ),
            cityName = t(lang, BilingualText("छत्रपति संभाजीनगर / औरंगाबाद", "Chhatrapati Sambhajinagar"), BilingualText("छत्रपती संभाजीनगर", "Chhatrapati Sambhajinagar")),
            stateName = t(lang, BilingualText("महाराष्ट्र", "Maharashtra"), BilingualText("महाराष्ट्र", "Maharashtra")),
            district = t(lang, BilingualText("छत्रपति संभाजीनगर", "Chhatrapati Sambhajinagar"), BilingualText("छत्रपती संभाजीनगर", "Chhatrapati Sambhajinagar")),
            pinCode = "431001",
            latitude = 19.8886,
            longitude = 75.3189,
            searchableVillages = listOf("aurangabad", "sambhajinagar", "chhatrapati sambhajinagar", "औरंगाबाद", "संभाजीनगर", "ghati", "431001"),
            landmark = t(
                lang,
                BilingualText("पंचाक्की रोड, घाटी परिसर", "Panchakki Road, Ghati Campus"),
                BilingualText("पाणचक्की रोड, घाटी परिसर", "Panchakki Road, Ghati Campus")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:30 से दोपहर 1:00 (सोम–शनि)", "8:30 AM – 1:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:३० ते दुपारी १:०० (सोम–शनि)", "8:30 AM – 1:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन विभाग", "24x7 Emergency Department"),
                BilingualText("२४x७ तातडीचा विभाग", "24x7 Emergency Department")
            ),
            registrationSteps = standardPublicSteps(lang, "ओपीडी प्रवेश हॉल", "ओपीडी प्रवेश हॉल", "OPD Entrance Hall"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_safdarjung_delhi",
            name = t(
                lang,
                BilingualText("सफदरजंग अस्पताल एवं AIIMS क्षेत्र, नई दिल्ली", "Safdarjung Hospital, New Delhi"),
                BilingualText("सफदरजंग रुग्णालय, नवी दिल्ली", "Safdarjung Hospital, New Delhi")
            ),
            facilityType = t(
                lang,
                BilingualText("केंद्रीय सरकारी क्षेत्रीय अस्पताल", "Central Govt. Tertiary Hospital"),
                BilingualText("केंद्रीय शासकीय प्रादेशिक रुग्णालय", "Central Govt. Tertiary Hospital")
            ),
            cityName = t(lang, BilingualText("नई दिल्ली", "New Delhi"), BilingualText("नवी दिल्ली", "New Delhi")),
            stateName = t(lang, BilingualText("दिल्ली", "Delhi"), BilingualText("दिल्ली", "Delhi")),
            district = t(lang, BilingualText("नई दिल्ली", "New Delhi"), BilingualText("नवी दिल्ली", "New Delhi")),
            pinCode = "110029",
            latitude = 28.5679,
            longitude = 77.2067,
            searchableVillages = listOf("delhi", "new delhi", "दिल्ली", "नई दिल्ली", "noida", "gurgaon", "gurugram", "faridabad", "ghaziabad", "110029"),
            landmark = t(
                lang,
                BilingualText("अंसारी नगर, एम्स मेट्रो स्टेशन के सामने", "Ansari Nagar, opposite AIIMS Metro Station"),
                BilingualText("अन्सारी नगर, एम्स मेट्रो स्थानकासमोर", "Ansari Nagar, opposite AIIMS Metro Station")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:00 से दोपहर 12:30 पंजीकरण (सोम–शनि)", "8:00 AM – 12:30 PM Registration (Mon–Sat)"),
                BilingualText("सकाळी ८:०० ते दुपारी १२:३० नोंदणी (सोम–शनि)", "8:00 AM – 12:30 PM Registration (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन ब्लॉक खुला", "24x7 Emergency Block Open"),
                BilingualText("२४x७ तातडीचा विभाग सुरू", "24x7 Emergency Block Open")
            ),
            registrationSteps = standardPublicSteps(lang, "न्यू OPD ब्लॉक निशुल्क पर्ची", "नवीन ओपीडी ब्लॉक मोफत पावती", "New OPD Block free slip"),
            careLevelBadge = t(lang, BilingualText("केंद्रीय अस्पताल", "Central Hospital"), BilingualText("केंद्रीय रुग्णालय", "Central Hospital"))
        ),
        HealthFacility(
            id = "hosp_kgmu_lucknow",
            name = t(
                lang,
                BilingualText("किंग जॉर्ज मेडिकल यूनिवर्सिटी (KGMU) अस्पताल, लखनऊ", "KGMU Hospital (Gandhi Memorial), Lucknow"),
                BilingualText("किंग जॉर्ज मेडिकल युनिव्हर्सिटी (KGMU) रुग्णालय, लखनौ", "KGMU Hospital (Gandhi Memorial), Lucknow")
            ),
            facilityType = t(
                lang,
                BilingualText("प्रमुख राज्य सरकारी मेडिकल अस्पताल", "State Govt. Tertiary Medical Hospital"),
                BilingualText("प्रमुख राज्य शासकीय वैद्यकीय रुग्णालय", "State Govt. Tertiary Medical Hospital")
            ),
            cityName = t(lang, BilingualText("लखनऊ", "Lucknow"), BilingualText("लखनौ", "Lucknow")),
            stateName = t(lang, BilingualText("उत्तर प्रदेश", "Uttar Pradesh"), BilingualText("उत्तर प्रदेश", "Uttar Pradesh")),
            district = t(lang, BilingualText("लखनऊ जिला", "Lucknow District"), BilingualText("लखनौ जिल्हा", "Lucknow District")),
            pinCode = "226003",
            latitude = 26.8693,
            longitude = 80.9163,
            searchableVillages = listOf("lucknow", "लखनऊ", "लखनौ", "chowk", "kanpur", "barabanki", "226003"),
            landmark = t(
                lang,
                BilingualText("शाह मीना रोड, चौक", "Shah Mina Road, Chowk"),
                BilingualText("शाह मीना रोड, चौक", "Shah Mina Road, Chowk")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:00 से दोपहर 2:00 (सोम–शनि)", "8:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:०० ते दुपारी २:०० (सोम–शनि)", "8:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 ट्रॉमा एवं आपातकालीन सेंटर", "24x7 Trauma & Emergency Centre"),
                BilingualText("२४x७ ट्रॉमा व तातडीचे केंद्र", "24x7 Trauma & Emergency Centre")
            ),
            registrationSteps = standardPublicSteps(lang, "न्यू OPD काउंटर पर्ची", "नवीन ओपीडी काउंटर पावती", "New OPD counter slip"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_bhu_varanasi",
            name = t(
                lang,
                BilingualText("सर सुंदरलाल अस्पताल (BHU), वाराणसी", "Sir Sunderlal Hospital (IMS-BHU), Varanasi"),
                BilingualText("सर सुंदरलाल रुग्णालय (IMS-BHU), वाराणसी", "Sir Sunderlal Hospital (IMS-BHU), Varanasi")
            ),
            facilityType = t(
                lang,
                BilingualText("केंद्रीय विश्वविद्यालय क्षेत्रीय अस्पताल", "Central University Regional Hospital"),
                BilingualText("केंद्रीय विद्यापीठ प्रादेशिक रुग्णालय", "Central University Regional Hospital")
            ),
            cityName = t(lang, BilingualText("वाराणसी", "Varanasi"), BilingualText("वाराणसी", "Varanasi")),
            stateName = t(lang, BilingualText("उत्तर प्रदेश", "Uttar Pradesh"), BilingualText("उत्तर प्रदेश", "Uttar Pradesh")),
            district = t(lang, BilingualText("वाराणसी जिला", "Varanasi District"), BilingualText("वाराणसी जिल्हा", "Varanasi District")),
            pinCode = "221005",
            latitude = 25.2764,
            longitude = 82.9999,
            searchableVillages = listOf("varanasi", "banaras", "kashi", "वाराणसी", "बनारस", "lanka", "221005"),
            landmark = t(
                lang,
                BilingualText("लंका गेट के पास, बीएचयू परिसर", "Near Lanka Gate, BHU Campus"),
                BilingualText("लंका गेटजवळ, बीएचयू परिसर", "Near Lanka Gate, BHU Campus")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:00 से दोपहर 1:30 (सोम–शनि)", "8:00 AM – 1:30 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:०० ते दुपारी १:३० (सोम–शनि)", "8:00 AM – 1:30 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन एवं ट्रॉमा सेवा", "24x7 Emergency & Trauma Care"),
                BilingualText("२४x७ तातडीची व ट्रॉमा सेवा", "24x7 Emergency & Trauma Care")
            ),
            registrationSteps = standardPublicSteps(lang, "OPD रजिस्ट्रेशन हॉल", "ओपीडी नोंदणी हॉल", "OPD Registration Hall"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_sms_jaipur",
            name = t(
                lang,
                BilingualText("सवाई मानसिंह (SMS) अस्पताल, जयपुर", "Sawai Man Singh (SMS) Hospital, Jaipur"),
                BilingualText("सवाई मानसिंग (SMS) रुग्णालय, जयपूर", "Sawai Man Singh (SMS) Hospital, Jaipur")
            ),
            facilityType = t(
                lang,
                BilingualText("प्रमुख राज्य सरकारी अस्पताल", "Major State Public Hospital"),
                BilingualText("प्रमुख राज्य शासकीय रुग्णालय", "Major State Public Hospital")
            ),
            cityName = t(lang, BilingualText("जयपुर", "Jaipur"), BilingualText("जयपूर", "Jaipur")),
            stateName = t(lang, BilingualText("राजस्थान", "Rajasthan"), BilingualText("राजस्थान", "Rajasthan")),
            district = t(lang, BilingualText("जयपुर जिला", "Jaipur District"), BilingualText("जयपूर जिल्हा", "Jaipur District")),
            pinCode = "302004",
            latitude = 26.9056,
            longitude = 75.8157,
            searchableVillages = listOf("jaipur", "जयपुर", "जयपूर", "tonk road", "jln marg", "302004"),
            landmark = t(
                lang,
                BilingualText("जवाहर लाल नेहरू मार्ग, रामबाग के पास", "JLN Marg, near Rambagh Circle"),
                BilingualText("जवाहरलाल नेहरू मार्ग, रामबागजवळ", "JLN Marg, near Rambagh Circle")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 8:00 से दोपहर 2:00 (सोम–शनि)", "8:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ८:०० ते दुपारी २:०० (सोम–शनि)", "8:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन एवं धनवंतरी ब्लॉक", "24x7 Emergency & Dhanvantari Block"),
                BilingualText("२४x७ तातडीचा व धन्वंतरी विभाग", "24x7 Emergency & Dhanvantari Block")
            ),
            registrationSteps = standardPublicSteps(lang, "धनवंतरी OPD निशुल्क पर्ची", "धन्वंतरी ओपीडी मोफत पावती", "Dhanvantari OPD free slip"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_hamidia_bhopal",
            name = t(
                lang,
                BilingualText("हमीदिया अस्पताल (गांधी मेडिकल कॉलेज), भोपाल", "Hamidia Hospital (GMC), Bhopal"),
                BilingualText("हमीदिया रुग्णालय (गांधी मेडिकल कॉलेज), भोपाळ", "Hamidia Hospital (GMC), Bhopal")
            ),
            facilityType = t(
                lang,
                BilingualText("क्षेत्रीय सरकारी मेडिकल अस्पताल", "Regional Govt. Medical Hospital"),
                BilingualText("प्रादेशिक शासकीय वैद्यकीय रुग्णालय", "Regional Govt. Medical Hospital")
            ),
            cityName = t(lang, BilingualText("भोपाल", "Bhopal"), BilingualText("भोपाळ", "Bhopal")),
            stateName = t(lang, BilingualText("मध्य प्रदेश", "Madhya Pradesh"), BilingualText("मध्य प्रदेश", "Madhya Pradesh")),
            district = t(lang, BilingualText("भोपाल जिला", "Bhopal District"), BilingualText("भोपाळ जिल्हा", "Bhopal District")),
            pinCode = "462001",
            latitude = 23.2610,
            longitude = 77.3905,
            searchableVillages = listOf("bhopal", "भोपाल", "भोपाळ", "royal market", "sultania", "462001"),
            landmark = t(
                lang,
                BilingualText("रॉयल मार्केट, सुल्तानिया रोड", "Royal Market, Sultania Road"),
                BilingualText("रॉयल मार्केट, सुल्तानिया रोड", "Royal Market, Sultania Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 2:00 (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी २:०० (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन एवं बुखार कक्ष", "24x7 Emergency & Fever Wing"),
                BilingualText("२४x७ तातडीचा व ताप कक्ष", "24x7 Emergency & Fever Wing")
            ),
            registrationSteps = standardPublicSteps(lang, "पंजीकरण काउंटर ब्लॉक A", "नोंदणी काउंटर ब्लॉक A", "Registration Counter Block A"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_my_indore",
            name = t(
                lang,
                BilingualText("महाराजा यशवंतराव (MY) अस्पताल, इंदौर", "Maharaja Yeshwantrao (MY) Hospital, Indore"),
                BilingualText("महाराजा यशवंतराव (MY) रुग्णालय, इंदूर", "Maharaja Yeshwantrao (MY) Hospital, Indore")
            ),
            facilityType = t(
                lang,
                BilingualText("क्षेत्रीय सरकारी अस्पताल", "Regional Govt. Teaching Hospital"),
                BilingualText("प्रादेशिक शासकीय रुग्णालय", "Regional Govt. Teaching Hospital")
            ),
            cityName = t(lang, BilingualText("इंदौर", "Indore"), BilingualText("इंदूर", "Indore")),
            stateName = t(lang, BilingualText("मध्य प्रदेश", "Madhya Pradesh"), BilingualText("मध्य प्रदेश", "Madhya Pradesh")),
            district = t(lang, BilingualText("इंदौर जिला", "Indore District"), BilingualText("इंदूर जिल्हा", "Indore District")),
            pinCode = "452001",
            latitude = 22.7124,
            longitude = 75.8819,
            searchableVillages = listOf("indore", "इंदौर", "इंदूर", "ujjain", "dewas", "452001"),
            landmark = t(
                lang,
                BilingualText("एबी रोड, एमजीएम मेडिकल कॉलेज के पास", "AB Road, near MGM Medical College"),
                BilingualText("एबी रोड, एमजीएम मेडिकल कॉलेजजवळ", "AB Road, near MGM Medical College")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 2:00 (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी २:०० (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन कैजुअल्टी", "24x7 Emergency Casualty"),
                BilingualText("२४x७ तातडीची सेवा", "24x7 Emergency Casualty")
            ),
            registrationSteps = standardPublicSteps(lang, "ग्राउंड फ्लोर OPD पर्ची", "तळमजला ओपीडी पावती", "Ground Floor OPD slip"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_pmch_patna",
            name = t(
                lang,
                BilingualText("पटना मेडिकल कॉलेज एवं अस्पताल (PMCH), पटना", "Patna Medical College & Hospital (PMCH), Patna"),
                BilingualText("पाटणा मेडिकल कॉलेज व रुग्णालय (PMCH), पाटणा", "Patna Medical College & Hospital (PMCH), Patna")
            ),
            facilityType = t(
                lang,
                BilingualText("प्रमुख राज्य सरकारी मेडिकल अस्पताल", "Major State Public Medical Hospital"),
                BilingualText("प्रमुख राज्य शासकीय वैद्यकीय रुग्णालय", "Major State Public Medical Hospital")
            ),
            cityName = t(lang, BilingualText("पटना", "Patna"), BilingualText("पाटणा", "Patna")),
            stateName = t(lang, BilingualText("बिहार", "Bihar"), BilingualText("बिहार", "Bihar")),
            district = t(lang, BilingualText("पटना जिला", "Patna District"), BilingualText("पाटणा जिल्हा", "Patna District")),
            pinCode = "800004",
            latitude = 25.6207,
            longitude = 85.1597,
            searchableVillages = listOf("patna", "पटना", "पाटणा", "ashok rajpath", "danapur", "800004"),
            landmark = t(
                lang,
                BilingualText("अशोक राजपथ, गांधी मैदान के पास", "Ashok Rajpath, near Gandhi Maidan"),
                BilingualText("अशोक राजपथ, गांधी मैदानाजवळ", "Ashok Rajpath, near Gandhi Maidan")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 2:00 (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी २:०० (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन विभाग", "24x7 Emergency Wing"),
                BilingualText("२४x७ तातडीचा विभाग", "24x7 Emergency Wing")
            ),
            registrationSteps = standardPublicSteps(lang, "मुख्य पंजीकरण काउंटर", "मुख्य नोंदणी काउंटर", "Main Registration Counter"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_civil_ahmedabad",
            name = t(
                lang,
                BilingualText("सिविल अस्पताल (असारवा), अहमदाबाद", "Civil Hospital (Asarwa), Ahmedabad"),
                BilingualText("सिव्हिल रुग्णालय (असारवा), अहमदाबाद", "Civil Hospital (Asarwa), Ahmedabad")
            ),
            facilityType = t(
                lang,
                BilingualText("क्षेत्रीय सरकारी मेडिकल अस्पताल", "Regional Govt. Medical Hospital"),
                BilingualText("प्रादेशिक शासकीय वैद्यकीय रुग्णालय", "Regional Govt. Medical Hospital")
            ),
            cityName = t(lang, BilingualText("अहमदाबाद", "Ahmedabad"), BilingualText("अहमदाबाद", "Ahmedabad")),
            stateName = t(lang, BilingualText("गुजरात", "Gujarat"), BilingualText("गुजरात", "Gujarat")),
            district = t(lang, BilingualText("अहमदाबाद जिला", "Ahmedabad District"), BilingualText("अहमदाबाद जिल्हा", "Ahmedabad District")),
            pinCode = "380016",
            latitude = 23.0526,
            longitude = 72.6029,
            searchableVillages = listOf("ahmedabad", "amdavad", "अहमदाबाद", "asarwa", "gandhinagar", "380016"),
            landmark = t(
                lang,
                BilingualText("असारवा रोड, बी.जे. मेडिकल कॉलेज परिसर", "Asarwa Road, B.J. Medical College Campus"),
                BilingualText("असारवा रोड, बी.जे. मेडिकल कॉलेज परिसर", "Asarwa Road, B.J. Medical College Campus")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 1:00 (सोम–शनि)", "9:00 AM – 1:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी १:०० (सोम–शनि)", "9:00 AM – 1:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 ट्रॉमा एवं आपातकालीन केंद्र", "24x7 Trauma & Emergency Centre"),
                BilingualText("२४x७ ट्रॉमा व तातडीचे केंद्र", "24x7 Trauma & Emergency Centre")
            ),
            registrationSteps = standardPublicSteps(lang, "OPD केस पेपर खिड़की", "ओपीडी केस पेपर खिडकी", "OPD case paper window"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_victoria_bengaluru",
            name = t(
                lang,
                BilingualText("विक्टोरिया अस्पताल (BMCRI), बेंगलुरु", "Victoria Hospital (BMCRI), Bengaluru"),
                BilingualText("व्हिक्टोरिया रुग्णालय (BMCRI), बेंगळुरू", "Victoria Hospital (BMCRI), Bengaluru")
            ),
            facilityType = t(
                lang,
                BilingualText("प्रमुख राज्य सरकारी अस्पताल", "Major State Public Hospital"),
                BilingualText("प्रमुख राज्य शासकीय रुग्णालय", "Major State Public Hospital")
            ),
            cityName = t(lang, BilingualText("बेंगलुरु", "Bengaluru"), BilingualText("बेंगळुरू", "Bengaluru")),
            stateName = t(lang, BilingualText("कर्नाटक", "Karnataka"), BilingualText("कर्नाटक", "Karnataka")),
            district = t(lang, BilingualText("बेंगलुरु शहरी", "Bengaluru Urban"), BilingualText("बेंगळुरू शहर", "Bengaluru Urban")),
            pinCode = "560002",
            latitude = 12.9634,
            longitude = 77.5738,
            searchableVillages = listOf("bengaluru", "bangalore", "बेंगलुरु", "बेंगळुरू", "kr market", "560002"),
            landmark = t(
                lang,
                BilingualText("के.आर. मार्केट के पास, फोर्ट रोड", "Near K.R. Market, Fort Road"),
                BilingualText("के.आर. मार्केटजवळ, फोर्ट रोड", "Near K.R. Market, Fort Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 1:30 (सोम–शनि)", "9:00 AM – 1:30 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी १:३० (सोम–शनि)", "9:00 AM – 1:30 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन एवं ट्रॉमा सेवा", "24x7 Casualty & Trauma Care"),
                BilingualText("२४x७ तातडीची व ट्रॉमा सेवा", "24x7 Casualty & Trauma Care")
            ),
            registrationSteps = standardPublicSteps(lang, "OPD ब्लॉक काउंटर", "ओपीडी ब्लॉक काउंटर", "OPD Block Counter"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_gandhi_hyderabad",
            name = t(
                lang,
                BilingualText("गांधी जनरल अस्पताल, हैदराबाद", "Gandhi General Hospital, Hyderabad"),
                BilingualText("गांधी सर्वोपचार रुग्णालय, हैदराबाद", "Gandhi General Hospital, Hyderabad")
            ),
            facilityType = t(
                lang,
                BilingualText("प्रमुख राज्य सरकारी अस्पताल", "Major State Public Hospital"),
                BilingualText("प्रमुख राज्य शासकीय रुग्णालय", "Major State Public Hospital")
            ),
            cityName = t(lang, BilingualText("हैदराबाद", "Hyderabad"), BilingualText("हैदराबाद", "Hyderabad")),
            stateName = t(lang, BilingualText("तेलंगाना", "Telangana"), BilingualText("तेलंगणा", "Telangana")),
            district = t(lang, BilingualText("हैदराबाद जिला", "Hyderabad District"), BilingualText("हैदराबाद जिल्हा", "Hyderabad District")),
            pinCode = "500003",
            latitude = 17.4246,
            longitude = 78.5044,
            searchableVillages = listOf("hyderabad", "secunderabad", "हैदराबाद", "सिकंदराबाद", "musheerabad", "500003"),
            landmark = t(
                lang,
                BilingualText("मुशीराबाद, सिकंदराबाद मुख्य मार्ग", "Musheerabad, Secunderabad Main Road"),
                BilingualText("मुशीराबाद, सिकंदराबाद मुख्य रस्ता", "Musheerabad, Secunderabad Main Road")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 2:00 (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी २:०० (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन विभाग", "24x7 Emergency Wing"),
                BilingualText("२४x७ तातडीचा विभाग", "24x7 Emergency Wing")
            ),
            registrationSteps = standardPublicSteps(lang, "OPD पंजीकरण डेस्क", "ओपीडी नोंदणी डेस्क", "OPD Registration Desk"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_rgggh_chennai",
            name = t(
                lang,
                BilingualText("राजीव गांधी सरकारी जनरल अस्पताल, चेन्नई", "Rajiv Gandhi Govt. General Hospital, Chennai"),
                BilingualText("राजीव गांधी शासकीय सर्वोपचार रुग्णालय, चेन्नई", "Rajiv Gandhi Govt. General Hospital, Chennai")
            ),
            facilityType = t(
                lang,
                BilingualText("प्रमुख राज्य सरकारी अस्पताल", "Major State Public Hospital"),
                BilingualText("प्रमुख राज्य शासकीय रुग्णालय", "Major State Public Hospital")
            ),
            cityName = t(lang, BilingualText("चेन्नई", "Chennai"), BilingualText("चेन्नई", "Chennai")),
            stateName = t(lang, BilingualText("तमिलनाडु", "Tamil Nadu"), BilingualText("तामिळनाडू", "Tamil Nadu")),
            district = t(lang, BilingualText("चेन्नई जिला", "Chennai District"), BilingualText("चेन्नई जिल्हा", "Chennai District")),
            pinCode = "600003",
            latitude = 13.0815,
            longitude = 80.2775,
            searchableVillages = listOf("chennai", "madras", "चेन्नई", "park town", "600003"),
            landmark = t(
                lang,
                BilingualText("पूनमल्ली हाई रोड, चेन्नई सेंट्रल के सामने", "Poonamallee High Road, opposite Chennai Central"),
                BilingualText("पूनमल्ली हाय रोड, चेन्नई सेंट्रलसमोर", "Poonamallee High Road, opposite Chennai Central")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 7:30 से दोपहर 12:00 (सोम–शनि)", "7:30 AM – 12:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ७:३० ते दुपारी १२:०० (सोम–शनि)", "7:30 AM – 12:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन एवं ट्रॉमा वार्ड", "24x7 Emergency & Trauma Ward"),
                BilingualText("२४x७ तातडीचा व ट्रॉमा विभाग", "24x7 Emergency & Trauma Ward")
            ),
            registrationSteps = standardPublicSteps(lang, "टावर ब्लॉक OPD काउंटर", "टॉवर ब्लॉक ओपीडी काउंटर", "Tower Block OPD Counter"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        ),
        HealthFacility(
            id = "hosp_sskm_kolkata",
            name = t(
                lang,
                BilingualText("एस.एस.के.एम. (SSKM / IPGME&R) अस्पताल, कोलकाता", "SSKM Hospital (IPGME&R), Kolkata"),
                BilingualText("एस.एस.के.एम. (SSKM / IPGME&R) रुग्णालय, कोलकाता", "SSKM Hospital (IPGME&R), Kolkata")
            ),
            facilityType = t(
                lang,
                BilingualText("प्रमुख राज्य सरकारी अस्पताल", "Major State Public Hospital"),
                BilingualText("प्रमुख राज्य शासकीय रुग्णालय", "Major State Public Hospital")
            ),
            cityName = t(lang, BilingualText("कोलकाता", "Kolkata"), BilingualText("कोलकाता", "Kolkata")),
            stateName = t(lang, BilingualText("पश्चिम बंगाल", "West Bengal"), BilingualText("पश्चिम बंगाल", "West Bengal")),
            district = t(lang, BilingualText("कोलकाता जिला", "Kolkata District"), BilingualText("कोलकाता जिल्हा", "Kolkata District")),
            pinCode = "700020",
            latitude = 22.5396,
            longitude = 88.3422,
            searchableVillages = listOf("kolkata", "calcutta", "कोलकाता", "howrah", "bhowanipore", "700020"),
            landmark = t(
                lang,
                BilingualText("ए.जे.सी. बोस रोड, भवानीपुर", "AJC Bose Road, Bhowanipore"),
                BilingualText("ए.जे.सी. बोस रोड, भवानीपूर", "AJC Bose Road, Bhowanipore")
            ),
            opdHours = t(
                lang,
                BilingualText("सुबह 9:00 से दोपहर 2:00 (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)"),
                BilingualText("सकाळी ९:०० ते दुपारी २:०० (सोम–शनि)", "9:00 AM – 2:00 PM (Mon–Sat)")
            ),
            emergencyHours = t(
                lang,
                BilingualText("24x7 आपातकालीन विभाग", "24x7 Emergency Department"),
                BilingualText("२४x७ तातडीचा विभाग", "24x7 Emergency Department")
            ),
            registrationSteps = standardPublicSteps(lang, "OPD टिकट काउंटर", "ओपीडी तिकीट काउंटर", "OPD Ticket Counter"),
            careLevelBadge = t(lang, BilingualText("क्षेत्रीय अस्पताल", "Regional Hospital"), BilingualText("प्रादेशिक रुग्णालय", "Regional Hospital"))
        )
    )

    fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }
}
