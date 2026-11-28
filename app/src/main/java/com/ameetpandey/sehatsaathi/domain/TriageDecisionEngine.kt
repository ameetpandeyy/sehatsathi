package com.ameetpandey.sehatsaathi.domain

import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.CareOutcome
import com.ameetpandey.sehatsaathi.model.HealthFacility
import com.ameetpandey.sehatsaathi.model.TriageAnswer
import com.ameetpandey.sehatsaathi.model.TriageQuestionId

sealed class TriageStepDecision {
    data class AdvanceToQuestion(val nextQuestionIndex: Int) : TriageStepDecision()
    data object ProceedToLocationLookup : TriageStepDecision()
    data class EscalateImmediate(val outcome: CareOutcome) : TriageStepDecision()
}

object TriageDecisionEngine {

    /**
     * Deterministic adult-fever decision tree.
     * Safety invariants:
     * 1. Any YES triggers UrgentEscalation immediately and skips routine facility lookup.
     * 2. Any UNKNOWN (not sure / unresolved critical answer) NEVER defaults to NO —
     *    it triggers UnclearSafetyEscalation immediately.
     * 3. Only explicit NO across all 3 safety checks reaches Routine Facility Lookup.
     */
    fun evaluateStep(
        questionIndex: Int,
        questionId: TriageQuestionId,
        answer: TriageAnswer,
        language: AppLanguage
    ): TriageStepDecision {
        return when (answer) {
            TriageAnswer.YES -> {
                TriageStepDecision.EscalateImmediate(
                    SehatScriptCatalog.buildUrgentOutcome(language, questionId)
                )
            }
            TriageAnswer.UNKNOWN -> {
                TriageStepDecision.EscalateImmediate(
                    SehatScriptCatalog.buildUnclearOutcome(language, questionId)
                )
            }
            TriageAnswer.NO -> {
                val totalQuestions = SehatScriptCatalog.triageQuestions(language).size
                if (questionIndex + 1 < totalQuestions) {
                    TriageStepDecision.AdvanceToQuestion(questionIndex + 1)
                } else {
                    TriageStepDecision.ProceedToLocationLookup
                }
            }
        }
    }

    fun findMatchingFacility(rawLocation: String, language: AppLanguage): HealthFacility? {
        val cleaned = BilingualNluParser.extractLocationQuery(rawLocation).lowercase()
        if (cleaned.isBlank()) return null

        val digits = cleaned.filter { it.isDigit() }
        val facilities = SehatScriptCatalog.healthFacilities(language)

        // Exact PIN match first
        if (digits.length == 6) {
            facilities.firstOrNull { it.pinCode == digits }?.let { return it }
        }

        // Village / town / city / district substring or token match
        return facilities.firstOrNull { facility ->
            facility.cityName.romanized.lowercase() == cleaned ||
                facility.cityName.devanagari.lowercase() == cleaned ||
                facility.searchableVillages.any { alias ->
                    val normAlias = alias.lowercase()
                    cleaned == normAlias || cleaned.contains(normAlias) || (cleaned.length >= 4 && normAlias.contains(cleaned))
                }
        }
    }

    data class NearestFacilityMatch(
        val facility: HealthFacility,
        val distanceKm: Double
    )

    /**
     * Suggests the nearest public health facility from the India regional hospital & PHC directory.
     * Prefers an exact detected-city match if within 80 km, otherwise picks the closest facility by
     * Haversine distance from the user's coarse coordinates.
     */
    fun findNearestFacility(
        latitude: Double,
        longitude: Double,
        detectedCity: String?,
        language: AppLanguage
    ): NearestFacilityMatch {
        val facilities = SehatScriptCatalog.healthFacilities(language)
        val ranked = facilities.map { facility ->
            val distance = com.ameetpandey.sehatsaathi.data.RegionalHospitalDirectory.haversineDistanceKm(
                latitude,
                longitude,
                facility.latitude,
                facility.longitude
            )
            NearestFacilityMatch(facility = facility, distanceKm = distance)
        }.sortedBy { it.distanceKm }

        val normalizedCity = detectedCity?.trim()?.lowercase().orEmpty()
        if (normalizedCity.isNotBlank()) {
            val cityMatch = ranked.firstOrNull { match ->
                match.distanceKm <= 80.0 && (
                    match.facility.cityName.romanized.lowercase().contains(normalizedCity) ||
                        normalizedCity.contains(match.facility.cityName.romanized.lowercase()) ||
                        match.facility.searchableVillages.any { alias ->
                            val norm = alias.lowercase()
                            normalizedCity == norm || normalizedCity.contains(norm)
                        }
                    )
            }
            if (cityMatch != null) return cityMatch
        }

        return ranked.first()
    }
}
