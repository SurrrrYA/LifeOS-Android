package com.lifeos.app.domain.usecase.finance

import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.local.entity.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceCalculatorTest {

    private fun transaction(type: TransactionType, amount: Long, date: Long = 1L) =
        TransactionEntity(type = type, amount = amount, date = date, category = "Test")

    @Test
    fun `totals calculate income expense and balance`() {
        val totals = FinanceCalculator.totals(
            listOf(
                transaction(TransactionType.INCOME, 5_000_000),
                transaction(TransactionType.INCOME, 1_500_000),
                transaction(TransactionType.EXPENSE, 2_000_000),
                transaction(TransactionType.EXPENSE, 750_000)
            )
        )

        assertEquals(6_500_000, totals.income)
        assertEquals(2_750_000, totals.expense)
        assertEquals(3_750_000, totals.balance)
    }

    @Test
    fun `totals in range only include matching dates`() {
        val totals = FinanceCalculator.totalsInRange(
            listOf(
                transaction(TransactionType.INCOME, 100, date = 10),
                transaction(TransactionType.EXPENSE, 40, date = 20),
                transaction(TransactionType.INCOME, 999, date = 99)
            ),
            from = 10,
            to = 20
        )

        assertEquals(100, totals.income)
        assertEquals(40, totals.expense)
        assertEquals(60, totals.balance)
    }

    @Test
    fun `empty transactions produce zero totals`() {
        val totals = FinanceCalculator.totals(emptyList())

        assertEquals(0, totals.income)
        assertEquals(0, totals.expense)
        assertEquals(0, totals.balance)
    }
}
