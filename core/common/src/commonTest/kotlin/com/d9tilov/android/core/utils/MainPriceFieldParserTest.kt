package com.d9tilov.android.core.utils

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MainPriceFieldParserTest {
    private val usdPrecision = DEFAULT_CURRENCY.precision

    @Test
    fun doNotRemoveZero() {
        val res = MainPriceFieldParser.parse("0", KeyPress.Del, usdPrecision)

        assertEquals("0", res)
    }

    @Test
    fun makeNumberAsZeroAfterRemoving() {
        val res = MainPriceFieldParser.parse("5", KeyPress.Del, usdPrecision)

        assertEquals("0", res)
    }

    @Test
    fun removeOneDigit() {
        val res = MainPriceFieldParser.parse("123", KeyPress.Del, usdPrecision)

        assertEquals("12", res)
    }

    @Test
    fun transformZeroToNumber() {
        val res = MainPriceFieldParser.parse("0", KeyPress.Three, usdPrecision)

        assertEquals("3", res)
    }

    @Test
    fun addDotAfterZero() {
        val res = MainPriceFieldParser.parse("0", KeyPress.Dot, usdPrecision)

        assertEquals("0.", res)
    }

    @Test
    fun preventAddingTwoDots() {
        val res = MainPriceFieldParser.parse("0.5", KeyPress.Dot, usdPrecision)

        assertEquals("0.5", res)
    }

    @Test
    fun removeDot() {
        val res = MainPriceFieldParser.parse("123.", KeyPress.Del, usdPrecision)

        assertEquals("123", res)
    }

    @Test
    fun exceedMaximumLength() {
        val res = MainPriceFieldParser.parse("12345678910", KeyPress.Six, usdPrecision)

        assertEquals("12345678910", res)
    }

    @Test
    fun addOneDigit() {
        val res = MainPriceFieldParser.parse("123", KeyPress.Four, usdPrecision)

        assertEquals("1234", res)
    }

    @Test
    fun onlyTwoDigitsAfterDot() {
        val res = MainPriceFieldParser.parse("123.12", KeyPress.Four, usdPrecision)

        assertEquals("123.12", res)
    }

    @Test
    fun onlyOneDigitsAfterDot() {
        val res = MainPriceFieldParser.parse("123.1", KeyPress.Four, usdPrecision)

        assertEquals("123.14", res)
    }

    @Test
    fun validateEmptyString() {
        val res = MainPriceFieldParser.isInputValid("")

        assertFalse(res)
    }

    @Test
    fun validateZero() {
        val res = MainPriceFieldParser.isInputValid("0")

        assertFalse(res)
    }

    @Test
    fun validateDot() {
        val res = MainPriceFieldParser.isInputValid(".")

        assertFalse(res)
    }

    @Test
    fun validateZeroAndNumber() {
        val res = MainPriceFieldParser.isInputValid("01")

        assertFalse(res)
    }

    @Test
    fun validateZeroAndDot() {
        val res = MainPriceFieldParser.isInputValid("0.")

        assertFalse(res)
    }

    @Test
    fun validateZeroDotAndNumber() {
        val res = MainPriceFieldParser.isInputValid("0.1")

        assertTrue(res)
    }

    @Test
    fun validateLongNumber() {
        val res = MainPriceFieldParser.isInputValid("123456789012")

        assertFalse(res)
    }

    @Test
    fun validateTwoDots() {
        val res = MainPriceFieldParser.isInputValid("1.2.3")

        assertFalse(res)
    }

    @Test
    fun validateNotNumber() {
        val res = MainPriceFieldParser.isInputValid("12-3")

        assertFalse(res)
    }

    @Test
    fun doNotAppendToAnAmountAlreadyBeyondMaximumLength() {
        assertEquals("123456789012", MainPriceFieldParser.parse("123456789012", KeyPress.Three, usdPrecision))
    }

    @Test
    fun deletingAnEmptyAmountRestoresZero() {
        assertEquals("0", MainPriceFieldParser.parse("", KeyPress.Del, usdPrecision))
    }

    @Test
    fun doNotAppendWhenFractionalPrecisionAlreadyExceedsTwoDigits() {
        assertEquals("12.345", MainPriceFieldParser.parse("12.345", KeyPress.Six, usdPrecision))
    }

    @Test
    fun deletionRemainsAvailableAboveTheLengthLimit() {
        assertEquals("12345678901", MainPriceFieldParser.parse("123456789012", KeyPress.Del, usdPrecision))
    }

    @Test
    fun dotCannotBeAppendedAtTheLengthLimit() {
        assertEquals("12345678901", MainPriceFieldParser.parse("12345678901", KeyPress.Dot, usdPrecision))
    }

    @Test
    fun fractionalAmountCanReachTheLengthLimit() {
        assertEquals("12345678.12", MainPriceFieldParser.parse("12345678.1", KeyPress.Two, usdPrecision))
    }

    @Test
    fun validationPreservesAcceptedDecimalForms() {
        listOf("12345678901", "0.0", "0.12", "123.", "1.234").forEach { amount ->
            assertTrue(MainPriceFieldParser.isInputValid(amount), amount)
        }
    }

    @Test
    fun validationRejectsMalformedPrefixesAndWhitespace() {
        listOf("00", "00.1", ".5", " 1", "1 ", "0..1").forEach { amount ->
            assertFalse(MainPriceFieldParser.isInputValid(amount), amount)
        }
    }
}
