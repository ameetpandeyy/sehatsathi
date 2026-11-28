package com.ameetpandey.sehatsaathi.location

import com.ameetpandey.sehatsaathi.BuildConfig
import com.ameetpandey.sehatsaathi.data.RegionalHospitalDirectory
import com.ameetpandey.sehatsaathi.data.SehatScriptCatalog
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.CarePlaceCategory
import com.ameetpandey.sehatsaathi.model.CareSectorFilter
import com.ameetpandey.sehatsaathi.model.NearbyCarePlace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

interface NearbyCareLookupProvider {
    val hasValidGoogleMapsKey: Boolean
    suspend fun fetchNearbyCarePlaces(
        latitude: Double,
        longitude: Double,
        language: AppLanguage
    ): List<NearbyCarePlace>
}

/**
 * Real nearby healthcare discovery service covering Hospitals, Clinics, and Diagnostic/Pathology Labs
 * across both Government and Private sectors:
 * 1. Uses Google Places Nearby Search API when MAPS_API_KEY is configured in AI Studio Secrets.
 * 2. Uses live OpenStreetMap Overpass API as a real-time public fallback so nearby private/govt
 *    hospitals, clinics, and labs load immediately even before a Maps key is supplied.
 * 3. Always merges nearby Indian Regional Public Hospitals from the built-in directory for reliability.
 */
class RealNearbyCareLookupService : NearbyCareLookupProvider {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .build()

    override val hasValidGoogleMapsKey: Boolean
        get() {
            val key = BuildConfig.MAPS_API_KEY.trim()
            return key.isNotBlank() &&
                !key.equals("MAPS_API_KEY_DEFAULT_VALUE", ignoreCase = true) &&
                !key.startsWith("YOUR_", ignoreCase = true)
        }

    override suspend fun fetchNearbyCarePlaces(
        latitude: Double,
        longitude: Double,
        language: AppLanguage
    ): List<NearbyCarePlace> = withContext(Dispatchers.IO) {
        val collected = mutableListOf<NearbyCarePlace>()

        if (hasValidGoogleMapsKey) {
            collected += fetchFromGooglePlaces(latitude, longitude, BuildConfig.MAPS_API_KEY.trim())
        }

        if (collected.size < 6) {
            collected += fetchFromOpenStreetMapOverpass(latitude, longitude)
        }

        // Always include nearby regional public hospitals from our built-in Indian directory
        collected += nearbyDirectoryFacilities(latitude, longitude, language)

        deduplicateAndSort(collected)
    }

    private suspend fun fetchFromGooglePlaces(
        latitude: Double,
        longitude: Double,
        apiKey: String
    ): List<NearbyCarePlace> = coroutineScope {
        val hospitalDeferred = async {
            queryGooglePlacesEndpoint(
                latitude = latitude,
                longitude = longitude,
                radiusMeters = 8000,
                type = "hospital",
                keyword = null,
                category = CarePlaceCategory.HOSPITAL,
                apiKey = apiKey
            )
        }
        val clinicDeferred = async {
            queryGooglePlacesEndpoint(
                latitude = latitude,
                longitude = longitude,
                radiusMeters = 6000,
                type = "doctor",
                keyword = "clinic health center",
                category = CarePlaceCategory.CLINIC,
                apiKey = apiKey
            )
        }
        val labDeferred = async {
            queryGooglePlacesEndpoint(
                latitude = latitude,
                longitude = longitude,
                radiusMeters = 7000,
                type = null,
                keyword = "pathology diagnostic lab blood test",
                category = CarePlaceCategory.LAB,
                apiKey = apiKey
            )
        }

        hospitalDeferred.await() + clinicDeferred.await() + labDeferred.await()
    }

    private fun queryGooglePlacesEndpoint(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int,
        type: String?,
        keyword: String?,
        category: CarePlaceCategory,
        apiKey: String
    ): List<NearbyCarePlace> {
        return try {
            val urlBuilder = StringBuilder(
                "https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=$latitude,$longitude&radius=$radiusMeters"
            )
            if (!type.isNullOrBlank()) {
                urlBuilder.append("&type=").append(URLEncoder.encode(type, "UTF-8"))
            }
            if (!keyword.isNullOrBlank()) {
                urlBuilder.append("&keyword=").append(URLEncoder.encode(keyword, "UTF-8"))
            }
            urlBuilder.append("&key=").append(URLEncoder.encode(apiKey, "UTF-8"))

            val request = Request.Builder()
                .url(urlBuilder.toString())
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()

                val root = JSONObject(body)
                val status = root.optString("status")
                if (status != "OK" && status != "ZERO_RESULTS") return emptyList()

                val results = root.optJSONArray("results") ?: return emptyList()
                val list = mutableListOf<NearbyCarePlace>()
                val limit = minOf(results.length(), 12)
                for (i in 0 until limit) {
                    val item = results.optJSONObject(i) ?: continue
                    val name = item.optString("name").trim()
                    if (name.isBlank()) continue
                    val loc = item.optJSONObject("geometry")?.optJSONObject("location") ?: continue
                    val lat = loc.optDouble("lat", Double.NaN)
                    val lng = loc.optDouble("lng", Double.NaN)
                    if (lat.isNaN() || lng.isNaN()) continue

                    val vicinity = item.optString("vicinity").ifBlank { item.optString("formatted_address") }
                    val openNow = item.optJSONObject("opening_hours")?.let {
                        if (it.has("open_now")) it.optBoolean("open_now") else null
                    }
                    val rating = if (item.has("rating")) item.optDouble("rating") else null
                    val placeId = item.optString("place_id").ifBlank { "gp_${i}_${lat}_${lng}" }

                    val resolvedCategory = refineCategory(name, category)
                    val resolvedSector = classifySector(name, vicinity, operatorHint = null)
                    val dist = RegionalHospitalDirectory.haversineDistanceKm(latitude, longitude, lat, lng)

                    list += NearbyCarePlace(
                        id = "gp_$placeId",
                        name = name,
                        category = resolvedCategory,
                        sector = resolvedSector,
                        address = vicinity.ifBlank { "Near your location" },
                        latitude = lat,
                        longitude = lng,
                        distanceKm = dist,
                        isOpenNow = openNow,
                        rating = rating,
                        sourceLabel = "Google Places"
                    )
                }
                list
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchFromOpenStreetMapOverpass(
        latitude: Double,
        longitude: Double
    ): List<NearbyCarePlace> {
        val radius = 6000
        val overpassQuery = """
            [out:json][timeout:10];
            (
              nwr["amenity"~"^(hospital|clinic|doctors)$"](around:$radius,$latitude,$longitude);
              nwr["healthcare"~"^(hospital|clinic|laboratory|doctor)$"](around:$radius,$latitude,$longitude);
            );
            out center 35;
        """.trimIndent()

        return try {
            val requestBody = "data=${URLEncoder.encode(overpassQuery, "UTF-8")}"
                .toRequestBody("application/x-www-form-urlencoded".toMediaType())
            val request = Request.Builder()
                .url("https://overpass-api.de/api/interpreter")
                .header("User-Agent", "SehatSaathiAndroid/3.0")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()

                val elements = JSONObject(body).optJSONArray("elements") ?: return emptyList()
                val places = mutableListOf<NearbyCarePlace>()
                for (i in 0 until elements.length()) {
                    val el = elements.optJSONObject(i) ?: continue
                    val tags = el.optJSONObject("tags") ?: continue
                    val name = tags.optString("name").trim()
                    if (name.isBlank()) continue

                    val center = el.optJSONObject("center")
                    val lat = center?.optDouble("lat", Double.NaN) ?: el.optDouble("lat", Double.NaN)
                    val lng = center?.optDouble("lon", Double.NaN) ?: el.optDouble("lon", Double.NaN)
                    if (lat.isNaN() || lng.isNaN()) continue

                    val amenity = tags.optString("amenity").lowercase(Locale.US)
                    val healthcare = tags.optString("healthcare").lowercase(Locale.US)
                    val baseCategory = when {
                        healthcare == "laboratory" || name.contains("lab", ignoreCase = true) ||
                            name.contains("diagnostic", ignoreCase = true) ||
                            name.contains("pathology", ignoreCase = true) -> CarePlaceCategory.LAB
                        amenity == "hospital" || healthcare == "hospital" -> CarePlaceCategory.HOSPITAL
                        else -> CarePlaceCategory.CLINIC
                    }

                    val operatorHint = listOf(
                        tags.optString("operator:type"),
                        tags.optString("operator"),
                        tags.optString("ownership")
                    ).joinToString(" ")

                    val addressParts = listOf(
                        tags.optString("addr:street"),
                        tags.optString("addr:suburb"),
                        tags.optString("addr:city"),
                        tags.optString("addr:postcode")
                    ).filter { it.isNotBlank() }
                    val address = addressParts.joinToString(", ").ifBlank {
                        tags.optString("addr:full").ifBlank { "Nearby medical facility" }
                    }
                    val pin = tags.optString("addr:postcode").takeIf { it.length == 6 && it.all { c -> c.isDigit() } }

                    val dist = RegionalHospitalDirectory.haversineDistanceKm(latitude, longitude, lat, lng)
                    places += NearbyCarePlace(
                        id = "osm_${el.optLong("id", i.toLong())}",
                        name = name,
                        category = refineCategory(name, baseCategory),
                        sector = classifySector(name, address, operatorHint),
                        address = address,
                        latitude = lat,
                        longitude = lng,
                        distanceKm = dist,
                        sourceLabel = "OpenStreetMap",
                        pinCode = pin
                    )
                }
                places
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun nearbyDirectoryFacilities(
        latitude: Double,
        longitude: Double,
        language: AppLanguage
    ): List<NearbyCarePlace> {
        return SehatScriptCatalog.healthFacilities(language)
            .map { facility ->
                val dist = RegionalHospitalDirectory.haversineDistanceKm(
                    latitude,
                    longitude,
                    facility.latitude,
                    facility.longitude
                )
                NearbyCarePlace(
                    id = "dir_${facility.id}",
                    name = "${facility.name.romanized} (${facility.cityName.romanized})",
                    category = CarePlaceCategory.HOSPITAL,
                    sector = CareSectorFilter.GOVERNMENT,
                    address = "${facility.landmark.romanized} • PIN ${facility.pinCode}",
                    latitude = facility.latitude,
                    longitude = facility.longitude,
                    distanceKm = dist,
                    isOpenNow = true,
                    sourceLabel = "Public Directory",
                    pinCode = facility.pinCode
                )
            }
            .sortedBy { it.distanceKm }
            .take(8)
    }

    private fun refineCategory(name: String, fallback: CarePlaceCategory): CarePlaceCategory {
        val lower = name.lowercase(Locale.US)
        return when {
            lower.contains("lab") || lower.contains("diagnostic") || lower.contains("pathology") ||
                lower.contains("imaging") || lower.contains("scan") || lower.contains("blood test") ||
                lower.contains("dr lal") || lower.contains("thyrocare") || lower.contains("metropolis") ||
                lower.contains("srl") -> CarePlaceCategory.LAB
            lower.contains("clinic") || lower.contains("polyclinic") || lower.contains("dispensary") ||
                lower.contains("nursing home") || lower.contains("doctor") -> CarePlaceCategory.CLINIC
            lower.contains("hospital") || lower.contains("medical college") || lower.contains("aiims") ||
                lower.contains("phc") || lower.contains("chc") || lower.contains("health centre") -> CarePlaceCategory.HOSPITAL
            else -> fallback
        }
    }

    private fun classifySector(
        name: String,
        address: String,
        operatorHint: String?
    ): CareSectorFilter {
        val combined = "$name $address ${operatorHint.orEmpty()}".lowercase(Locale.US)
        val govtKeywords = listOf(
            "government", "govt", "public", "civil hospital", "district hospital", "municipal",
            "corporation", "bmc", "pmc", "mcd", "ndmc", "aiims", "safdarjung", "sassoon", "kem",
            "kgmu", "pmch", "gmch", "esic", "esi hospital", "cantonment", "railway hospital",
            "primary health", "community health", "phc", "chc", "mohalla clinic", "sarkari",
            "medical college", "sub district", "taluka", "uphc", "aayushman"
        )
        return if (govtKeywords.any { combined.contains(it) }) {
            CareSectorFilter.GOVERNMENT
        } else {
            CareSectorFilter.PRIVATE
        }
    }

    private fun deduplicateAndSort(raw: List<NearbyCarePlace>): List<NearbyCarePlace> {
        val deduped = mutableListOf<NearbyCarePlace>()
        for (candidate in raw.sortedBy { it.distanceKm }) {
            val normName = candidate.name.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
            val alreadyExists = deduped.any { existing ->
                val existingNorm = existing.name.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
                val veryClose = abs(existing.latitude - candidate.latitude) < 0.0012 &&
                    abs(existing.longitude - candidate.longitude) < 0.0012
                normName == existingNorm || (veryClose && (normName.contains(existingNorm) || existingNorm.contains(normName)))
            }
            if (!alreadyExists) {
                deduped += candidate
            }
        }
        return deduped.sortedBy { it.distanceKm }
    }
}

class NoOpNearbyCareLookupService : NearbyCareLookupProvider {
    override val hasValidGoogleMapsKey: Boolean = false
    override suspend fun fetchNearbyCarePlaces(
        latitude: Double,
        longitude: Double,
        language: AppLanguage
    ): List<NearbyCarePlace> = emptyList()
}
