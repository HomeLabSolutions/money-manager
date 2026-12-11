package com.d9tilov.android.currency.domain.impl

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.currency.domain.contract.CurrencyRepo
import com.d9tilov.android.currency.domain.model.CurrencyMetaData
import com.d9tilov.android.currency.domain.model.CurrencyRate
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CurrencyConversionTest {
    @Test
    fun crossRateKeepsIntermediatePrecision() =
        runTest {
            val amount = Money(1, Currency.EUR)
            val interactor = interactor(mapOf(Currency.EUR to Decimal(3), Currency.KWD to Decimal(150)))
            assertEquals("0.500", interactor.toTargetCurrency(amount, "KWD").toPlainString())
        }

    @Test
    fun yenRoundsHalfUnitsAwayFromZero() =
        runTest {
            val interactor = interactor(mapOf(Currency.USD to Decimal.ONE, Currency.JPY to Decimal("150.5")))
            assertEquals("151", interactor.toTargetCurrency(Money(100, Currency.USD), "JPY").toPlainString())
            assertEquals("-151", interactor.toTargetCurrency(Money(-100, Currency.USD), "JPY").toPlainString())
        }

    @Test
    fun usdRoundsToCents() =
        runTest {
            val interactor = interactor(mapOf(Currency.EUR to Decimal(14)))
            assertEquals("0.01", interactor.toUsd(Decimal("0.07"), "EUR").toPlainString())
            assertEquals("-0.01", interactor.toUsd(Decimal("-0.07"), "EUR").toPlainString())
            assertEquals("1.00", interactor.toUsd(Decimal.ONE, "USD").toPlainString())
        }

    @Test
    fun twoHalfCentSubtotalsMakeOneCent() =
        runTest {
            val totals = mapOf(Currency.EUR to Decimal("0.01"), Currency.GBP to Decimal("0.02"))
            val rates = mapOf(Currency.USD to Decimal.ONE, Currency.EUR to Decimal(2), Currency.GBP to Decimal(4))
            assertEquals("0.01", interactor(rates).sumAtExchangeRates(totals, Currency.USD).toPlainString())
        }

    @Test
    fun mixedTotalIncludesTargetAmountAndRoundsAtTargetPrecision() =
        runTest {
            val totals = mapOf(Currency.JPY to Decimal(2), Currency.EUR to Decimal("-0.03"))
            val rates = mapOf(Currency.JPY to Decimal(150), Currency.EUR to Decimal(3))
            assertEquals("1", interactor(rates).sumAtExchangeRates(totals, Currency.JPY).toPlainString())
        }

    @Test
    fun emptyAndTargetOnlyTotalsNeedNoRates() =
        runTest {
            assertEquals(Decimal.ZERO, interactor(emptyMap()).sumAtExchangeRates(emptyMap(), Currency.USD))
            val totals = mapOf(Currency.USD to Decimal("1.234"))
            val sum = interactor(emptyMap()).sumAtExchangeRates(totals, Currency.USD)
            assertEquals("1.234", sum.toPlainString())
        }

    private fun interactor(rates: Map<Currency, Decimal>): CurrencyInteractorImpl =
        CurrencyInteractorImpl(
            object : CurrencyRepo {
                override suspend fun getCurrencyByCode(code: String): CurrencyRate =
                    CurrencyRate(code, code, rates.getValue(Currency.fromCode(code)), 0L)

                override fun getMainCurrency() = flowOf(CurrencyMetaData.EMPTY)

                override fun getCurrencies() = flowOf(emptyList<CurrencyRate>())

                override suspend fun updateCurrencies() = error("Unexpected update")

                override suspend fun updateMainCurrency(code: String) = error("Unexpected update")

                override suspend fun hasAlreadyUpdatedToday(baseCurrency: String) = error("Unexpected lookup")
            },
        )
}
