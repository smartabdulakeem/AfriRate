package com.afrirate.app.data.network

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class RateSnapshot(
    val usdRates: Map<String, Double>,
    val updatedAtEpochMillis: Long,
    val sourceLabel: String,
    val isOfflineBaseline: Boolean = false
)

@Serializable
private data class OpenErApiResponse(
    val result: String = "",
    @SerialName("time_last_update_unix")
    val timeLastUpdateUnix: Long = 0L,
    val rates: Map<String, Double> = emptyMap()
)

object ExchangeRateParser {
    private val json = Json { ignoreUnknownKeys = true }
    private val requiredCodes = listOf("GHS", "NGN", "EUR", "CNY")

    private fun isValidRate(v: Double?): Boolean = v != null && v > 0.0 && v.isFinite()

    fun parseOpenErApi(rawJson: String, fallbackEpochMillis: Long = System.currentTimeMillis()): RateSnapshot? {
        return try {
            val trimmed = rawJson.trimStart()
            if (!trimmed.startsWith("{")) return null
            val parsed = json.decodeFromString(OpenErApiResponse.serializer(), trimmed)
            if (parsed.result != "success" || parsed.rates.isEmpty()) return null
            val cleanRates = buildMap<String, Double> {
                for ((k, v) in parsed.rates) {
                    if (k.length in 3..5 && isValidRate(v)) {
                        put(k.uppercase(), v)
                    }
                }
                put("USD", 1.0)
            }
            if (requiredCodes.any { !cleanRates.containsKey(it) }) return null
            val updatedMillis = if (parsed.timeLastUpdateUnix > 0L) {
                parsed.timeLastUpdateUnix * 1000L
            } else {
                fallbackEpochMillis
            }
            RateSnapshot(
                usdRates = cleanRates,
                updatedAtEpochMillis = updatedMillis,
                sourceLabel = "ExchangeRate-API",
                isOfflineBaseline = false
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Parses backup `@fawazahmed0/currency-api` JSON format:
     * `{ "date": "2026-12-22", "usd": { "ghs": 12.06, "ngn": 1387.05, ... } }`
     */
    fun parseCurrencyApiBackup(rawJson: String, nowEpochMillis: Long = System.currentTimeMillis()): RateSnapshot? {
        return try {
            val trimmed = rawJson.trimStart()
            if (!trimmed.startsWith("{")) return null
            val root = json.parseToJsonElement(trimmed).jsonObject
            val usdObj = root["usd"]?.jsonObject ?: return null
            val cleanRates = buildMap<String, Double> {
                for ((k, v) in usdObj) {
                    val value = v.jsonPrimitive.doubleOrNull
                    if (k.length in 3..5 && isValidRate(value)) {
                        put(k.uppercase(), value!!)
                    }
                }
                put("USD", 1.0)
            }
            if (requiredCodes.any { !cleanRates.containsKey(it) }) return null
            RateSnapshot(
                usdRates = cleanRates,
                updatedAtEpochMillis = nowEpochMillis,
                sourceLabel = "Currency API (Backup)",
                isOfflineBaseline = false
            )
        } catch (_: Exception) {
            null
        }
    }
}

class ExchangeRateApi {
    companion object {
        const val PRIMARY_URL = "https://open.er-api.com/v6/latest/USD"
        const val BACKUP_URL = "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json"
        private const val CONNECT_TIMEOUT_MS = 8_000
        private const val READ_TIMEOUT_MS = 10_000
        private const val MAX_RESPONSE_BYTES = 512 * 1024 // 512 KB cap
    }

    suspend fun fetchLatestUsdRates(): Result<RateSnapshot> = withContext(Dispatchers.IO) {
        // 1. Primary: open.er-api.com (no API key, daily official mid-market updates)
        try {
            val body = httpGet(PRIMARY_URL)
            val snapshot = ExchangeRateParser.parseOpenErApi(body)
            if (snapshot != null) {
                return@withContext Result.success(snapshot)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            // Fall through to backup CDN
        }

        // 2. Backup: jsDelivr currency-api mirror
        try {
            val body = httpGet(BACKUP_URL)
            val snapshot = ExchangeRateParser.parseCurrencyApiBackup(body)
            if (snapshot != null) {
                return@withContext Result.success(snapshot)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            return@withContext Result.failure(e)
        }

        Result.failure(IllegalStateException("Unable to parse exchange rate response."))
    }

    private fun httpGet(urlString: String): String {
        val url = URL(urlString)
        require(url.protocol.equals("https", ignoreCase = true)) { "HTTPS required" }
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "AfriRate/1.0 (Android)")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            connection.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = input.read(buf)
                    if (read == -1) break
                    total += read
                    if (total > MAX_RESPONSE_BYTES) {
                        throw IllegalStateException("Response exceeded safe size limit")
                    }
                    out.write(buf, 0, read)
                }
                return out.toString(Charsets.UTF_8.name())
            }
        } finally {
            connection.disconnect()
        }
    }
}
