package com.d9tilov.android.transaction.domain.impl

import com.d9tilov.android.core.model.ExecutionPeriod
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class RegularTransactionOccurrencesTest {
    @Test
    fun annualScheduleIncludesEachYearAndRespectsCreationDate() {
        assertEquals(
            listOf(LocalDate(2024, 7, 15), LocalDate(2025, 7, 15)),
            occurrencesBetween(
                executionPeriod = ExecutionPeriod.EveryYear(month = 7, dayOfMonth = 15),
                activeFrom = LocalDate(2023, 7, 16),
                from = LocalDate(2023, 1, 1),
                to = LocalDate(2025, 7, 15),
            ),
        )
    }

    @Test
    fun february29AnnualScheduleFallsBackToFebruary28InCommonYears() {
        assertEquals(
            listOf(LocalDate(2023, 2, 28), LocalDate(2024, 2, 29), LocalDate(2025, 2, 28)),
            occurrencesBetween(
                executionPeriod = ExecutionPeriod.EveryYear(month = 2, dayOfMonth = 29),
                activeFrom = LocalDate(2023, 1, 1),
                from = LocalDate(2023, 1, 1),
                to = LocalDate(2025, 12, 31),
            ),
        )
    }

    @Test
    fun dailyIncludesBothIntervalBoundaries() {
        val occurrences =
            occurrencesBetween(
                executionPeriod = ExecutionPeriod.EveryDay(),
                activeFrom = LocalDate(2024, 1, 1),
                from = LocalDate(2024, 1, 1),
                to = LocalDate(2024, 1, 30),
            )

        assertEquals(30, occurrences.size)
        assertEquals(LocalDate(2024, 1, 1), occurrences.first())
        assertEquals(LocalDate(2024, 1, 30), occurrences.last())
    }

    @Test
    fun weeklyIncludesOccurrenceOnLastDay() {
        val occurrences =
            occurrencesBetween(
                executionPeriod = ExecutionPeriod.EveryWeek(dayOfWeek = 0),
                activeFrom = LocalDate(2024, 1, 1),
                from = LocalDate(2024, 1, 2),
                to = LocalDate(2024, 1, 8),
            )

        assertEquals(listOf(LocalDate(2024, 1, 8)), occurrences)
    }

    @Test
    fun createdDateExcludesEarlierWeeklyOccurrences() {
        val occurrences =
            occurrencesBetween(
                executionPeriod = ExecutionPeriod.EveryWeek(dayOfWeek = 0),
                activeFrom = LocalDate(2024, 1, 10),
                from = LocalDate(2024, 1, 1),
                to = LocalDate(2024, 1, 31),
            )

        assertEquals(
            listOf(LocalDate(2024, 1, 15), LocalDate(2024, 1, 22), LocalDate(2024, 1, 29)),
            occurrences,
        )
    }

    @Test
    fun monthlyDay31UsesLastDayOfShorterMonth() {
        val executionPeriod = ExecutionPeriod.EveryMonth(dayOfMonth = 31)

        assertEquals(
            listOf(LocalDate(2024, 2, 29)),
            occurrencesBetween(
                executionPeriod = executionPeriod,
                activeFrom = LocalDate(2024, 2, 1),
                from = LocalDate(2024, 2, 1),
                to = LocalDate(2024, 2, 29),
            ),
        )
        assertEquals(
            listOf(LocalDate(2023, 2, 28)),
            occurrencesBetween(
                executionPeriod = executionPeriod,
                activeFrom = LocalDate(2023, 2, 1),
                from = LocalDate(2023, 2, 1),
                to = LocalDate(2023, 2, 28),
            ),
        )
    }
}
