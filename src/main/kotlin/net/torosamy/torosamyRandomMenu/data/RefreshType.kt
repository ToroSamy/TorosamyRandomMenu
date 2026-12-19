package net.torosamy.torosamyRandomMenu.data

import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class RefreshType {
    Minute,
    Hour,
    Day,
    Week,
    Month;

    // 获取指定时间所在刷新周期的起始时间戳
    fun currentPeriodStart(timestamp: Long): Long {
        val zone = ZoneId.systemDefault()
        val time = Instant.ofEpochMilli(timestamp).atZone(zone)

        val start = when (this) {
            Minute -> time.truncatedTo(ChronoUnit.MINUTES)
            Hour -> time.truncatedTo(ChronoUnit.HOURS)
            Day -> time.toLocalDate().atStartOfDay(zone)
            Week -> time.toLocalDate()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay(zone)
            Month -> time.toLocalDate()
                .withDayOfMonth(1)
                .atStartOfDay(zone)
        }

        return start.toInstant().toEpochMilli()
    }
}