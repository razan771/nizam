package com.nizam.app.domain.engine

data class AspectAssessmentUpdate(
    val score: Int,
    val lastActivityIncrementEpochDay: Long
)

object AspectAssessmentUpdater {
    fun incrementForActivity(
        score: Int,
        lastActivityIncrementEpochDay: Long,
        todayEpochDay: Long
    ): AspectAssessmentUpdate {
        val normalizedScore = score.coerceIn(1, 10)
        if (lastActivityIncrementEpochDay == todayEpochDay || normalizedScore == 10) {
            return AspectAssessmentUpdate(normalizedScore, lastActivityIncrementEpochDay)
        }
        return AspectAssessmentUpdate(
            score = normalizedScore + 1,
            lastActivityIncrementEpochDay = todayEpochDay
        )
    }
}
