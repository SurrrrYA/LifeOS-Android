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
    var pendingRevive by mutableStateOf<StockHoldingEntity?>(null)
        private set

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
        pendingRevive = null

        val normalizedTicker = ticker.trim().uppercase()
        val base = original
        viewModelScope.launch {
            val existing = repository.getHoldingByTicker(normalizedTicker)
            if (existing != null && existing.id != base?.id) {
                when {
                    existing.deletedAt == null -> {
                        formError = "Ticker $normalizedTicker sudah aktif."
                    }

                    isEditing -> {
                        formError = "Ticker $normalizedTicker ada di arsip. " +
                            "Tambahkan sebagai holding baru untuk mengaktifkan kembali."
                    }

                    else -> {
                        pendingRevive = existing
                    }
                }
                return@launch
            }
            persist(
                holding = buildHolding(base, normalizedTicker),
                initialLots = initialLots,
                initialPrice = initialPrice,
                onSaved = onSaved
            )
        }
    }

    fun confirmRevive(onSaved: () -> Unit) {
        val archived = pendingRevive ?: return
        pendingRevive = null
        val holding = buildHolding(null, ticker.trim().uppercase()).copy(
            id = archived.id,
            createdAt = archived.createdAt,
            deletedAt = null
        )
        viewModelScope.launch {
            persist(
                holding = holding,
                initialLots = initialLotsText.toIntOrNull() ?: 0,
                initialPrice = parseDecimal(initialPriceText),
                onSaved = onSaved
            )
        }
    }

    fun cancelRevive() {
        pendingRevive = null
    }

    private fun buildHolding(
        base: StockHoldingEntity?,
        normalizedTicker: String
    ): StockHoldingEntity {
        val takeProfit = if (takeProfitText.isBlank()) null else parseDecimal(takeProfitText)
        val cutLoss = if (cutLossText.isBlank()) null else parseDecimal(cutLossText)
        return if (base != null) {
            base.copy(
                ticker = normalizedTicker,
                companyName = companyName.trim(),
                takeProfit = takeProfit,
                cutLoss = cutLoss,
                notes = notes.trim()
            )
        } else {
            StockHoldingEntity(
                ticker = normalizedTicker,
                companyName = companyName.trim(),
                takeProfit = takeProfit,
                cutLoss = cutLoss,
                notes = notes.trim()
            )
        }
    }

    private suspend fun persist(
        holding: StockHoldingEntity,
        initialLots: Int,
        initialPrice: Double,
        onSaved: () -> Unit
    ) {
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
            formError = "Gagal menyimpan holding. Coba lagi."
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
