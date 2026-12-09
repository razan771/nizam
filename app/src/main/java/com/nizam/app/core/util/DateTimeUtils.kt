package com.nizam.app.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.DayOfWeek
import java.time.YearMonth
import java.util.Locale
import com.nizam.app.core.model.AlarmRepeatMode

object DateTimeUtils {

    fun currentEpochDay(zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return LocalDate.now(zoneId).toEpochDay()
    }

    fun currentMinuteOfDay(zoneId: ZoneId = ZoneId.systemDefault()): Int {
        val now = LocalTime.now(zoneId)
        return now.hour * 60 + now.minute
    }

    fun isMinuteInWindow(minuteOfDay: Int, startMinute: Int, endMinute: Int): Boolean {
        val normalized = ((minuteOfDay % 1440) + 1440) % 1440
        val start = ((startMinute % 1440) + 1440) % 1440
        val end = ((endMinute % 1440) + 1440) % 1440
        return if (start <= end) {
            normalized in start until end
        } else {
            // Overnight window such as 23:00 -> 06:30
            normalized >= start || normalized < end
        }
    }

    fun formatMinuteOfDay(minuteOfDay: Int): String {
        val normalized = ((minuteOfDay % 1440) + 1440) % 1440
        val hour24 = normalized / 60
        val minute = normalized % 60
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
    }

    fun nextOccurrenceMillis(hour: Int, minute: Int, nowMillis: Long = System.currentTimeMillis()): Long {
        val zone = ZoneId.systemDefault()
        val nowZoned = Instant.ofEpochMilli(nowMillis).atZone(zone)
        var target = nowZoned.toLocalDate().atTime(hour, minute).atZone(zone)
        if (!target.toInstant().isAfter(Instant.ofEpochMilli(nowMillis))) {
            target = target.plusDays(1)
        }
        return target.toInstant().toEpochMilli()
    }

    fun nextAlarmOccurrenceMillis(
        scheduledDateEpochDay: Long,
        hour: Int,
        minute: Int,
        repeatMode: AlarmRepeatMode,
        repeatDaysOfWeek: Set<Int> = emptySet(),
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val now = Instant.ofEpochMilli(nowMillis).atZone(zoneId)
        val anchorDate = LocalDate.ofEpochDay(scheduledDateEpochDay)
        val time = LocalTime.of(hour, minute)
        val candidate = when (repeatMode) {
            AlarmRepeatMode.ONCE -> anchorDate.atTime(time).atZone(zoneId)
            AlarmRepeatMode.DAILY -> {
                var date = now.toLocalDate()
                var target = date.atTime(time).atZone(zoneId)
                if (!target.toInstant().isAfter(now.toInstant())) {
                    date = date.plusDays(1)
                    target = date.atTime(time).atZone(zoneId)
                }
                target
            }
            AlarmRepeatMode.WEEKLY -> {
                require(repeatDaysOfWeek.isNotEmpty()) { "اختر يوماً واحداً على الأقل للتكرار الأسبوعي" }
                (0L..7L).asSequence()
                    .map { now.toLocalDate().plusDays(it) }
                    .filter { it.dayOfWeek.value in repeatDaysOfWeek }
                    .map { it.atTime(time).atZone(zoneId) }
                    .firstOrNull { it.toInstant().isAfter(now.toInstant()) }
                    ?: error("تعذر حساب الموعد الأسبوعي التالي")
            }
            AlarmRepeatMode.MONTHLY -> {
                val dayOfMonth = anchorDate.dayOfMonth
                var month = YearMonth.from(now)
                var targetDate = month.atDay(minOf(dayOfMonth, month.lengthOfMonth()))
                var target = targetDate.atTime(time).atZone(zoneId)
                if (!target.toInstant().isAfter(now.toInstant())) {
                    month = month.plusMonths(1)
                    targetDate = month.atDay(minOf(dayOfMonth, month.lengthOfMonth()))
                    target = targetDate.atTime(time).atZone(zoneId)
                }
                target
            }
        }
        return candidate.toInstant().toEpochMilli()
    }
}
