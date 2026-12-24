package com.prateek.taro.util

import com.prateek.taro.energy.ActivityProfile
import com.prateek.taro.energy.Body
import com.prateek.taro.energy.HourlyActive
import com.prateek.taro.energy.DayTimelines
import com.prateek.taro.energy.Metabolism
import com.prateek.taro.energy.MinuteSample
import com.prateek.taro.energy.TimedAmount
import com.prateek.taro.energy.TimedSpan
import com.prateek.taro.report.BarSpan
import com.prateek.taro.report.DateRange
import com.prateek.taro.report.RangeDay
import com.prateek.taro.report.RangeMetric
import com.prateek.taro.report.RangePreset
import com.prateek.taro.report.RangeTotals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Calendar
import java.util.TimeZone

class DayClockTest {

    private fun at(zone: TimeZone, y: Int, m: Int, d: Int, h: Int): Long =
        Calendar.getInstance(zone).apply {
            clear()
            set(y, m - 1, d, h, 0, 0)
        }.timeInMillis

    @Test
    fun startOfDayMovesTheLogicalDate() {
        val india = TimeZone.getTimeZone("Asia/Kolkata")
        assertEquals("2026-09-28", DayClock.dateOf(at(india, 2026, 9, 29, 2), 4 * 60, india))
        assertEquals("2026-09-29", DayClock.dateOf(at(india, 2026, 9, 29, 4), 4 * 60, india))
        assertEquals(at(india, 2026, 9, 30, 4), DayClock.nextStart(at(india, 2026, 9, 29, 23), 4 * 60, india))
        val berlin = TimeZone.getTimeZone("Europe/Berlin")
        assertEquals(0.5, DayClock.fractionOfDay(at(berlin, 2026, 3, 29, 0) + 23 * 30 * 60_000L, 0, berlin), 1e-9)
        assertEquals(at(india, 2026, 9, 30, 2), DayClock.momentOf("2026-09-29", 2 * 60, 4 * 60, india))
        assertEquals(at(india, 2026, 9, 29, 8), DayClock.momentOf("2026-09-29", 8 * 60, 4 * 60, india))

        val start = at(india, 2026, 9, 29, 0)
        val hour = 3_600_000L
        val timeline = DayTimelines.build(
            start = start,
            end = start + 24 * hour,
            now = start + 24 * hour,
            body = Body(70.0, 0.75, 1.0),
            restingPerDay = 1_440.0,
            minutes = listOf(start + 8 * hour + 60_000L to MinuteSample(100)),
            food = listOf(TimedAmount(start + 13 * hour + 5, 600.0)),
            activities = emptyList(),
            sleep = listOf(TimedSpan(start - 2 * hour, start + 6 * hour)),
        )
        assertEquals(100, timeline.hours[8].steps)
        assertEquals(600.0, timeline.hours[13].eaten, 0.0)
        assertEquals(60, timeline.hours[5].sleepMinutes)
        assertEquals(Metabolism.withDigestion(60.0 * 0.95), timeline.hours[5].burn, 1e-6)
        assertEquals(timeline.hours[8].burn, timeline.hours[8].resting + timeline.hours[8].active, 1e-9)
        assertEquals(timeline.restingHour, timeline.hours[10].burn, 1e-9)

        val today = LocalDate.of(2026, 9, 30)
        val usual = (1L..14L).map { back -> HourlyActive(today.minusDays(back), DoubleArray(24) { if (it == 18) 200.0 else 0.0 }) }
        assertEquals(200.0, ActivityProfile.expectedRemaining(usual, today, 0.5)!!, 1e-9)
        assertEquals(100.0, ActivityProfile.expectedRemaining(usual, today, 18.5 / 24)!!, 1e-9)
        assertEquals(200.0, ActivityProfile.usualHours(usual, today)!![18], 1e-9)

        val december = RangeTotals.preset(RangePreset.MONTH, LocalDate.of(2026, 12, 24), DayOfWeek.MONDAY)
        assertEquals(DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 24)), RangeTotals.previous(december))
        val year = DateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 24))
        assertEquals(LocalDate.of(2025, 1, 1), RangeTotals.previous(year).start)
        assertEquals(DateRange(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14)), RangeTotals.previous(DateRange(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 19))))
        fun day(date: LocalDate, steps: Int) = RangeDay(date, steps, steps * 0.75, steps * 0.04, null, 0.0, null, 10_000)
        val days = (0L until 24L).map { day(december.start.plusDays(it), if (it < 12) 8_000 else 12_000) }
        assertEquals(BarSpan.DAY, RangeTotals.bars(days, RangeMetric.STEPS, DayOfWeek.MONDAY).span)
        assertEquals(12, RangeTotals.goalDays(days))
        assertEquals(240_000.0, RangeTotals.total(days, RangeMetric.STEPS)!!, 0.0)
        val before = (0L until 30L).map { day(LocalDate.of(2026, 11, 1).plusDays(it), 8_000) }
        assertEquals(0.25, RangeTotals.change(days, before, RangeMetric.STEPS)!!, 1e-9)
        val months = (0L until 300L).map { day(year.start.plusDays(it), 5_000) }
        val folded = RangeTotals.bars(months, RangeMetric.STEPS, DayOfWeek.MONDAY)
        assertEquals(BarSpan.MONTH, folded.span)
        assertEquals(5_000.0, folded.bars.first().value, 0.0)
        val weeks = RangeTotals.bars(months.take(100), RangeMetric.STEPS, DayOfWeek.MONDAY)
        assertEquals(BarSpan.WEEK, weeks.span)
        assertEquals(15, weeks.bars.size)
    }
}
