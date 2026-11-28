package com.lifeos.app.feature.finance

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.parseAmount
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toMillis
import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.local.entity.TransactionType
import com.lifeos.app.domain.repository.FinanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: FinanceRepository
) : ViewModel() {

    private val transactionId: String? = savedStateHandle["transactionId"]
    private var original: TransactionEntity? = null

    var isLoading by mutableStateOf(transactionId != null)
        private set

    var type by mutableStateOf(TransactionType.EXPENSE)
    var amountText by mutableStateOf("")
    var category by mutableStateOf("Umum")
    var description by mutableStateOf("")
    var date by mutableStateOf(today().toMillis())
    var amountError by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)
    var existingExpenseCategories by mutableStateOf<List<String>>(emptyList())
        private set
    var existingIncomeCategories by mutableStateOf<List<String>>(emptyList())
        private set

    val isEditing: Boolean get() = transactionId != null

    init {
        viewModelScope.launch {
            repository.observeAll().collect { transactions ->
                existingExpenseCategories = transactions
                    .filter { it.type == TransactionType.EXPENSE }
                    .map { it.category.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
                existingIncomeCategories = transactions
                    .filter { it.type == TransactionType.INCOME }
                    .map { it.category.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
            }
        }
        if (transactionId != null) {
            viewModelScope.launch {
                repository.getById(transactionId)?.let { transaction ->
                    original = transaction
                    type = transaction.type
                    amountText = transaction.amount.toString()
                    category = transaction.category
                    description = transaction.description
                    date = transaction.date
                }
                isLoading = false
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        val amount = parseAmount(amountText)
        if (amount <= 0) {
            amountError = true
            return
        }
        amountError = false
        val base = original
        val transaction = if (base != null) {
            base.copy(
                type = type,
                amount = amount,
                category = category.trim().ifBlank { "Umum" },
                description = description.trim(),
                date = date
            )
        } else {
            TransactionEntity(
                type = type,
                amount = amount,
                category = category.trim().ifBlank { "Umum" },
                description = description.trim(),
                date = date
            )
        }
        viewModelScope.launch {
            repository.save(transaction)
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = transactionId ?: return
        viewModelScope.launch {
            repository.softDelete(id)
            onDeleted()
        }
    }
}
