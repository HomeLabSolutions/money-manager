package com.d9tilov.android.core.utils

import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.ExecutionPeriod
import com.d9tilov.android.core.model.Money
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

fun Money.amountInFiscalPeriod(
    executionPeriod: ExecutionPeriod,
    createdDate: LocalDate,
    fiscalDay: Int,
    today: LocalDate,
): Decimal {
    val start = getStartDateOfFiscalPeriod(fiscalDay, today).date
    val end = today.getStartOfDay().getEndDateOfFiscalPeriod(fiscalDay).date
    return if (executionPeriod is ExecutionPeriod.EveryYear) {
        annualAmountInPeriod(maxOf(createdDate, start, today), end)
    } else {
        val occurrences = occurrencesBetween(executionPeriod, createdDate, start, end)
        toDecimal() * Decimal(occurrences.size)
    }
}

private fun Money.annualAmountInPeriod(
    from: LocalDate,
    to: LocalDate,
): Decimal {
    if (from > to) return Decimal.ZERO

    return (from.year..to.year).sumOfDecimals { year ->
        val yearStart = LocalDate(year, 1, 1)
        val nextYearStart = LocalDate(year + 1, 1, 1)
        val periodStart = maxOf(from, yearStart)
        val periodEnd = minOf(to.plus(1, DateTimeUnit.DAY), nextYearStart)
        toDecimal()
            .times(periodStart.daysUntil(periodEnd).toDecimal())
            .divideBy(yearStart.daysUntil(nextYearStart).toDecimal())
    }
}
