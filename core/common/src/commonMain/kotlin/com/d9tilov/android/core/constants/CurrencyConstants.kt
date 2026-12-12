package com.d9tilov.android.core.constants

import com.d9tilov.android.core.model.Currency

object CurrencyConstants {
    val DEFAULT_CURRENCY_CODE = Currency.USD.code
    val DEFAULT_CURRENCY = Currency.fromCode(DEFAULT_CURRENCY_CODE)
    const val ZERO = "0"
    const val LONG_DECIMAL_LENGTH = 20
}
