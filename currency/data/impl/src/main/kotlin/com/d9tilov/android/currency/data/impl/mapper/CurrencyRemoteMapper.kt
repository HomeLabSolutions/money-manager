package com.d9tilov.android.currency.data.impl.mapper

import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import com.d9tilov.android.currency.data.remote.CurrencyResponse
import com.d9tilov.android.currency.data.remote.supportedRates
import com.d9tilov.android.currency.domain.model.CurrencyRate

fun CurrencyResponse.toDataModel(): List<CurrencyRate> =
    supportedRates().map { (currency, rate) ->
        CurrencyRate(
            code = currency.code,
            symbol = currency.code.getSymbolByCode(),
            value = rate,
            lastUpdateTime = date,
        )
    }
