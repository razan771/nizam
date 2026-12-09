package com.nizam.app.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class HabitStreakCalculatorTest {

    @Test
    fun `increments streak on consecutive end-of-day completion`() {
        val day1 = HabitStreakCalculator.evaluateEndOfDay(
            currentStreak = 0,
            bestStreak = 0,
            lastEvaluatedEpochDay = -1L,
            evaluationEpochDay = 100L,
            keptHabit = true
        )
        assertEquals(1, day1.currentStreak)
        assertEquals(1, day1.bestStreak)

        val day2 = HabitStreakCalculator.evaluateEndOfDay(
            currentStreak = day1.currentStreak,
            bestStreak = day1.bestStreak,
            lastEvaluatedEpochDay = day1.lastEvaluatedEpochDay,
            evaluationEpochDay = 101L,
            keptHabit = true
        )
        assertEquals(2, day2.currentStreak)
        assertEquals(2, day2.bestStreak)
    }

    @Test
    fun `does not double count when evaluated twice on same day`() {
        val secondTry = HabitStreakCalculator.evaluateEndOfDay(
            currentStreak = 4,
            bestStreak = 6,
            lastEvaluatedEpochDay = 200L,
            evaluationEpochDay = 200L,
            keptHabit = true
        )
        assertEquals(4, secondTry.currentStreak)
        assertEquals(6, secondTry.bestStreak)
        assertEquals(200L, secondTry.lastEvaluatedEpochDay)
    }

    @Test
    fun `resets current streak when habit is not kept while preserving best streak`() {
        val failed = HabitStreakCalculator.evaluateEndOfDay(
            currentStreak = 5,
            bestStreak = 7,
            lastEvaluatedEpochDay = 200L,
            evaluationEpochDay = 201L,
            keptHabit = false
        )
        assertEquals(0, failed.currentStreak)
        assertEquals(7, failed.bestStreak)
        assertEquals(201L, failed.lastEvaluatedEpochDay)
    }

    @Test
    fun `restarts streak at 1 if a day was skipped before keeping habit`() {
        val resumed = HabitStreakCalculator.evaluateEndOfDay(
            currentStreak = 5,
            bestStreak = 5,
            lastEvaluatedEpochDay = 200L,
            evaluationEpochDay = 202L,
            keptHabit = true
        )
        assertEquals(1, resumed.currentStreak)
        assertEquals(5, resumed.bestStreak)
    }
}
