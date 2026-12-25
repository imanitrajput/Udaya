package com.samsara.udaya.data.remote

import com.samsara.udaya.domain.model.HolidayCategory
import com.samsara.udaya.domain.model.HolidayItem
import com.samsara.udaya.domain.model.LocationConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate

interface HolidayRemoteDataSource {
    suspend fun fetchPublicHolidays(year: Int, location: LocationConfig): Result<List<HolidayItem>>
}

@Serializable
private data class NagerHolidayDto(
    val date: String,
    val localName: String,
    val name: String,
    val countryCode: String,
    val global: Boolean = true,
    val counties: List<String>? = null
)

/**
 * Zero-API-key, privacy-respecting public holiday sync via Nager.Date.
 * Automatically filters state-specific holidays (e.g., AU-NSW) when counties are provided.
 * Falls back silently to Room/local seed when offline or for unsupported countries.
 */
class NagerDateHolidayClient : HolidayRemoteDataSource {

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 5_000
            requestTimeoutMillis = 8_000
        }
    }

    override suspend fun fetchPublicHolidays(year: Int, location: LocationConfig): Result<List<HolidayItem>> =
        runCatching {
            val country = location.countryCode.uppercase()
            val response: List<NagerHolidayDto> =
                client.get("https://date.nager.at/api/v3/PublicHolidays/$year/$country").body()

            response.filter { dto ->
                dto.global || dto.counties == null || dto.counties.any {
                    it.equals(location.regionCode, ignoreCase = true)
                }
            }.map { dto ->
                val date = LocalDate.parse(dto.date)
                val isIndia = country == "IN"
                val subtitle = if (dto.global) {
                    if (isIndia) "India National Holiday" else "${location.countryCode} Public Holiday"
                } else {
                    "${location.regionCode} Public Holiday"
                }
                HolidayItem(
                    id = "remote_${country}_${dto.date}_${dto.name.lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
                    title = dto.localName.ifBlank { dto.name },
                    subtitle = subtitle,
                    date = date,
                    category = if (isIndia) HolidayCategory.INDIA_NATIONAL else HolidayCategory.GLOBAL_PUBLIC,
                    regionCode = if (dto.global) country else location.regionCode
                )
            }
        }
}
