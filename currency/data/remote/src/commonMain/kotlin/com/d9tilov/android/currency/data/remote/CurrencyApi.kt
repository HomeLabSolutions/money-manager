package com.d9tilov.android.currency.data.remote

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY

interface CurrencyApi {
    suspend fun getCurrencies(
        baseCurrency: String = DEFAULT_CURRENCY.code,
        key: String,
    ): CurrencyResponse
}
