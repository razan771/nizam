package com.nizam.app.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SavingsGoalCalculatorTest {

    @Test
    fun `calculates initial progress and remaining amount`() {
        val progress = SavingsGoalCalculator.calculateProgress(
            currentAmount = 250.0,
            targetAmount = 1000.0
        )
        assertEquals(750.0, progress.remainingAmount, 0.001)
        assertEquals(25, progress.progressPercent)
        assertEquals(0.25f, progress.progressFraction, 0.001f)
        assertFalse(progress.isGoalReached)
    }

    @Test
    fun `applies deposit and marks goal reached when target is met`() {
        val updated = SavingsGoalCalculator.applyDeposit(
            currentAmount = 800.0,
            targetAmount = 1000.0,
            depositAmount = 250.0
        )
        assertEquals(1050.0, updated.currentAmount, 0.001)
        assertEquals(0.0, updated.remainingAmount, 0.001)
        assertEquals(100, updated.progressPercent)
        assertTrue(updated.isGoalReached)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects non-positive deposit amounts`() {
        SavingsGoalCalculator.applyDeposit(100.0, 500.0, 0.0)
    }
}
