package com.d9tilov.android.core.utils

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.Money
import kotlin.test.Test
import kotlin.test.assertEquals

class CurrencyConversionTest {
    @Test
    fun crossRateKeepsIntermediatePrecision() {
        val amount = Money(1, Currency.EUR)
        assertEquals("0.500", amount.convertTo(Currency.KWD, Decimal(3), Decimal(150)).toPlainString())
    }

    @Test
    fun yenRoundsHalfUnitsAwayFromZero() {
        val rate = Decimal("150.5")
        assertEquals("151", Money(100, Currency.USD).convertTo(Currency.JPY, Decimal.ONE, rate).toPlainString())
        assertEquals("-151", Money(-100, Currency.USD).convertTo(Currency.JPY, Decimal.ONE, rate).toPlainString())
    }

    @Test
    fun usdRoundsToCents() {
        assertEquals("0.01", Decimal("0.07").convertToUsd(Decimal(14)).toPlainString())
        assertEquals("-0.01", Decimal("-0.07").convertToUsd(Decimal(14)).toPlainString())
        assertEquals("1.00", Decimal.ONE.convertToUsd(Decimal.ONE).toPlainString())
    }

    @Test
    fun twoHalfCentSubtotalsMakeOneCent() {
        val totals = mapOf(Currency.EUR to Decimal("0.01"), Currency.GBP to Decimal("0.02"))
        val rates = mapOf(Currency.USD to Decimal.ONE, Currency.EUR to Decimal(2), Currency.GBP to Decimal(4))
        assertEquals("0.01", sumAtExchangeRates(totals, Currency.USD, rates::getValue).toPlainString())
    }

    @Test
    fun mixedTotalIncludesTargetAmountAndRoundsAtTargetPrecision() {
        val totals = mapOf(Currency.JPY to Decimal(2), Currency.EUR to Decimal("-0.03"))
        val rates = mapOf(Currency.JPY to Decimal(150), Currency.EUR to Decimal(3))
        assertEquals("1", sumAtExchangeRates(totals, Currency.JPY, rates::getValue).toPlainString())
    }

    @Test
    fun emptyAndTargetOnlyTotalsNeedNoRates() {
        assertEquals(Decimal.ZERO, sumAtExchangeRates(emptyMap(), Currency.USD) { error("Unexpected rate lookup") })
        val totals = mapOf(Currency.USD to Decimal("1.234"))
        val sum = sumAtExchangeRates(totals, Currency.USD) { error("Unexpected rate lookup") }
        assertEquals("1.234", sum.toPlainString())
    }
}
