package com.lifeos.app.data.remote.stock

import com.lifeos.app.data.local.entity.StockHoldingEntity
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockQuoteRepository @Inject constructor(
    private val api: StockApi
) {
    private val _quotes = MutableStateFlow<Map<String, StockQuote>>(emptyMap())
    val quotes = _quotes.asStateFlow()

    suspend fun refresh(holdings: List<StockHoldingEntity>): Map<String, StockQuote> {
        val tickers = holdings.map { it.ticker.trim().uppercase() }.filter { it.isNotBlank() }.distinct()
        if (tickers.isEmpty()) return _quotes.value

        val now = System.currentTimeMillis()
        val current = _quotes.value
        val stale = tickers.filter { ticker ->
            val quote = current[ticker]
            quote == null || now - quote.fetchedAt > CACHE_TTL_MS
        }
        if (stale.isEmpty()) return current

        val fetched = coroutineScope {
            stale.map { ticker ->
                async { ticker to api.getQuote(ticker) }
            }.awaitAll()
        }
        val updated = _quotes.value.toMutableMap()
        fetched.forEach { (ticker, quote) ->
            if (quote != null) updated[ticker] = quote
        }
        _quotes.value = updated
        return updated
    }

    fun quoteFor(ticker: String): StockQuote? = _quotes.value[ticker.trim().uppercase()]

    private companion object {
        const val CACHE_TTL_MS = 60_000L
    }
}
