package com.d9tilov.android.core.utils

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.ExecutionPeriod
import com.d9tilov.android.core.model.Money
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class RegularAmountTest {
    private val created = LocalDate(2023, 1, 1)
    private val daily = ExecutionPeriod.EveryDay(created.getStartOfDay())
    private val annual = ExecutionPeriod.EveryYear(1, 1, created.getStartOfDay())

    @Test
    fun dailyAmountChangesAtShortFebruaryBoundary() {
        val amount = Money(100, Currency.USD)
        assertEquals(Decimal(28), amount.amountInFiscalPeriod(daily, created, 31, LocalDate(2025, 2, 27)))
        assertEquals(Decimal(31), amount.amountInFiscalPeriod(daily, created, 31, LocalDate(2025, 2, 28)))
    }

    @Test
    fun annualAmountUsesRemainingDaysAndLengthOfLeapYear() {
        val amount = Money(36_600, Currency.USD)
        assertEquals(Decimal(2), amount.amountInFiscalPeriod(annual, created, 1, LocalDate(2024, 2, 28)))
    }

    @Test
    fun annualAmountStartsOnCreationDateAndExcludesLaterPeriods() {
        val amount = Money(36_500, Currency.USD)
        val today = LocalDate(2025, 2, 1)
        assertEquals(Decimal.ONE, amount.amountInFiscalPeriod(annual, LocalDate(2025, 2, 28), 1, today))
        assertEquals(Decimal.ZERO, amount.amountInFiscalPeriod(annual, LocalDate(2025, 3, 1), 1, today))
    }
}
