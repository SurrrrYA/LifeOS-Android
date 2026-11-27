package com.lifeos.app.feature.investments

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.local.entity.StockTransactionType
import com.lifeos.app.data.remote.stock.StockApi
import com.lifeos.app.data.remote.stock.StockQuote
import com.lifeos.app.domain.repository.InvestmentRepository
import com.lifeos.app.domain.usecase.investment.InvestmentCalculator
import com.lifeos.app.domain.usecase.investment.InvestmentPosition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HoldingDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: InvestmentRepository,
    private val stockApi: StockApi
) : ViewModel() {

    val holdingId: String = savedStateHandle.get<String>("holdingId").orEmpty()

    var holding by mutableStateOf<StockHoldingEntity?>(null)
        private set
    var transactions by mutableStateOf<List<StockTransactionEntity>>(emptyList())
        private set
    var quote by mutableStateOf<StockQuote?>(null)
        private set
    var isLoading by mutableStateOf(true)
        private set
    var isRefreshing by mutableStateOf(false)
        private set
    var showDeleteDialog by mutableStateOf(false)

    val position: InvestmentPosition get() = InvestmentCalculator.calculate(transactions)

    init {
        viewModelScope.launch {
            repository.observeHoldings().collect { holdings ->
                holding = holdings.firstOrNull { it.id == holdingId }
                isLoading = false
            }
        }
        viewModelScope.launch {
            repository.observeTransactions(holdingId).collect { transactions = it }
        }
    }

    fun refreshPrice() {
        val current = holding ?: return
        if (isRefreshing) return
        isRefreshing = true
        viewModelScope.launch {
            quote = stockApi.getQuote(current.ticker)
            isRefreshing = false
        }
    }

    fun addTransaction(
        type: StockTransactionType,
        date: Long,
        lots: Int,
        pricePerShare: Double
    ) {
        if (lots <= 0 || pricePerShare <= 0.0) return
        viewModelScope.launch {
            repository.saveTransaction(
                StockTransactionEntity(
                    holdingId = holdingId,
                    type = type,
                    date = date,
                    lots = lots,
                    pricePerShare = pricePerShare
                )
            )
        }
    }

    fun deleteTransaction(transaction: StockTransactionEntity) {
        viewModelScope.launch { repository.softDeleteTransaction(transaction.id) }
    }

    fun deleteHolding(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.softDeleteHolding(holdingId)
            onDeleted()
        }
    }
}
