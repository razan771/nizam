package com.nizam.app.domain.engine

import com.nizam.app.core.model.LifeAspect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class WheelPoint(val x: Float, val y: Float)

data class WheelCurveSegment(
    val start: WheelPoint,
    val control1: WheelPoint,
    val control2: WheelPoint,
    val end: WheelPoint
)

object BalanceWheelGeometry {
    fun points(
        centerX: Float,
        centerY: Float,
        radius: Float,
        scores: Map<LifeAspect, Int>
    ): List<WheelPoint> = LifeAspect.entries.mapIndexed { index, aspect ->
        val angle = -PI / 2.0 + index * 2.0 * PI / LifeAspect.entries.size
        val valueRadius = radius * ((scores[aspect] ?: 5).coerceIn(0, 10) / 10f)
        WheelPoint(
            x = centerX + cos(angle).toFloat() * valueRadius,
            y = centerY + sin(angle).toFloat() * valueRadius
        )
    }

    fun smoothSegments(points: List<WheelPoint>): List<WheelCurveSegment> {
        if (points.size < 3) return emptyList()
        return points.indices.map { index ->
            val previous = points[(index - 1 + points.size) % points.size]
            val start = points[index]
            val end = points[(index + 1) % points.size]
            val following = points[(index + 2) % points.size]
            WheelCurveSegment(
                start = start,
                control1 = WheelPoint(
                    start.x + (end.x - previous.x) / 6f,
                    start.y + (end.y - previous.y) / 6f
                ),
                control2 = WheelPoint(
                    end.x - (following.x - start.x) / 6f,
                    end.y - (following.y - start.y) / 6f
                ),
                end = end
            )
        }
    }
}
