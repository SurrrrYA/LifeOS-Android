package com.lifeos.app.data.remote.stock

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockApi @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    private data class CacheEntry(val quote: StockQuote, val cachedAt: Long)

    private val cache = ConcurrentHashMap<String, CacheEntry>()
    private val cacheDurationMs = 60_000L

    fun normalizeTicker(raw: String): String {
        val ticker = raw.trim().uppercase()
        return when {
            ticker.isEmpty() -> ticker
            ticker.contains(".") -> ticker
            Regex("^[A-Z]{4}$").matches(ticker) -> "$ticker.JK"
            else -> ticker
        }
    }

    suspend fun getQuote(rawTicker: String): StockQuote? = withContext(Dispatchers.IO) {
        val symbol = normalizeTicker(rawTicker)
        if (symbol.isBlank() || symbol == ".JK") return@withContext null

        val cached = cache[symbol]
        if (cached != null && System.currentTimeMillis() - cached.cachedAt < cacheDurationMs) {
            return@withContext cached.quote
        }

        val quote = fetchQuote(symbol)
        if (quote != null) {
            cache[symbol] = CacheEntry(quote, System.currentTimeMillis())
            quote
        } else {
            cached?.quote
        }
    }

    private fun fetchQuote(symbol: String): StockQuote? {
        val request = Request.Builder()
            .url("https://query1.finance.yahoo.com/v8/finance/chart/$symbol?interval=1d&range=5d")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            .header("Accept", "application/json")
            .build()
        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                val parsed = json.decodeFromString<YahooChartResponse>(body)
                val meta = parsed.chart?.result?.firstOrNull()?.meta ?: return@use null
                val price = meta.regularMarketPrice ?: return@use null
                StockQuote(
                    ticker = symbol.removeSuffix(".JK"),
                    symbol = symbol,
                    price = price,
                    previousClose = meta.previousClose,
                    companyName = meta.shortName,
                    currency = meta.currency,
                    fetchedAt = System.currentTimeMillis()
                )
            }
        }.getOrNull()
    }
}
