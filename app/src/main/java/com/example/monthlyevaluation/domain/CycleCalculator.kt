package com.example.monthlyevaluation.domain

import com.example.monthlyevaluation.data.local.entity.CycleLogEntity
import java.time.LocalDate

data class DateRange(
    val start: LocalDate,
    val end: LocalDate
)

data class CyclePrediction(
    val nextPeriodStart: LocalDate?,
    val nextPeriodEnd: LocalDate?,
    val ovulationDay: LocalDate?,
    val fertileStart: LocalDate?,
    val fertileEnd: LocalDate?,
    val predictedPeriods: List<DateRange> = emptyList(),
    val predictedFertileWindows: List<DateRange> = emptyList(),
    val predictedOvulationDays: Set<LocalDate> = emptySet()
)

object CycleCalculator {
    fun predict(
        cycleLogs: List<CycleLogEntity>,
        cycleLength: Int,
        periodLength: Int
    ): CyclePrediction {
        val today = LocalDate.now()
        val anchor = cycleLogs
            .map { LocalDate.parse(it.periodStartIso) }
            .filter { !it.isAfter(today) }
            .maxOrNull()
            ?: cycleLogs.maxByOrNull { it.periodStartIso }?.let { LocalDate.parse(it.periodStartIso) }
            ?: return CyclePrediction(
            nextPeriodStart = null,
            nextPeriodEnd = null,
            ovulationDay = null,
            fertileStart = null,
            fertileEnd = null
        )

        val yearStart = today.withDayOfYear(1)
        val yearEnd = today.withDayOfYear(today.lengthOfYear())
        val safeCycleLength = cycleLength.coerceAtLeast(20)
        val safePeriodLength = periodLength.coerceAtLeast(2)

        var cursor = anchor
        while (cursor.isAfter(yearStart)) {
            cursor = cursor.minusDays(safeCycleLength.toLong())
        }

        val periodRanges = mutableListOf<DateRange>()
        val fertileRanges = mutableListOf<DateRange>()
        val ovulationDays = mutableSetOf<LocalDate>()
        var nextUpcomingStart: LocalDate? = null

        while (!cursor.isAfter(yearEnd.plusDays(safeCycleLength.toLong()))) {
            val periodStart = cursor
            val periodEnd = periodStart.plusDays((safePeriodLength - 1).toLong())
            val ovulation = periodStart.minusDays(14)
            val fertileStart = ovulation.minusDays(5)
            val fertileEnd = ovulation

            if (!periodEnd.isBefore(yearStart) && !periodStart.isAfter(yearEnd)) {
                periodRanges += DateRange(periodStart, periodEnd)
            }
            if (!fertileEnd.isBefore(yearStart) && !fertileStart.isAfter(yearEnd)) {
                fertileRanges += DateRange(fertileStart, fertileEnd)
            }
            if (!ovulation.isBefore(yearStart) && !ovulation.isAfter(yearEnd)) {
                ovulationDays += ovulation
            }

            if (nextUpcomingStart == null && !periodStart.isBefore(today)) {
                nextUpcomingStart = periodStart
            }

            cursor = cursor.plusDays(safeCycleLength.toLong())
        }

        val nextStart = nextUpcomingStart
        val ovulation = nextStart?.minusDays(14)
        val fertileStart = ovulation?.minusDays(5)

        return CyclePrediction(
            nextPeriodStart = nextStart,
            nextPeriodEnd = nextStart?.plusDays((safePeriodLength - 1).toLong()),
            ovulationDay = ovulation,
            fertileStart = fertileStart,
            fertileEnd = ovulation,
            predictedPeriods = periodRanges,
            predictedFertileWindows = fertileRanges,
            predictedOvulationDays = ovulationDays
        )
    }
}
