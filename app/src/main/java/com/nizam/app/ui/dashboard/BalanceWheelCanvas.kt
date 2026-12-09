package com.nizam.app.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.domain.engine.BalanceSummary
import com.nizam.app.domain.engine.BalanceWheelGeometry
import com.nizam.app.domain.engine.WheelPoint
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun BalanceWheelCanvas(
    summary: BalanceSummary,
    onSectorClick: (LifeAspect) -> Unit,
    modifier: Modifier = Modifier
) {
    val sectors = summary.sectors
    val scores = sectors.associate { it.aspect to it.score }

    Box(
        modifier = modifier.size(270.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(270.dp)
                .pointerInput(sectors) {
                    detectTapGestures { offset ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = offset.x - cx
                        val dy = offset.y - cy
                        val dist = hypot(dx, dy)
                        if (dist > size.width * 0.12f) {
                            var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            angle = (angle + 90f + 360f) % 360f
                            val index = (angle / (360f / sectors.size.coerceAtLeast(1)))
                                .toInt().coerceIn(0, sectors.lastIndex)
                            onSectorClick(sectors[index].aspect)
                        }
                    }
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.4f
            val gridColor = Color(0xFF9AA7A2).copy(alpha = 0.45f)

            for (level in 1..10) {
                val ring = BalanceWheelGeometry.points(
                    centerX = center.x,
                    centerY = center.y,
                    radius = radius * level / 10f,
                    scores = sectors.associate { it.aspect to 10 }
                )
                drawPath(
                    path = smoothPath(ring),
                    color = gridColor,
                    style = Stroke(width = if (level == 10) 1.5.dp.toPx() else 0.8.dp.toPx())
                )
            }

            sectors.indices.forEach { index ->
                val angle = Math.toRadians(-90.0 + index * 360.0 / sectors.size)
                drawLine(
                    color = gridColor,
                    start = center,
                    end = Offset(
                        center.x + kotlin.math.cos(angle).toFloat() * radius,
                        center.y + kotlin.math.sin(angle).toFloat() * radius
                    ),
                    strokeWidth = 0.8.dp.toPx()
                )
            }

            val points = BalanceWheelGeometry.points(center.x, center.y, radius, scores)
            drawPath(
                path = smoothPath(points),
                color = Color(0xFF1F6F5B).copy(alpha = 0.2f)
            )
            drawPath(
                path = smoothPath(points),
                color = Color(0xFF1F6F5B),
                style = Stroke(width = 2.5.dp.toPx())
            )
            points.forEach { point ->
                drawCircle(
                    color = Color(0xFF1F6F5B),
                    radius = 3.dp.toPx(),
                    center = Offset(point.x, point.y)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${summary.overallPercent}%",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${summary.activeCount} / 8 متوازن",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        private fun smoothPath(points: List<WheelPoint>): Path {
            val path = Path()
            if (points.isEmpty()) return path
            path.moveTo(points.first().x, points.first().y)
            BalanceWheelGeometry.smoothSegments(points).forEach { segment ->
                path.cubicTo(
                    segment.control1.x,
                    segment.control1.y,
                    segment.control2.x,
                    segment.control2.y,
                    segment.end.x,
                    segment.end.y
                )
            }
            path.close()
            return path
        }
    }
}
