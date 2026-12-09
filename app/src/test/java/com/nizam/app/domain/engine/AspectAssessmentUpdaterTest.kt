package com.nizam.app.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class AspectAssessmentUpdaterTest {
    @Test
    fun `increments only once each day and caps at ten`() {
        val first = AspectAssessmentUpdater.incrementForActivity(5, -1, 20000)
        val repeated = AspectAssessmentUpdater.incrementForActivity(
            first.score,
            first.lastActivityIncrementEpochDay,
            20000
        )
        val nextDay = AspectAssessmentUpdater.incrementForActivity(9, 19999, 20000)
        val maximum = AspectAssessmentUpdater.incrementForActivity(10, 19999, 20000)

        assertEquals(6, first.score)
        assertEquals(first, repeated)
        assertEquals(10, nextDay.score)
        assertEquals(20000, nextDay.lastActivityIncrementEpochDay)
        assertEquals(10, maximum.score)
        assertEquals(19999, maximum.lastActivityIncrementEpochDay)
    }
}
