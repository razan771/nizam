package com.nizam.app.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import com.nizam.app.domain.engine.BalanceSummary
import com.nizam.app.domain.engine.BalanceWheelGeometry
import com.nizam.app.domain.engine.WheelPoint

object BalanceWheelBitmapRenderer {

    fun render(summary: BalanceSummary, sizePx: Int = 360): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val centerX = sizePx / 2f
        val centerY = sizePx / 2f
        val radius = sizePx * 0.37f
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(85, 100, 120, 110)
            strokeWidth = sizePx * 0.004f
        }
        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#1F6F5B")
            strokeWidth = sizePx * 0.012f
            strokeJoin = Paint.Join.ROUND
        }
        val scores = summary.sectors.associate { it.aspect to it.score }

        val fullScore = summary.sectors.associate { it.aspect to 10 }
        for (level in 1..10) {
            val ring = BalanceWheelGeometry.points(centerX, centerY, radius * level / 10f, fullScore)
            canvas.drawPath(smoothPath(ring), gridPaint)
        }
        summary.sectors.indices.forEach { index ->
            val angle = Math.toRadians(-90.0 + index * 360.0 / summary.sectors.size)
            canvas.drawLine(
                centerX,
                centerY,
                centerX + kotlin.math.cos(angle).toFloat() * radius,
                centerY + kotlin.math.sin(angle).toFloat() * radius,
                gridPaint
            )
        }
        val points = BalanceWheelGeometry.points(centerX, centerY, radius, scores)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(42, 31, 111, 91)
        }
        canvas.drawPath(smoothPath(points), fillPaint)
        canvas.drawPath(smoothPath(points), outlinePaint)
        val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#1F6F5B")
        }
        points.forEach { canvas.drawCircle(it.x, it.y, sizePx * 0.016f, pointPaint) }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F6F5B")
            textAlign = Paint.Align.CENTER
            textSize = sizePx * 0.19f
            isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5B55")
            textAlign = Paint.Align.CENTER
            textSize = sizePx * 0.09f
        }

        canvas.drawText("${summary.overallPercent}%", centerX, centerY + sizePx * 0.03f, textPaint)
        canvas.drawText("${summary.activeCount}/8", centerX, centerY + sizePx * 0.14f, subPaint)

        return bitmap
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
