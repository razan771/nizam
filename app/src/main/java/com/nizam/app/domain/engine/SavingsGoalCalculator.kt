package com.nizam.app.domain.engine

import kotlin.math.max
import kotlin.math.roundToInt

data class SavingsProgress(
    val currentAmount: Double,
    val targetAmount: Double,
    val remainingAmount: Double,
    val progressFraction: Float,
    val progressPercent: Int,
    val isGoalReached: Boolean
)

object SavingsGoalCalculator {

    fun calculateProgress(currentAmount: Double, targetAmount: Double): SavingsProgress {
        val safeTarget = max(0.0, targetAmount)
        val safeCurrent = max(0.0, currentAmount)
        val remaining = max(0.0, safeTarget - safeCurrent)
        val fraction = if (safeTarget <= 0.0) {
            0f
        } else {
            (safeCurrent / safeTarget).toFloat().coerceIn(0f, 1f)
        }
        return SavingsProgress(
            currentAmount = safeCurrent,
            targetAmount = safeTarget,
            remainingAmount = remaining,
            progressFraction = fraction,
            progressPercent = (fraction * 100f).roundToInt(),
            isGoalReached = safeTarget > 0.0 && safeCurrent >= safeTarget
        )
    }

    fun applyDeposit(
        currentAmount: Double,
        targetAmount: Double,
        depositAmount: Double
    ): SavingsProgress {
        require(depositAmount > 0.0) { "Deposit amount must be positive" }
        return calculateProgress(currentAmount + depositAmount, targetAmount)
    }
}
