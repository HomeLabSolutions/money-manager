package com.d9tilov.android.core.utils

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.Money

/** Both rates are quoted in units of their currency per USD. Round only the final amount. */
fun Money.convertTo(
    targetCurrency: Currency,
    sourceRate: Decimal,
    targetRate: Decimal,
): Decimal = (toDecimal() * targetRate).divide(sourceRate, targetCurrency.precision)

fun Decimal.convertToUsd(sourceRate: Decimal): Decimal =
    if (sourceRate == Decimal.ONE) roundTo(Currency.USD.precision) else divide(sourceRate, Currency.USD.precision)

/** Sums currency subtotals at rates quoted per USD, rounding once after combining them. */
inline fun sumAtExchangeRates(
    totalsByCurrency: Map<Currency, Decimal>,
    targetCurrency: Currency,
    rateFor: (Currency) -> Decimal,
): Decimal {
    val targetAmount = totalsByCurrency[targetCurrency] ?: Decimal.ZERO
    val sourceTotals = totalsByCurrency - targetCurrency
    if (sourceTotals.isEmpty()) return targetAmount

    val targetRate = rateFor(targetCurrency)
    var numerator = Decimal.ZERO
    var denominator = Decimal.ONE
    // Keep the USD total as a fraction until all source currencies have been added.
    for ((currency, subtotal) in sourceTotals) {
        val sourceRate = rateFor(currency)
        numerator = numerator * sourceRate + subtotal * denominator
        denominator *= sourceRate
    }
    return (targetAmount * denominator + numerator * targetRate).divide(denominator, targetCurrency.precision)
}
