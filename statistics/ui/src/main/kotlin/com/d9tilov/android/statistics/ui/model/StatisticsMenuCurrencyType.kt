package com.d9tilov.android.statistics.ui.model

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY

sealed class StatisticsMenuCurrencyType(
    val currencyCode: String,
) {
    data object Default : StatisticsMenuCurrencyType(DEFAULT_CURRENCY.code)

    data class Current(
        val code: String,
    ) : StatisticsMenuCurrencyType(code)
}
