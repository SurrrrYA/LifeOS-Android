package com.lifeos.app.feature.investments

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.remote.stock.StockApi
import com.lifeos.app.data.remote.stock.StockQuote
import com.lifeos.app.domain.repository.InvestmentRepository
import com.lifeos.app.domain.usecase.investment.InvestmentCalculator
import com.lifeos.app.domain.usecase.investment.InvestmentPosition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PortfolioTotals(
    val marketValue: Double = 0.0,
    val cost: Double = 0.0,
    val unrealized: Double = 0.0,
    val realized: Double = 0.0
) {
    val totalPl: Double get() = unrealized + realized
    val unrealizedPercent: Double get() = if (cost > 0.0) unrealized / cost * 100.0 else 0.0
}

@HiltViewModel
class InvestmentsViewModel @Inject constructor(
    private val repository: InvestmentRepository,
    private val stockApi: StockApi
) : ViewModel() {

    var holdings by mutableStateOf<List<StockHoldingEntity>>(emptyList())
        private set
    var transactions by mutableStateOf<List<StockTransactionEntity>>(emptyList())
        private set
    var quotes by mutableStateOf<Map<String, StockQuote>>(emptyMap())
        private set
    var isRefreshing by mutableStateOf(false)
        private set
    var hasPriceError by mutableStateOf(false)
        private set
    var query by mutableStateOf("")

    val filtered: List<StockHoldingEntity>
        get() {
            val normalized = query.trim().lowercase()
            return holdings.filter {
                normalized.isEmpty() || it.ticker.lowercase().contains(normalized) ||
                    it.companyName.lowercase().contains(normalized)
            }
        }

    val positions: Map<String, InvestmentPosition>
        get() = transactions
            .groupBy { it.holdingId }
            .mapValues { (_, items) -> InvestmentCalculator.calculate(items) }

    val totals: PortfolioTotals
        get() {
            var marketValue = 0.0
            var cost = 0.0
            var unrealized = 0.0
            var realized = 0.0
            holdings.forEach { holding ->
                val position = positions[holding.id] ?: InvestmentPosition(0, 0.0, 0.0)
                cost += position.totalCost
                realized += position.realizedPl
                val quote = quotes[holding.id]
                val price = quote?.price ?: position.averagePrice
                marketValue += price * position.shares
                if (quote != null) {
                    unrealized += (quote.price - position.averagePrice) * position.shares
                }
            }
            return PortfolioTotals(
                marketValue = marketValue,
                cost = cost,
                unrealized = unrealized,
                realized = realized
            )
        }

    init {
        viewModelScope.launch {
            repository.observeHoldings().collect { holdings = it }
        }
        viewModelScope.launch {
            repository.observeAllTransactions().collect { transactions = it }
        }
    }

    fun positionFor(holding: StockHoldingEntity): InvestmentPosition =
        positions[holding.id] ?: InvestmentPosition(0, 0.0, 0.0)

    fun quoteFor(holding: StockHoldingEntity): StockQuote? = quotes[holding.id]

    fun refreshPrices() {
        if (isRefreshing) return
        val snapshot = holdings
        if (snapshot.isEmpty()) return
        isRefreshing = true
        viewModelScope.launch {
            val results = coroutineScope {
                snapshot.map { holding ->
                    async { holding.id to stockApi.getQuote(holding.ticker) }
                }.awaitAll()
            }
            quotes = results.mapNotNull { (id, quote) -> quote?.let { id to it } }.toMap()
            hasPriceError = results.all { it.second == null }
            isRefreshing = false
        }
    }

    fun delete(holding: StockHoldingEntity) {
        viewModelScope.launch { repository.softDeleteHolding(holding.id) }
    }
}
