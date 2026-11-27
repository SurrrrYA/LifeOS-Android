package com.lifeos.app.domain.usecase.investment

import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.local.entity.StockTransactionType
import kotlin.math.abs

data class InvestmentPosition(
    val lots: Int,
    val averagePrice: Double,
    val realizedPl: Double
) {
    val shares: Int get() = lots * 100
    val totalCost: Double get() = averagePrice * shares

    fun marketValue(currentPrice: Double): Double = currentPrice * shares
    fun unrealizedPl(currentPrice: Double): Double = (currentPrice - averagePrice) * shares
    fun unrealizedPercent(currentPrice: Double): Double =
        if (averagePrice > 0.0) (currentPrice - averagePrice) / averagePrice * 100.0 else 0.0
}

object InvestmentCalculator {

    fun calculate(transactions: List<StockTransactionEntity>): InvestmentPosition {
        var lots = 0
        var average = 0.0
        var realized = 0.0

        transactions
            .sortedWith(compareBy({ it.date }, { it.createdAt }))
            .forEach { transaction ->
                when (transaction.type) {
                    StockTransactionType.BUY -> {
                        if (transaction.lots > 0) {
                            val newLots = lots + transaction.lots
                            average = if (newLots > 0) {
                                (average * lots + transaction.pricePerShare * transaction.lots) / newLots
                            } else {
                                0.0
                            }
                            lots = newLots
                        }
                    }

                    StockTransactionType.SELL -> {
                        val soldLots = transaction.lots.coerceAtMost(lots)
                        if (soldLots > 0) {
                            realized += (transaction.pricePerShare - average) * soldLots * 100
                            lots -= soldLots
                            if (lots == 0) average = 0.0
                        }
                    }
                }
            }

        return InvestmentPosition(
            lots = lots,
            averagePrice = average,
            realizedPl = realized
        )
    }

    fun distanceToTarget(target: Double?, current: Double?): Double? {
        if (target == null || current == null || current <= 0.0) return null
        return (target - current) / current * 100.0
    }

    fun isNearTarget(target: Double?, current: Double?, thresholdPercent: Double = 3.0): Boolean {
        val distance = distanceToTarget(target, current) ?: return false
        return abs(distance) <= thresholdPercent
    }
}
