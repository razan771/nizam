package com.nizam.app.domain.engine

import kotlin.math.max

data class HabitStreakResult(
    val currentStreak: Int,
    val bestStreak: Int,
    val lastEvaluatedEpochDay: Long
)

object HabitStreakCalculator {

    /**
     * Evaluates a habit at the end of [evaluationEpochDay].
     * The streak only increments when the user maintained the habit for that day,
     * and prevents double-counting if already evaluated for that day or a newer day.
     */
    fun evaluateEndOfDay(
        currentStreak: Int,
        bestStreak: Int,
        lastEvaluatedEpochDay: Long,
        evaluationEpochDay: Long,
        keptHabit: Boolean
    ): HabitStreakResult {
        if (evaluationEpochDay <= lastEvaluatedEpochDay) {
            return HabitStreakResult(currentStreak, bestStreak, lastEvaluatedEpochDay)
        }

        if (!keptHabit) {
            return HabitStreakResult(
                currentStreak = 0,
                bestStreak = max(bestStreak, currentStreak),
                lastEvaluatedEpochDay = evaluationEpochDay
            )
        }

        val isConsecutiveOrFirst =
            lastEvaluatedEpochDay < 0L || (evaluationEpochDay - lastEvaluatedEpochDay) == 1L

        val nextStreak = if (isConsecutiveOrFirst) currentStreak + 1 else 1
        val nextBest = max(bestStreak, nextStreak)

        return HabitStreakResult(
            currentStreak = nextStreak,
            bestStreak = nextBest,
            lastEvaluatedEpochDay = evaluationEpochDay
        )
    }
}
