package com.prateek.taro.report

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class RangeMetric(val summed: Boolean) { DISTANCE(true), STEPS(true), MOVING(true), EATEN(true), SLEEP(false) }

enum class RangePreset { WEEK, MONTH, LAST_MONTH, LAST_WEEK, DAYS_30, YEAR }

enum class BarSpan { DAY, WEEK, MONTH }

data class DateRange(val start: LocalDate, val end: LocalDate) {
    val days: Int get() = ChronoUnit.DAYS.between(start, end).toInt() + 1

    fun contains(date: LocalDate) = !date.isBefore(start) && !date.isAfter(end)

    val wholeMonths: Boolean get() = start.dayOfMonth == 1 && days > 1

    companion object {
        fun of(a: LocalDate, b: LocalDate) = if (a.isAfter(b)) DateRange(b, a) else DateRange(a, b)
    }
}

data class RangeDay(
    val date: LocalDate,
    val steps: Int,
    val distanceM: Double,
    val movingKcal: Double,
    val eaten: Double?,
    val protein: Double,
    val sleepMin: Long?,
    val goal: Int,
)

data class RangeBar(val start: LocalDate, val end: LocalDate, val value: Double)

data class RangeBars(val span: BarSpan, val bars: List<RangeBar>)

object RangeTotals {
    const val MAX_BARS = 31
    private const val DAYS_IN_WEEK = 7

    fun preset(preset: RangePreset, today: LocalDate, firstDay: DayOfWeek): DateRange = when (preset) {
        RangePreset.WEEK -> DateRange(today.with(TemporalAdjusters.previousOrSame(firstDay)), today)
        RangePreset.MONTH -> DateRange(today.withDayOfMonth(1), today)
        RangePreset.LAST_WEEK -> today.with(TemporalAdjusters.previousOrSame(firstDay)).let { DateRange(it.minusWeeks(1), it.minusDays(1)) }
        RangePreset.LAST_MONTH -> YearMonth.from(today).minusMonths(1).let { DateRange(it.atDay(1), it.atEndOfMonth()) }
        RangePreset.DAYS_30 -> DateRange(today.minusDays(29), today)
        RangePreset.YEAR -> DateRange(today.withDayOfYear(1), today)
    }

    fun presetOf(range: DateRange, today: LocalDate, firstDay: DayOfWeek): RangePreset? =
        RangePreset.entries.firstOrNull { preset(it, today, firstDay) == range }

    fun previous(range: DateRange): DateRange {
        if (range.wholeMonths) {
            val months = monthsSpanned(range).toLong()
            val start = range.start.minusMonths(months)
            val end = minOf(start.plusDays(range.days - 1L), YearMonth.from(start).plusMonths(months - 1).atEndOfMonth())
            return DateRange(start, end)
        }
        return DateRange(range.start.minusDays(range.days.toLong()), range.start.minusDays(1))
    }

    fun monthsSpanned(range: DateRange) =
        ChronoUnit.MONTHS.between(YearMonth.from(range.start), YearMonth.from(range.end)).toInt() + 1

    fun value(day: RangeDay, metric: RangeMetric): Double? = when (metric) {
        RangeMetric.DISTANCE -> day.distanceM.takeIf { day.steps > 0 }
        RangeMetric.STEPS -> day.steps.toDouble().takeIf { day.steps > 0 }
        RangeMetric.MOVING -> day.movingKcal.takeIf { day.steps > 0 || it > 0 }
        RangeMetric.EATEN -> day.eaten
        RangeMetric.SLEEP -> day.sleepMin?.toDouble()
    }

    fun average(days: List<RangeDay>, metric: RangeMetric): Double? =
        days.mapNotNull { value(it, metric) }.takeIf { it.isNotEmpty() }?.average()

    fun total(days: List<RangeDay>, metric: RangeMetric): Double? =
        if (metric.summed) days.mapNotNull { value(it, metric) }.takeIf { it.isNotEmpty() }?.sum() else average(days, metric)

    fun best(days: List<RangeDay>, metric: RangeMetric): RangeDay? =
        days.filter { value(it, metric) != null }.maxByOrNull { value(it, metric)!! }

    fun running(days: List<RangeDay>, metric: RangeMetric): List<Double> =
        days.runningFold(0.0) { sum, day -> sum + (value(day, metric) ?: 0.0) }.drop(1)

    fun goalDays(days: List<RangeDay>): Int = days.count { it.goal > 0 && it.steps >= it.goal }

    // For summed metrics the previous range is compared at the same point (the same number of days in)
    fun change(days: List<RangeDay>, previous: List<RangeDay>, metric: RangeMetric): Double? {
        val now = total(days, metric) ?: return null
        val was = if (metric.summed) {
            previous.take(days.size).mapNotNull { value(it, metric) }.takeIf { it.isNotEmpty() }?.sum()
        } else {
            average(previous, metric)
        } ?: return null
        return if (was > 0) (now - was) / was else null
    }

    fun spanOf(days: Int): BarSpan = when {
        days <= MAX_BARS -> BarSpan.DAY
        days <= MAX_BARS * DAYS_IN_WEEK -> BarSpan.WEEK
        else -> BarSpan.MONTH
    }

    // Bars keep one width: long ranges fold into weeks or months, each bar the average day of its span
    fun bars(days: List<RangeDay>, metric: RangeMetric, firstDay: DayOfWeek): RangeBars {
        val span = spanOf(days.size)
        val groups = when (span) {
            BarSpan.DAY -> days.map { listOf(it) }
            BarSpan.WEEK -> days.groupBy { it.date.with(TemporalAdjusters.previousOrSame(firstDay)) }.values.toList()
            BarSpan.MONTH -> days.groupBy { YearMonth.from(it.date) }.values.toList()
        }
        return RangeBars(span, groups.map { group -> RangeBar(group.first().date, group.last().date, average(group, metric) ?: 0.0) })
    }
}
