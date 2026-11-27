package com.lifeos.app.domain.usecase.investment

import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.local.entity.StockTransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InvestmentCalculatorTest {

    private fun transaction(
        type: StockTransactionType,
        lots: Int,
        price: Double,
        day: Long
    ) = StockTransactionEntity(
        holdingId = "holding-1",
        type = type,
        date = day,
        lots = lots,
        pricePerShare = price,
        createdAt = day
    )

    @Test
    fun `buy transactions produce weighted average price`() {
        val position = InvestmentCalculator.calculate(
            listOf(
                transaction(StockTransactionType.BUY, lots = 10, price = 1_000.0, day = 1),
                transaction(StockTransactionType.BUY, lots = 30, price = 2_000.0, day = 2)
            )
        )

        assertEquals(40, position.lots)
        assertEquals(4000, position.shares)
        assertEquals(1_750.0, position.averagePrice, 0.0001)
        assertEquals(7_000_000.0, position.totalCost, 0.0001)
    }

    @Test
    fun `sell transaction realizes profit and keeps average price`() {
        val position = InvestmentCalculator.calculate(
            listOf(
                transaction(StockTransactionType.BUY, lots = 10, price = 1_000.0, day = 1),
                transaction(StockTransactionType.SELL, lots = 4, price = 1_500.0, day = 2)
            )
        )

        assertEquals(6, position.lots)
        assertEquals(1_000.0, position.averagePrice, 0.0001)
        assertEquals(200_000.0, position.realizedPl, 0.0001)
    }

    @Test
    fun `sell more than owned is clamped`() {
        val position = InvestmentCalculator.calculate(
            listOf(
                transaction(StockTransactionType.BUY, lots = 2, price = 1_000.0, day = 1),
                transaction(StockTransactionType.SELL, lots = 5, price = 1_200.0, day = 2)
            )
        )

        assertEquals(0, position.lots)
        assertEquals(0.0, position.averagePrice, 0.0001)
        assertEquals(40_000.0, position.realizedPl, 0.0001)
    }

    @Test
    fun `unrealized profit uses current price`() {
        val position = InvestmentPosition(lots = 2, averagePrice = 1_000.0, realizedPl = 0.0)

        assertEquals(60_000.0, position.unrealizedPl(1_300.0), 0.0001)
        assertEquals(30.0, position.unrealizedPercent(1_300.0), 0.0001)
        assertEquals(260_000.0, position.marketValue(1_300.0), 0.0001)
    }

    @Test
    fun `distance to target is measured from current price`() {
        val distance = InvestmentCalculator.distanceToTarget(target = 1_100.0, current = 1_000.0)

        assertEquals(10.0, distance!!, 0.0001)
        assertTrue(InvestmentCalculator.isNearTarget(1_100.0, 1_090.0, thresholdPercent = 3.0))
        assertFalse(InvestmentCalculator.isNearTarget(1_100.0, 1_000.0, thresholdPercent = 3.0))
    }
}
