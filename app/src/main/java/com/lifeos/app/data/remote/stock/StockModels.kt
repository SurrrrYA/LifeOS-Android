package com.lifeos.app.data.remote.stock

import kotlinx.serialization.Serializable

@Serializable
data class StockQuote(
    val ticker: String,
    val symbol: String,
    val price: Double,
    val previousClose: Double? = null,
    val companyName: String? = null,
    val currency: String? = null,
    val fetchedAt: Long = System.currentTimeMillis()
)

@Serializable
internal data class YahooChartResponse(
    val chart: YahooChart? = null
)

@Serializable
internal data class YahooChart(
    val result: List<YahooResult>? = null,
    val error: YahooError? = null
)

@Serializable
internal data class YahooResult(
    val meta: YahooMeta? = null
)

@Serializable
internal data class YahooMeta(
    val symbol: String? = null,
    val regularMarketPrice: Double? = null,
    val previousClose: Double? = null,
    val currency: String? = null,
    val shortName: String? = null
)

@Serializable
internal data class YahooError(
    val code: String? = null,
    val description: String? = null
)
