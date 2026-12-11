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
}
