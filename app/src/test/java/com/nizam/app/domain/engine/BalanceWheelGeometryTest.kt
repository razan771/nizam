package com.nizam.app.domain.engine

import com.nizam.app.core.model.LifeAspect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BalanceWheelGeometryTest {
    @Test
    fun `score ten places first axis on outer ring and score five at half radius`() {
        val scores = LifeAspect.entries.associateWith { 5 }.toMutableMap().apply {
            this[LifeAspect.RELIGIOUS] = 10
        }
        val points = BalanceWheelGeometry.points(50f, 50f, 40f, scores)

        assertEquals(50f, points.first().x, 0.001f)
        assertEquals(10f, points.first().y, 0.001f)
        assertEquals(20f, kotlin.math.hypot(points[1].x - 50f, points[1].y - 50f), 0.001f)
    }

    @Test
    fun `smooth curve closes across all eight axes`() {
        val points = BalanceWheelGeometry.points(
            100f,
            100f,
            80f,
            LifeAspect.entries.associateWith { 7 }
        )
        val segments = BalanceWheelGeometry.smoothSegments(points)

        assertEquals(8, segments.size)
        assertEquals(points.first(), segments.first().start)
        assertEquals(points.first(), segments.last().end)
        assertTrue(segments.all { it.control1.x.isFinite() && it.control2.y.isFinite() })
    }
}
