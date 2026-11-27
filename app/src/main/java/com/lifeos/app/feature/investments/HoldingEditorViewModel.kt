package com.lifeos.app.feature.investments

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.parseDecimal
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toMillis
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.local.entity.StockTransactionType
import com.lifeos.app.domain.repository.InvestmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HoldingEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: InvestmentRepository
) : ViewModel() {

    private val holdingId: String? = savedStateHandle["holdingId"]
    private var original: StockHoldingEntity? = null

    var isLoading by mutableStateOf(holdingId != null)
        private set

    var ticker by mutableStateOf("")
    var companyName by mutableStateOf("")
    var takeProfitText by mutableStateOf("")
    var cutLossText by mutableStateOf("")
    var notes by mutableStateOf("")
    var initialLotsText by mutableStateOf("")
    var initialPriceText by mutableStateOf("")
    var initialDate by mutableStateOf(today().toMillis())
    var tickerError by mutableStateOf(false)
    var initialError by mutableStateOf(false)
    var formError by mutableStateOf<String?>(null)
    var showDeleteDialog by mutableStateOf(false)

    val isEditing: Boolean get() = holdingId != null

    init {
        if (holdingId != null) {
            viewModelScope.launch {
                repository.getHolding(holdingId)?.let { holding ->
                    original = holding
                    ticker = holding.ticker
                    companyName = holding.companyName
                    takeProfitText = holding.takeProfit?.toString().orEmpty()
                    cutLossText = holding.cutLoss?.toString().orEmpty()
                    notes = holding.notes
                }
                isLoading = false
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        if (ticker.isBlank()) {
            tickerError = true
            return
        }
        val initialLots = initialLotsText.toIntOrNull() ?: 0
        val initialPrice = parseDecimal(initialPriceText)
        if (!isEditing && (initialLots < 0 || (initialLots > 0 && initialPrice <= 0))) {
            initialError = true
            return
        }
        tickerError = false
        initialError = false
        formError = null

        val takeProfit = if (takeProfitText.isBlank()) null else parseDecimal(takeProfitText)
        val cutLoss = if (cutLossText.isBlank()) null else parseDecimal(cutLossText)
        val base = original
        val holding = if (base != null) {
            base.copy(
                ticker = ticker.trim().uppercase(),
                companyName = companyName.trim(),
                takeProfit = takeProfit,
                cutLoss = cutLoss,
                notes = notes.trim()
            )
        } else {
            StockHoldingEntity(
                ticker = ticker.trim().uppercase(),
                companyName = companyName.trim(),
                takeProfit = takeProfit,
                cutLoss = cutLoss,
                notes = notes.trim()
            )
        }

        viewModelScope.launch {
            runCatching {
                repository.saveHolding(holding)
                if (!isEditing && initialLots > 0 && initialPrice > 0) {
                    repository.saveTransaction(
                        StockTransactionEntity(
                            holdingId = holding.id,
                            type = StockTransactionType.BUY,
                            date = initialDate,
                            lots = initialLots,
                            pricePerShare = initialPrice
                        )
                    )
                }
            }.onSuccess {
                onSaved()
            }.onFailure {
                formError = "Ticker mungkin sudah terdaftar. Gunakan ticker lain."
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = holdingId ?: return
        viewModelScope.launch {
            repository.softDeleteHolding(id)
            onDeleted()
        }
    }
}
