package com.d9tilov.android.core.model

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.utils.divideBy
import com.d9tilov.android.core.utils.roundToCurrency
import com.d9tilov.android.core.utils.toAmountString
import com.d9tilov.android.core.utils.toDecimalOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

class DecimalTest {
    @Test
    fun parsingPreservesMonetaryValuesAcrossPlainAndScientificNotation() {
        assertEquals(Decimal("0.123"), Decimal("1.23E-1"))
        assertEquals(Decimal("12"), Decimal("+.12e+2"))
        assertEquals(Decimal("1"), Decimal("1."))
        assertEquals(Decimal("1000").hashCode(), Decimal("1E+3").hashCode())
        assertEquals("-0.050", Decimal("-.0050E+1").toPlainString())
        assertEquals("0.01", Decimal("1e-0002").toPlainString())
    }

    @Test
    fun decimalParserRejectsMalformedMantissasAndExponents() {
        listOf("", "NaN", ".", "-.", "+", "1.2.3", " 1 ", "2E", "2E+", "2e+-1", "2e1e2", "2e١", "٣.1")
            .forEach { assertNull(it.toDecimalOrNull(), it) }
    }

    @Test
    fun equalValuesHaveTheSameHashAcrossDifferentScalesAndExponents() {
        listOf(
            listOf("1", "1.0", "1.00", "0.01e2"),
            listOf("-100", "-100.00", "-1e2"),
            listOf("0", "0.00", "-0e3"),
        ).forEach { representations ->
            assertEquals(1, representations.map(::Decimal).toSet().size)
        }
    }

    @Test
    fun scientificNotationAndPointShiftsPreserveANonnegativeFixedScale() {
        assertEquals(0, Decimal("1e3").fractionDigits)
        assertEquals("1000", Decimal("1e3").toPlainString())
        assertEquals("123.00", Decimal("1.2300e2").toPlainString())
        assertEquals("12.340", Decimal("1.2340").movePoint(1).toPlainString())
    }

    @Test
    fun divisionRoundsAndRetainsExactlyTheRequestedFractionalDigits() {
        val half = Decimal.ONE.divide(Decimal(2), 4)
        assertEquals(4, half.fractionDigits)
        assertEquals("0.5000", half.toPlainString())
        assertEquals("0.0000", Decimal.ZERO.divide(Decimal.ONE, 4).toPlainString())
        assertEquals("0.00", Decimal("0.004").divide(Decimal.ONE, 2).toPlainString())
        assertEquals("-1.24", Decimal("-1.235").divide(Decimal.ONE, 2).toPlainString())
        assertEquals("2", Decimal("1.5").divide(Decimal.ONE, 0).toPlainString())
    }

    @Test
    fun invalidScalesAndOversizedExponentsAreRejected() {
        assertNull("1e2147483647".toDecimalOrNull())
        assertFailsWith<IllegalArgumentException> { Decimal.ONE.movePoint(Int.MIN_VALUE) }
        assertFailsWith<IllegalArgumentException> { Decimal.ONE.divide(Decimal.TEN, -1) }
        assertFailsWith<IllegalArgumentException> { Decimal.ONE.divide(Decimal.TEN, Int.MAX_VALUE) }
    }

    @Test
    fun displayRoundingReusesAmountsThatAlreadyHaveTwoFractionalDigits() {
        val amount = Decimal("12.30")

        assertSame(amount, amount.roundToCurrency(DEFAULT_CURRENCY.code))
        assertEquals("12.3", Decimal("12.3").toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("12.31", Decimal("12.305").toAmountString(DEFAULT_CURRENCY.code))
    }

    @Test
    fun amountFormattingUsesTheCurrencyPrecision() {
        val amount = Decimal("123.45678")

        assertEquals("123", amount.toAmountString(Currency.JPY.code))
        assertEquals("123.46", amount.toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("123.457", amount.toAmountString(Currency.KWD.code))
        assertEquals("123.4568", amount.toAmountString(Currency.CLF.code))
    }

    @Test
    fun normalizedAmountsRetainCurrentDisplayAndReportPrecision() {
        assertEquals("12.35", Decimal("12.345").toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("-12.35", Decimal("-12.345").toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("10.00000000000000000000", Decimal("100").divideBy(Decimal.TEN).toPlainString())
        assertEquals("123.2", Decimal("123.20").toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("123.02", Decimal("123.02").toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("1", Decimal("1.00").toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("1", Decimal("0.995").toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("0", Decimal("-0.004").toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("0", Decimal.ZERO.toAmountString(DEFAULT_CURRENCY.code))
        assertEquals("0", null.toAmountString(DEFAULT_CURRENCY.code))
    }

    @Test
    fun divisionByZeroStillFailsExplicitly() {
        assertFailsWith<ArithmeticException> { Decimal.ONE.divideBy(Decimal.ZERO) }
    }
}
