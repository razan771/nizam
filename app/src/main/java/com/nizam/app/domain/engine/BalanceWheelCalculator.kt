package com.nizam.app.domain.engine

import com.nizam.app.core.model.LifeAspect
import com.nizam.app.data.local.entity.AspectActivityEntity
import kotlin.math.roundToInt

data class AspectSectorState(
    val aspect: LifeAspect,
    val score: Int,
    val progress: Float, // 0f..1f
    val isActiveToday: Boolean,
    val isNeglected: Boolean
)

data class BalanceSummary(
    val sectors: List<AspectSectorState>,
    val overallPercent: Int,
    val activeCount: Int,
    val neglectedCount: Int,
    val mostNeglected: LifeAspect?
)

object BalanceWheelCalculator {

    fun calculate(
        activities: List<AspectActivityEntity>,
        aspectScores: Map<LifeAspect, Int> = emptyMap()
    ): BalanceSummary {
        val map = activities.associateBy { it.aspect }
        val sectors = LifeAspect.entries.map { aspect ->
            val entity = map[aspect]
            val score = (aspectScores[aspect] ?: 5).coerceIn(1, 10)
            val progress = if (entity == null || entity.targetUnits <= 0) {
                0f
            } else {
                (entity.completedUnits.toFloat() / entity.targetUnits.toFloat()).coerceIn(0f, 1f)
            }
            AspectSectorState(
                aspect = aspect,
                score = score,
                progress = progress,
                isActiveToday = score >= 8,
                isNeglected = score <= 3
            )
        }
        val avg = sectors.map { it.score }.average().toFloat()
        val neglected = sectors.filter { it.isNeglected }
        return BalanceSummary(
            sectors = sectors,
            overallPercent = (avg * 10f).roundToInt(),
            activeCount = sectors.count { it.isActiveToday },
            neglectedCount = neglected.size,
            mostNeglected = sectors.minByOrNull { it.score }?.aspect
        )
    }
}
