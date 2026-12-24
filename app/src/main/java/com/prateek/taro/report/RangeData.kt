package com.prateek.taro.report

import android.content.Context
import com.prateek.taro.energy.ActivityEnergy
import com.prateek.taro.energy.WeightJournal
import com.prateek.taro.util.AppPreferences
import com.prateek.taro.util.Database
import java.time.LocalDate

data class RangeView(
    val range: DateRange,
    val days: List<RangeDay>,
    val previous: List<RangeDay>,
    val weightChange: Double?,
    val workouts: Int,
    val workoutMinutes: Int,
)

object RangeData {
    fun load(context: Context, range: DateRange): RangeView {
        val database = Database.getInstance(context)
        val previous = RangeTotals.previous(range)
        val logs = database.activitiesBetween(range.start.toString(), range.end.toString())
        val trend = WeightJournal.points(context)
        val inside = trend.filter { range.contains(it.date) }
        val base = trend.lastOrNull { it.date.isBefore(range.start) } ?: inside.firstOrNull()
        return RangeView(
            range = range,
            days = days(context, range),
            previous = days(context, previous),
            weightChange = inside.lastOrNull()?.let { last -> base?.let { last.trend - it.trend } },
            workouts = logs.size,
            workoutMinutes = logs.sumOf { it.durationMinutes ?: 0 },
        )
    }

    fun goalDays(context: Context, range: DateRange): Set<LocalDate> {
        val goals = AppPreferences.goalHistory
        return Database.getInstance(context).getEntries(range.start.toString(), range.end.toString())
            .map { LocalDate.parse(it.date) to it.steps }
            .filter { (date, steps) -> goals.on(date).let { it > 0 && steps >= it } }
            .map { it.first }
            .toSet()
    }

    private fun days(context: Context, range: DateRange): List<RangeDay> {
        val database = Database.getInstance(context)
        val from = range.start.toString()
        val to = range.end.toString()
        val factors = AppPreferences.energyFactors
        val goals = AppPreferences.goalHistory
        val activity = ActivityEnergy.days(context, from, to)
        val workouts = database.activitiesBetween(from, to).groupBy { it.date }.mapValues { (_, list) -> list.sumOf { it.kcal } }
        val foods = database.foodBetween(from, to).groupBy { it.date }
        val sleep = database.sleepsSince(from).filter { !it.nap && it.wakeDate <= to }
            .groupBy { it.wakeDate }.mapValues { (_, list) -> list.sumOf { it.durationMinutes } }
        return generateSequence(range.start) { it.plusDays(1) }.takeWhile { !it.isAfter(range.end) }.map { date ->
            val key = date.toString()
            val day = activity[key]
            val eaten = foods[key]
            RangeDay(
                date = date,
                steps = day?.steps ?: 0,
                distanceM = day?.distanceM ?: 0.0,
                movingKcal = factors.activity * (day?.activeKcal ?: 0.0) + factors.workout * (workouts[key] ?: 0.0),
                eaten = eaten?.sumOf { it.kcal },
                protein = eaten?.sumOf { it.protein } ?: 0.0,
                sleepMin = sleep[key],
                goal = goals.on(date),
            )
        }.toList()
    }
}
