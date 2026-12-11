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
