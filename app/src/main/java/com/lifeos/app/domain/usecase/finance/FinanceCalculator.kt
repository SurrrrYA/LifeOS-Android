package com.lifeos.app.domain.usecase.finance

import com.lifeos.app.core.util.WIB
import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.local.entity.TransactionType
import java.time.LocalDate
import java.time.Instant

data class FinanceTotals(
    val income: Long = 0L,
    val expense: Long = 0L
) {
    val balance: Long get() = income - expense
}

data class DailyFinance(
    val date: LocalDate,
    val income: Long,
    val expense: Long
)

object FinanceCalculator {

    fun totals(transactions: List<TransactionEntity>): FinanceTotals {
        var income = 0L
        var expense = 0L
        transactions.forEach { transaction ->
            when (transaction.type) {
                TransactionType.INCOME -> income += transaction.amount
                TransactionType.EXPENSE -> expense += transaction.amount
            }
        }
        return FinanceTotals(income = income, expense = expense)
    }

    fun totalsInRange(transactions: List<TransactionEntity>, from: Long, to: Long): FinanceTotals =
        totals(transactions.filter { it.date in from..to })

    fun lastDays(transactions: List<TransactionEntity>, days: Int = 7, today: LocalDate = LocalDate.now(WIB)): List<DailyFinance> {
        val dates = (days - 1 downTo 0).map { today.minusDays(it.toLong()) }
        val byDate = transactions.groupBy {
            Instant.ofEpochMilli(it.date).atZone(WIB).toLocalDate()
        }
        return dates.map { date ->
            val items = byDate[date].orEmpty()
            DailyFinance(
                date = date,
                income = items.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                expense = items.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            )
        }
    }

    fun monthlyTotals(transactions: List<TransactionEntity>, year: Int, month: Int): FinanceTotals =
        totals(transactions.filter {
            val date = Instant.ofEpochMilli(it.date).atZone(WIB).toLocalDate()
            date.year == year && date.monthValue == month
        })
}
