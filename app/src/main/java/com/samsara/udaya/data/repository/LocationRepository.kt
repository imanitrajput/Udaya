package com.samsara.udaya.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.samsara.udaya.domain.model.LocationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.ZoneId
import java.util.Locale
import kotlin.math.abs

class LocationRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cachedCities: List<LocationConfig>? = null

    /** Top Indian cities for quick offline selection. */
    suspend fun getBundledCities(): List<LocationConfig> = withContext(Dispatchers.IO) {
        cachedCities ?: runCatching {
            val raw = context.assets.open("cities.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<LocationConfig>>(raw)
        }.getOrDefault(listOf(LocationConfig.INDIA_DEFAULT)).also { cachedCities = it }
    }

    /**
     * Reads last known coarse location using Android's built-in [LocationManager]
     * (no Google Play Services dependency) and reverse-geocodes city/region/country
     * so any global location is cleanly labeled and pulls location-appropriate holidays.
     */
    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    suspend fun detectCoarseLocation(): LocationConfig? = withContext(Dispatchers.IO) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
        val providers = manager.getProviders(true)
        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || loc.accuracy < best.accuracy) {
                best = loc
            }
        }
        val detected = best ?: return@withContext null
        val zone = ZoneId.systemDefault().id

        // Try Android Geocoder first for accurate global city/state/country
        val address: Address? = if (Geocoder.isPresent()) {
            runCatching {
                Geocoder(context, Locale.ENGLISH)
                    .getFromLocation(detected.latitude, detected.longitude, 1)
                    ?.firstOrNull()
            }.getOrNull()
        } else null

        if (address != null) {
            val city = address.locality ?: address.subAdminArea ?: address.adminArea ?: "Current Location"
            val countryCode = address.countryCode?.uppercase(Locale.US) ?: Locale.getDefault().country.ifBlank { "IN" }
            val regionAbbrev = abbreviateAdminArea(address.adminArea, countryCode)
            val regionCode = if (!regionAbbrev.isNullOrBlank()) "$countryCode-$regionAbbrev" else countryCode
            return@withContext LocationConfig(
                id = "saved_${city.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_")}_$countryCode",
                name = city,
                regionLabel = regionAbbrev.orEmpty(),
                countryCode = countryCode,
                regionCode = regionCode,
                latitude = detected.latitude,
                longitude = detected.longitude,
                zoneId = zone,
                isAutoDetected = true
            )
        }

        // Fallback: match nearby bundled Indian city if close, otherwise store coordinates + timezone
        val cities = getBundledCities()
        val nearest = cities.minByOrNull { city ->
            val dLat = abs(city.latitude - detected.latitude)
            val dLon = abs(city.longitude - detected.longitude)
            dLat * dLat + dLon * dLon
        }
        if (nearest != null) {
            val distSq = (nearest.latitude - detected.latitude).let { it * it } +
                (nearest.longitude - detected.longitude).let { it * it }
            if (distSq < 1.0) {
                return@withContext nearest.copy(
                    latitude = detected.latitude,
                    longitude = detected.longitude,
                    zoneId = zone,
                    isAutoDetected = true
                )
            }
        }

        val country = Locale.getDefault().country.ifBlank { "IN" }
        LocationConfig(
            id = "saved_${"%.2f".format(Locale.US, detected.latitude)}_${"%.2f".format(Locale.US, detected.longitude)}",
            name = zone.substringAfterLast('/').replace('_', ' '),
            regionLabel = country,
            countryCode = country,
            regionCode = country,
            latitude = detected.latitude,
            longitude = detected.longitude,
            zoneId = zone,
            isAutoDetected = true
        )
    }

    private fun abbreviateAdminArea(adminArea: String?, countryCode: String): String? {
        if (adminArea.isNullOrBlank()) return null
        val lower = adminArea.lowercase(Locale.US)
        return when {
            countryCode == "AU" && "new south wales" in lower -> "NSW"
            countryCode == "AU" && "victoria" in lower -> "VIC"
            countryCode == "AU" && "queensland" in lower -> "QLD"
            countryCode == "AU" && "western australia" in lower -> "WA"
            countryCode == "AU" && "south australia" in lower -> "SA"
            countryCode == "AU" && "tasmania" in lower -> "TAS"
            countryCode == "AU" && "australian capital" in lower -> "ACT"
            countryCode == "AU" && "northern territory" in lower -> "NT"
            countryCode == "IN" && "haryana" in lower -> "HR"
            countryCode == "IN" && "delhi" in lower -> "DL"
            countryCode == "IN" && "punjab" in lower -> "PB"
            countryCode == "IN" && "maharashtra" in lower -> "MH"
            countryCode == "IN" && "karnataka" in lower -> "KA"
            countryCode == "IN" && "tamil nadu" in lower -> "TN"
            countryCode == "IN" && "gujarat" in lower -> "GJ"
            countryCode == "IN" && "west bengal" in lower -> "WB"
            countryCode == "IN" && "uttar pradesh" in lower -> "UP"
            countryCode == "IN" && "rajasthan" in lower -> "RJ"
            countryCode == "IN" && "kerala" in lower -> "KL"
            countryCode == "IN" && "telangana" in lower -> "TS"
            countryCode == "IN" && "bihar" in lower -> "BR"
            adminArea.length <= 4 -> adminArea.uppercase(Locale.US)
            else -> adminArea
        }
    }
}
