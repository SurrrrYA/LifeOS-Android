package com.lifeos.app.feature.finance

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.WIB
import com.lifeos.app.core.util.isThisMonth
import com.lifeos.app.core.util.isThisYear
import com.lifeos.app.core.util.toLocalDate
import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.local.entity.TransactionType
import com.lifeos.app.domain.repository.FinanceRepository
import com.lifeos.app.domain.usecase.finance.DailyFinance
import com.lifeos.app.domain.usecase.finance.FinanceCalculator
import com.lifeos.app.domain.usecase.finance.FinanceTotals
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

enum class FinancePeriod(val label: String) {
    THIS_MONTH("Bulan ini"),
    LAST_30("30 hari"),
    THIS_YEAR("Tahun ini"),
    ALL("Semua")
}

@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val repository: FinanceRepository
) : ViewModel() {

    var transactions by mutableStateOf<List<TransactionEntity>>(emptyList())
        private set

    var query by mutableStateOf("")
    var typeFilter by mutableStateOf<TransactionType?>(null)
    var categoryFilter by mutableStateOf<String?>(null)
    var period by mutableStateOf(FinancePeriod.THIS_MONTH)
    var showFilters by mutableStateOf(false)

    val categories: List<String>
        get() = transactions.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()

    val filtered: List<TransactionEntity>
        get() {
            val normalized = query.trim().lowercase()
            val today = LocalDate.now(WIB)
            return transactions.filter { transaction ->
                val inPeriod = when (period) {
                    FinancePeriod.THIS_MONTH -> transaction.date.isThisMonth()
                    FinancePeriod.THIS_YEAR -> transaction.date.isThisYear()
                    FinancePeriod.LAST_30 -> {
                        val date = transaction.date.toLocalDate()
                        val days = ChronoUnit.DAYS.between(date, today)
                        days in 0..30
                    }
                    FinancePeriod.ALL -> true
                }
                inPeriod &&
                    (normalized.isEmpty() || transaction.description.lowercase().contains(normalized) ||
                        transaction.category.lowercase().contains(normalized)) &&
                    (typeFilter == null || transaction.type == typeFilter) &&
                    (categoryFilter == null || transaction.category == categoryFilter)
            }
        }

    val totals: FinanceTotals get() = FinanceCalculator.totals(filtered)
    val allTimeTotals: FinanceTotals get() = FinanceCalculator.totals(transactions)
    val lastSevenDays: List<DailyFinance> get() = FinanceCalculator.lastDays(transactions, 7)

    init {
        viewModelScope.launch {
            repository.observeAll().collect { transactions = it }
        }
    }

    fun delete(transaction: TransactionEntity) {
        viewModelScope.launch { repository.softDelete(transaction.id) }
    }
}
